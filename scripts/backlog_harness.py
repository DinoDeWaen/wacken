#!/usr/bin/env python3
"""Local Backlog lifecycle guard. Task content is accessed only through the CLI."""
import argparse
from contextlib import contextmanager
import fcntl
import hashlib
import json
import os
from pathlib import Path
import re
import shlex
import stat
import subprocess
import sys


class Denied(Exception):
    pass


EVENTS = {'SessionStart', 'PreToolUse', 'PostToolUse', 'Stop'}
PROTECTED = ('backlog/tasks', 'backlog/drafts', 'backlog/archive/tasks', 'backlog/archive/drafts')
SECTIONS = ('Implementation summary', 'Acceptance criteria validation', 'How to test',
            'TDD / BDD / approval-test evidence', 'Architecture impact', 'README impact',
            'Business requirements impact', 'Diagram impact', 'Commits / logical change list',
            'Risks and follow-up')
EDIT_VALUES = set('''-t --title -d --description --desc -a --assignee -s --status
-l --label --priority --type --project --due-date --ordinal -m --milestone
--add-label --remove-label --ac --dod --remove-ac --remove-dod --check-ac --check-dod
--uncheck-ac --uncheck-dod --acceptance-criteria --plan --notes --comment --comment-author
--final-summary --append-plan --append-notes --append-final-summary --depends-on --dep
--ref --add-ref --remove-ref --modified-file --doc'''.split())
EDIT_SWITCHES = set('''--clear-due-date --clear-milestone --plain --clear-labels
--clear-ac --clear-final-summary --clear-deps --clear-refs --clear-docs -h --help'''.split())
HOOK_COMMAND = 'python3 "$(git rev-parse --show-toplevel)/scripts/backlog_harness.py" hook'


def command(root, args):
    try:
        run = subprocess.run(args, cwd=root, text=True, capture_output=True, timeout=20)
    except (OSError, subprocess.TimeoutExpired) as error:
        raise Denied('Required command unavailable: ' + args[0]) from error
    if run.returncode:
        raise Denied('Required command failed: ' + ' '.join(args[:3]))
    return run.stdout


def git_root(cwd):
    return Path(command(cwd, ['git', 'rev-parse', '--show-toplevel']).strip()).resolve()


def live_task(root, task_id):
    if not re.fullmatch(r'TASK-\d+(?:\.\d+)*', task_id):
        raise Denied('Use a canonical Backlog task ID, for example TASK-275.')
    data = json.loads(command(root, ['backlog', 'task', task_id, '--json']))
    if not isinstance(data, dict) or data.get('schemaVersion') != 1 or data.get('kind') != 'task-view':
        raise Denied('Unsupported Backlog CLI JSON contract.')
    task = data['task']
    expected = {'id': str, 'status': str, 'assignees': list, 'implementationPlan': (str, type(None)),
                'implementationNotes': (str, type(None)), 'modifiedFiles': list,
                'acceptanceCriteria': list, 'definitionOfDone': list}
    if not isinstance(task, dict) or any(not isinstance(task.get(k), t) for k, t in expected.items()):
        raise Denied('Malformed Backlog task metadata.')
    if any(not isinstance(v, str) for k in ('assignees', 'modifiedFiles') for v in task[k]):
        raise Denied('Malformed Backlog task list fields.')
    if any(not isinstance(row, dict) or type(row.get('checked')) is not bool
           for key in ('acceptanceCriteria', 'definitionOfDone') for row in task[key]):
        raise Denied('Malformed Backlog task checklist fields.')
    if task['id'] != task_id:
        raise Denied('Backlog CLI returned the wrong task.')
    return task


def ready(task, assignee, terminal=False):
    allowed = ('In Progress', 'Done') if terminal else ('In Progress',)
    if task['status'] not in allowed:
        raise Denied('Use backlog task edit ' + task['id'] + ' -s "In Progress" before implementation.')
    if assignee not in task['assignees']:
        raise Denied('Assign the task using backlog task edit ' + task['id'] + ' -a ' + assignee)
    if not isinstance(task['implementationPlan'], str) or not task['implementationPlan'].strip():
        raise Denied('Add an implementation plan using backlog task edit ' + task['id'] + ' --plan ...')
    notes = task.get('implementationNotes') or ''
    assessment = re.search(r'Architecture-significant change:\s*(yes|no)\b', notes, re.I)
    if not assessment:
        raise Denied('Record Architecture-significant change: yes/no in Backlog notes before implementation.')
    if assessment[1].lower() == 'yes' and not re.search(r'Approval received:\s*\S[^\n]*', notes):
        raise Denied('Required approval evidence missing; record explicit human approval through backlog task edit --append-notes.')


def completion(task):
    for field in ('acceptanceCriteria', 'definitionOfDone'):
        rows = task[field]
        if not isinstance(rows, list) or (field == 'acceptanceCriteria' and not rows):
            raise Denied('Missing acceptance/DoD data from Backlog CLI.')
        if any(row.get('checked') is not True for row in rows):
            raise Denied('Unchecked ' + field + '; validate then check through backlog task edit.')
    notes = task.get('implementationNotes') or ''
    for title in SECTIONS:
        match = re.search(r'^## ' + re.escape(title) + r'\s*\n(.*?)(?=^## |\Z)', notes, re.M | re.S)
        if not match or not match[1].strip():
            raise Denied('Missing validation section in Backlog: ' + title)
    for label in ('README', 'Business requirements', 'Diagram', 'ADR'):
        if not re.search(re.escape(label) + r' impact: (?:updated |created |none, because )\S', notes):
            raise Denied('Missing canonical ' + label + ' impact note.')


def protected(root, value, cwd=None):
    candidate = Path(value)
    absolute = candidate if candidate.is_absolute() else (cwd or root) / candidate
    # Check lexical and resolved paths, so symlinks and .. cannot hide task paths.
    for path in (Path(os.path.abspath(absolute)), absolute.resolve()):
        try:
            relative = path.relative_to(root).as_posix()
        except ValueError:
            continue
        if any(relative == item or relative.startswith(item + '/') for item in PROTECTED):
            return True
    return False


def snapshot(root):
    names = command(root, ['git', 'ls-files', '--cached', '--others', '--exclude-standard', '-z',
                           '--', '.', ':(exclude)node_modules/**']).split('\0')
    result = {}
    for name in set(names) - {''}:
        path = root / name
        if name.startswith('.local/'):
            continue
        if path.is_symlink():
            data = os.readlink(path).encode()
        elif path.is_file():
            data = path.read_bytes()
        else:
            result[name] = 'deleted'
            continue
        result[name] = hashlib.sha256(data).hexdigest() + ':' + str(stat.S_IMODE(path.lstat().st_mode))
    return result


def changes(before, after):
    return {p for p in before.keys() | after.keys() if before.get(p) != after.get(p)}


def pending(root, state, current):
    paths = changes(state['snapshot'], current)
    if any(protected(root, path) for path in paths):
        raise Denied('Unobserved task-file changes detected. Stop and investigate; use only the Backlog CLI. Do not reset the baseline.')
    return sorted(paths)


def require_checkpoint(paths):
    if paths:
        raise Denied('Record changed files through backlog task edit --modified-file (preserve the full list): ' + ', '.join(paths))


def bound_task_path(root, task):
    value = task.get('path')
    if not isinstance(value, str):
        raise Denied('Backlog CLI must supply the active task path for manual checkpoints.')
    path = root / value
    if (path.is_symlink() or path.resolve().parent != root / 'backlog/tasks' or
            not path.name.lower().startswith('task-' + task['id'][5:] + ' ') and
            path.name.lower() != 'task-' + task['id'][5:] + '.md'):
        raise Denied('Invalid active task path from Backlog CLI.')
    return path.relative_to(root).as_posix()


def acknowledge_task(root, state, current, task_path):
    delta = changes(state['snapshot'], current)
    if any(protected(root, name) and name != task_path for name in delta):
        raise Denied('Unrelated task changes cannot be reconciled or checkpointed.')
    if task_path not in current:
        raise Denied('Active task file is missing.')
    state['snapshot'][task_path] = current[task_path]


def manual_checkpoint(root, path, state, args):
    if not state['task'] or state['inflight']:
        raise Denied('Manual checkpoint requires a bound task with no outstanding tool.')
    task = live_task(root, state['task'])
    task_path = bound_task_path(root, task)
    current = snapshot(root)
    if args.action == 'reconcile':
        ready(task, state['assignee'])
        if len(args.reason.strip()) < 10 or not re.fullmatch(r'[0-9a-f]{64}', args.task_sha256):
            raise Denied('Reconciliation requires an inspected task fingerprint and specific owner-approved reason.')
        if current.get(task_path, '').split(':')[0] != args.task_sha256:
            raise Denied('Task fingerprint changed; inspect the current CLI update before reconciliation.')
        acknowledge_task(root, state, current, task_path)
        # Audit via Backlog, never by writing task Markdown. Keep source bytes pending.
        command(root, ['backlog', 'task', 'edit', state['task'], '--append-notes',
                      'Harness reconciliation (task SHA-256 ' + args.task_sha256 + '): ' + args.reason.strip()])
        after = snapshot(root)
        if changes(current, after) - {task_path}:
            raise Denied('Reconciliation CLI changed files outside the active task.')
        acknowledge_task(root, state, after, task_path)
        save(path, state)
        return dict(reconciled=state['task'], pendingFiles=pending(root, state, after),
                    baselineReset=False, activationVerified=False)
    paths = pending(root, state, current)
    flags = args.edit_args[1:] if args.edit_args[:1] == ['--'] else args.edit_args
    words = ['backlog', 'task', 'edit', state['task']] + flags
    if not flags:
        raise Denied('Supply Backlog edit flags after --.')
    edit_options(words)
    if wants_done(words):
        require_checkpoint(paths)
        ready(task, state['assignee'])
        completion(task)
    command(root, words)
    after = snapshot(root)
    if changes(current, after) - {task_path}:
        raise Denied('Backlog edit changed files outside the active task.')
    acknowledge_task(root, state, after, task_path)
    save(path, state)
    task = live_task(root, state['task'])
    paths = pending(root, state, after)
    if not set(paths).issubset(set(task['modifiedFiles'])):
        raise Denied('Backlog modifiedFiles must include every changed path: ' + ', '.join(paths))
    # Only explicitly CLI-recorded source changes are checkpointed; no hook events invented.
    for name in paths:
        if name in after:
            state['snapshot'][name] = after[name]
        else:
            state['snapshot'].pop(name, None)
    save(path, state)
    return dict(task=state['task'], checkpointedFiles=paths, activationVerified=False)


@contextmanager
def locked(path):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.with_suffix('.lock').open('a') as handle:
        fcntl.flock(handle, fcntl.LOCK_EX)
        yield


def state_path(root, session):
    if not isinstance(session, str) or not session.strip():
        raise Denied('Missing session_id; cannot bind task context.')
    digest = hashlib.sha256(session.encode()).hexdigest()
    return root / '.local' / 'backlog-harness' / (digest + '.json')


def save(path, state):
    path.parent.mkdir(parents=True, exist_ok=True)
    temporary = path.with_suffix('.tmp')
    temporary.write_text(json.dumps(state, indent=2) + '\n')
    temporary.replace(path)


def load(path, root):
    if not path.exists():
        raise Denied('Bind the task first: python3 scripts/backlog_harness.py bind --session SESSION_ID --task TASK-ID --assignee @codex')
    state = json.loads(path.read_text())
    if not isinstance(state, dict) or state['version'] != 1 or state['root'] != str(root):
        raise Denied('Stale worktree/session binding; inspect and bind the correct task.')
    if not isinstance(state['snapshot'], dict) or not isinstance(state['observed'], list):
        raise Denied('Malformed harness state; investigate without resetting the baseline.')
    return state


def shell_words(text):
    if not isinstance(text, str) or not text.strip():
        raise Denied('Missing shell command.')
    # Admit a literal argv subset, never expand or execute a command to classify it.
    quote = None
    escaped = False
    for char in text:
        if escaped:
            if char == '\n':
                raise Denied('Shell continuations are not supported; use one direct command.')
            escaped = False
        elif quote == "'":
            if char == "'":
                quote = None
        elif char == '\\':
            escaped = True
        elif quote == '"':
            if char == '"':
                quote = None
            elif char in '$`':
                raise Denied('Shell substitutions are not supported; use literal arguments.')
        elif char in "'\"":
            quote = char
        elif char in ';&|<>()\n$`*?[]{}~#':
            raise Denied('Use one direct command without shell operators, expansions or scripts.')
    words = shlex.split(text)
    if not words or '\n' in words[0]:
        raise Denied('Invalid shell command.')
    return words


def edit_options(words):
    options = []
    i = 4
    while i < len(words):
        word = words[i]
        key, equals, value = word.partition('=')
        if key in EDIT_VALUES:
            if not equals:
                i += 1
                if i >= len(words):
                    raise Denied('Missing Backlog edit option value: ' + key)
                value = words[i]
        elif word[:2] in ('-s', '-a', '-t', '-d', '-l', '-m') and len(word) > 2:
            key, value = word[:2], word[2:]
        elif word in EDIT_SWITCHES:
            key, value = word, None
        else:
            raise Denied('Unsupported edit argument or additional task target: ' + word)
        options.append((key, value))
        i += 1
    if any(key in ('-s', '--status') and value.lower() == 'done' for key, value in options):
        if any(key not in ('-s', '--status', '--plain') for key, _ in options) or sum(key in ('-s', '--status') for key, _ in options) != 1:
            raise Denied('Set Done in a separate CLI mutation after all task updates are validated.')
    return options


def classify(root, payload):
    tool = payload.get('tool_name')
    data = payload.get('tool_input')
    if not isinstance(data, dict):
        raise Denied('Unsupported tool_input contract.')
    cwd = Path(data.get('workdir') or data.get('cwd') or payload['cwd']).resolve()
    if not cwd.is_relative_to(root):
        raise Denied('Tool working directory is outside the bound repository.')
    if tool == 'apply_patch':
        patch = data.get('command')
        if not isinstance(patch, str) or not patch.startswith('*** Begin Patch\n') or not patch.rstrip().endswith('*** End Patch'):
            raise Denied('Unsupported patch format.')
        paths = re.findall(r'^\*\*\* (?:Add File|Update File|Delete File|Move to): (.+)$', patch, re.M)
        if len(re.findall(r'^\*\*\* (?:Add File|Update File|Delete File): ', patch, re.M)) > 1:
            raise Denied('Change one file, record it through Backlog CLI, then change the next file.')
        if any(protected(root, p, cwd) for p in paths):
            raise Denied('Direct task-file edits are forbidden. Use backlog task edit.')
        if any(not (cwd / p).resolve().is_relative_to(root) for p in paths):
            raise Denied('Patch target outside the bound repository.')
        return 'write', []
    if tool != 'Bash':
        raise Denied('Unclassified tool ' + str(tool) + '; use supported Bash/apply_patch paths. No implicit mutation exemption.')
    if data.get('tty') is True:
        raise Denied('Interactive TTY input bypasses per-command hooks; use noninteractive commands.')
    words = shell_words(data.get('command'))
    # Git index/history operations do not update task metadata. Require the same
    # live task/checkpoint gate; never exempt restore/reset or general Git writes.
    if words[:3] == ['git', 'add', '--'] and len(words) > 3:
        return 'delivery', words
    if words[:3] == ['git', 'commit', '-m'] and len(words) == 4:
        return 'delivery', words
    if words[:3] == ['git', 'switch', '-c'] and len(words) == 4 and re.fullmatch(r'codex/[\w/-]+', words[3]):
        return 'delivery', words
    if words[0] == 'backlog':
        if len(words) >= 3 and words[1] == 'task' and words[2] in ('create', 'edit', 'archive', 'demote'):
            if words[2] != 'create' and (len(words) < 4 or not re.fullmatch(r'(?:TASK-)?\d+(?:\.\d+)*', words[3]) or
                                         len(words) > 4 and not words[4].startswith('-')):
                raise Denied('Use one explicit task target per Backlog mutation.')
            if words[2] == 'edit':
                edit_options(words)
            elif words[2] in ('archive', 'demote') and any(w not in ('--plain', '-h', '--help') for w in words[4:]):
                raise Denied('Use one task target with documented archive/demote options.')
            elif words[2] == 'create' and (wants_done(words) or any(w.split('=')[0] in ('--plan', '--notes', '--final-summary') for w in words)):
                raise Denied('Create the task with description/criteria, then start and plan it through separate CLI edits.')
            return 'backlog-write', words
        if len(words) >= 3 and words[1] in ('task', 'search', 'board', 'doc', 'decision'):
            # Only known task reads and discovery are exempt; docs/decisions can mutate.
            if words[1] == 'task' and (re.fullmatch(r'(?:TASK-)?\d+(?:\.\d+)*', words[2]) or words[2] in ('list', 'view')):
                return 'read', words
            if words[1] in ('search', 'board'):
                return 'read', words
        if words[1:] == ['board', '--plain'] or words[1:] in (['--help'], ['--version']):
            return 'read', words
        raise Denied('Unclassified Backlog operation; use documented task discovery/read/mutation commands.')
    for word in words[1:]:
        # Also recognize git revision:path, --option=path, and literal paths.
        if any(protected(root, part, cwd) for part in (word, word.split('=', 1)[-1], word.split(':', 1)[-1])):
            raise Denied('Read and update task content using the Backlog CLI only.')
    if words[:2] == ['python3', 'scripts/backlog_harness.py']:
        if len(words) > 2 and words[2] in ('bind', 'check', 'complete', 'doctor', 'recover', 'reconcile', 'task-edit'):
            return 'harness', words
    if words[0] == 'groma' and len(words) >= 2:
        if words[1] in ('agent-instructions', 'instructions', 'view'):
            return 'read', words
        return 'write', words
    if words[0] == 'rg':
        if any(w in ('--pre', '--follow', '-L') or w.startswith('--pre=') for w in words[1:]):
            raise Denied('Ripgrep command execution and symlink following are not discovery exemptions.')
        return 'read', words
    if words == ['pwd']:
        return 'read', words
    if words[0] in ('cat', 'head', 'tail', 'sed'):
        if words[0] == 'sed' and (len(words) < 3 or not re.fullmatch(r'\d+(?:,\d+)?p', words[2]) or words[1] != '-n'):
            raise Denied('Only sed -n LINE[,LINE]p is a read-only discovery command.')
        return 'read', words
    if words[:2] in (['git', 'status'], ['git', 'diff'], ['git', 'branch'], ['git', 'log'], ['git', 'rev-parse']):
        if words[1] == 'branch' and words[2:] not in ([], ['--show-current']):
            raise Denied('Git branch mutations are not read-only.')
        if any(w.startswith(('--output', '--ext-diff', '--textconv', '--exec', '--format', '--pretty')) for w in words[2:]):
            raise Denied('Unsupported Git output/execution option.')
        if words[1] == 'log' and any(w not in ('--oneline', '--all', '--decorate', '--no-decorate', '--graph') and
                                    not re.fullmatch(r'(?:-\d+|--max-count=\d+)', w) for w in words[2:]):
            raise Denied('Use Backlog CLI for task content; git log permits only metadata display options.')
        if '--no-index' in words:
            raise Denied('Git no-index reads fall outside the repository discovery contract.')
        return 'read', words
    if words[0] == 'python3' and len(words) >= 2 and re.fullmatch(r'scripts/tests/test[_-][\w-]+\.py', words[1]):
        return 'write', words
    if words[0] == './gradlew' or words[:2] in (['npm', 'test'], ['npm', 'run']):
        return 'write', words
    raise Denied('Opaque command denied; use apply_patch for source edits and direct Backlog CLI for tasks.')


def context(event, message):
    return {'hookSpecificOutput': {'hookEventName': event, 'additionalContext': message}}


def configured_hooks(root):
    path = root / '.codex' / 'hooks.json'
    if not path.is_file():
        return False
    try:
        groups = json.loads(path.read_text())['hooks']
        return all(any(group.get('matcher', '.*') == '.*' and any(
            handler.get('type') == 'command' and handler.get('command') == HOOK_COMMAND and
            handler.get('async', False) is False for handler in group['hooks'])
            for group in groups.get(event, [])) for event in EVENTS)
    except (ValueError, KeyError, TypeError, AttributeError):
        return False


def initial(root):
    return dict(version=1, root=str(root), task=None, assignee=None, snapshot=snapshot(root), inflight=None, observed=[])


def tool_signature(payload):
    return hashlib.sha256(json.dumps([payload['tool_name'], payload['tool_input']], sort_keys=True).encode()).hexdigest()


def wants_done(words):
    for i, word in enumerate(words):
        if word in ('-s', '--status') and i + 1 < len(words) and words[i+1].lower() == 'done':
            return True
        if word.lower() in ('--status=done', '-sdone', '-s=done'):
            return True
    return False


def handle_hook(root, path, state, payload):
    event = payload['hook_event_name']
    if event not in EVENTS:
        raise Denied('Unsupported hook event: ' + str(event))
    state['observed'] = sorted(set(state['observed']) | {event})
    save(path, state)
    current = snapshot(root)
    if event == 'SessionStart':
        if state['task']:
            ready(live_task(root, state['task']), state['assignee'], terminal=True)
        return context(event, 'Backlog harness loaded. Session ID: ' + payload['session_id'] +
                       '. Read tasks using backlog CLI; bind an assigned In Progress task before implementation.')
    if event == 'Stop':
        try:
            require_checkpoint(pending(root, state, current))
            if state['task']:
                task = live_task(root, state['task'])
                ready(task, state['assignee'], terminal=True)
                if task['status'] == 'Done':
                    completion(task)
        except Denied as error:
            if payload.get('stop_hook_active') is True:
                return {'continue': False, 'stopReason': 'Backlog harness unresolved: ' + str(error)}
            raise
        return {}
    kind, words = classify(root, payload)
    if event == 'PreToolUse':
        try:
            paths = pending(root, state, current)
        except Denied:
            if kind == 'harness' and words[2] == 'reconcile':
                return context(event, 'Explicit reconciliation validates the active task fingerprint; no source baseline reset.')
            if kind == 'read' and words and words[0] == 'backlog':
                return context(event, 'Integrity failure remains unresolved. Read task state through the CLI to investigate; mutations stay blocked.')
            raise
        if state['task'] and kind == 'read':
            live_task(root, state['task'])
        if kind in ('read', 'harness', 'backlog-write'):
            # Recovery remains available even when task metadata is not ready.
            if kind == 'backlog-write':
                if state['inflight']:
                    raise Denied('A mutation is still running; wait for its PostToolUse before another mutation.')
                if len(words) < 4:
                    raise Denied('Missing task mutation target.')
                if state['task'] and words[2] != 'create' and words[3] not in (state['task'], state['task'][5:]):
                    raise Denied('One active task per session. Do not mutate another task during implementation.')
                if words[2] == 'edit' and wants_done(words):
                    if not state['task']:
                        raise Denied('Bind the task before requesting completion.')
                    require_checkpoint(paths)
                    task = live_task(root, state['task'] or words[3])
                    ready(task, state['assignee'] or '@codex')
                    completion(task)
        else:
            if not state['task']:
                raise Denied('Bind the task first: python3 scripts/backlog_harness.py bind --session SESSION_ID --task TASK-ID --assignee @codex')
            task = live_task(root, state['task'])
            ready(task, state['assignee'], terminal=kind == 'delivery')
            if task['status'] == 'Done':
                completion(task)
            require_checkpoint(paths)
            if state['inflight']:
                raise Denied('A mutation is still running; wait for PostToolUse before changing another file.')
        if kind in ('write', 'backlog-write', 'delivery'):
            state['inflight'] = dict(id=payload['tool_use_id'], signature=tool_signature(payload), kind=kind)
            save(path, state)
        result = context(event, 'Backlog lifecycle checked. Keep task changes on the CLI; checkpoint each source edit.')
        if words[:2] == ['git', 'diff']:
            rewritten = words[:2] + ['--no-ext-diff', '--no-textconv'] + words[2:]
            rewritten += ([] if '--' in words else ['--']) + [':(top,exclude)' + p + '/**' for p in PROTECTED]
            result['hookSpecificOutput'].update(permissionDecision='allow', updatedInput=dict(payload['tool_input'], command=shlex.join(rewritten)))
        if words and words[0] == 'rg':
            # Last glob wins; keep exclusions after user options but before --/positionals.
            rewritten = ['rg'] + words[1:]
            insertion = rewritten.index('--') if '--' in rewritten else len(rewritten)
            cwd = Path(payload['tool_input'].get('workdir') or payload['tool_input'].get('cwd') or payload['cwd']).resolve()
            globs = sorted({'!' + pattern + '/**' for p in PROTECTED
                            for pattern in (p, '**/' + p, os.path.relpath(root / p, cwd))})
            rewritten[insertion:insertion] = ['--no-config'] + [item for pattern in globs for item in ('--glob', pattern)]
            result['hookSpecificOutput'].update(permissionDecision='allow', updatedInput=dict(payload['tool_input'], command=shlex.join(rewritten)))
        return result
    # PostToolUse: a matching pre-event is required to attribute task-file writes.
    flight = state['inflight']
    matches = flight and flight['id'] == payload['tool_use_id'] and flight['signature'] == tool_signature(payload)
    if matches:
        state['inflight'] = None
        save(path, state)
    if matches and flight['kind'] == 'backlog-write':
        delta = changes(state['snapshot'], current)
        # A CLI mutation may update task files, never silently acknowledge source edits.
        for name in delta:
            if protected(root, name):
                if name in current:
                    state['snapshot'][name] = current[name]
                else:
                    state['snapshot'].pop(name, None)
        save(path, state)
        if state['task'] and words[2:4] in (['edit', state['task']], ['edit', state['task'][5:]]):
            task = live_task(root, state['task'])
            paths = pending(root, state, current)
            if any(w in words for w in ('--modified-file', '--append-notes', '--notes')):
                if not set(paths).issubset(set(task['modifiedFiles'])):
                    raise Denied('Backlog modifiedFiles must include every changed path: ' + ', '.join(paths))
                state['snapshot'] = current
        save(path, state)
    require_checkpoint(pending(root, state, current))
    return context(event, 'Backlog checkpoint checked through CLI state; this does not establish semantic acceptance.')


def hook(payload):
    if not isinstance(payload, dict):
        raise Denied('Expected one hook JSON object.')
    if payload.get('hook_event_name') not in EVENTS:
        raise Denied('Unsupported or missing hook_event_name.')
    if payload['hook_event_name'] in ('PreToolUse', 'PostToolUse'):
        if not isinstance(payload.get('tool_use_id'), str) or not payload['tool_use_id']:
            raise Denied('Missing tool_use_id; cannot correlate task mutations.')
    root = git_root(payload['cwd'])
    path = state_path(root, payload['session_id'])
    with locked(path):
        if not path.exists():
            save(path, initial(root))
        return handle_hook(root, path, load(path, root), payload)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest='action', required=True)
    bind = commands.add_parser('bind')
    bind.add_argument('--session', required=True)
    bind.add_argument('--task', required=True)
    bind.add_argument('--assignee', required=True)
    commands.add_parser('hook')
    for name in ('check', 'complete', 'doctor', 'recover', 'reconcile', 'task-edit'):
        sub = commands.add_parser(name)
        sub.add_argument('--session', required=True)
        if name in ('recover', 'reconcile'):
            sub.add_argument('--reason', required=True)
        if name == 'reconcile':
            sub.add_argument('--task-sha256', required=True)
        if name == 'task-edit':
            sub.add_argument('edit_args', nargs=argparse.REMAINDER)
    args = parser.parse_args()
    payload = None
    try:
        if args.action == 'hook':
            payload = json.load(sys.stdin)
            result = hook(payload)
        elif args.action == 'bind':
            root = git_root(Path.cwd())
            task = live_task(root, args.task)
            ready(task, args.assignee)
            path = state_path(root, args.session)
            with locked(path):
                state = load(path, root) if path.exists() else initial(root)
                require_checkpoint(pending(root, state, snapshot(root)))
                if state['inflight']:
                    raise Denied('Cannot bind while a mutation is running.')
                if state['task'] and state['task'] != args.task:
                    raise Denied('Session already bound to another task; use a new session.')
                state.update(task=args.task, assignee=args.assignee)
                save(path, state)
            result = {'bound': args.task, 'session': args.session}
        else:
            root = git_root(Path.cwd())
            path = state_path(root, args.session)
            with locked(path):
                state = load(path, root)
                if args.action in ('reconcile', 'task-edit'):
                    result = manual_checkpoint(root, path, state, args)
                    print(json.dumps(result))
                    return 0
                current = snapshot(root)
                paths = pending(root, state, current)
                if not state['task']:
                    raise Denied('No task bound; run bind first.')
                task = live_task(root, state['task'])
                ready(task, state['assignee'], terminal=args.action != 'check')
                if args.action == 'recover':
                    if len(args.reason.strip()) < 10 or not state['inflight']:
                        raise Denied('Recover requires an outstanding tool and a specific cancellation/inspection reason.')
                    # Preserve source snapshots and all pending changes. Only the lost event is cleared.
                    command(root, ['backlog', 'task', 'edit', state['task'], '--append-notes',
                                   'Harness recovery: ' + args.reason.strip()])
                    after = snapshot(root)
                    for name in changes(current, after):
                        if not protected(root, name):
                            raise Denied('Recovery CLI unexpectedly changed source files.')
                        if name in after:
                            state['snapshot'][name] = after[name]
                        else:
                            state['snapshot'].pop(name, None)
                    state['inflight'] = None
                    save(path, state)
                    result = dict(recovered=True, pendingFiles=paths, baselineReset=False)
                    print(json.dumps(result))
                    return 0
                require_checkpoint(paths)
                if state['inflight']:
                    raise Denied('Tool has no matching PostToolUse; wait or inspect cancellation and use recover.')
                if args.action == 'complete':
                    completion(task)
                result = dict(task=task['id'], checked=True, observedEvents=state['observed'],
                              hookConfigurationComplete=configured_hooks(root),
                              hookScriptAvailable=(root / 'scripts/backlog_harness.py').is_file(),
                              eventCoverageObserved=EVENTS.issubset(state['observed']),
                              activationVerified=False,
                              activationRequirement='Inspect and trust hooks in the actual client; injected events cannot prove activation.',
                              meaning='Objective checks only; semantic approval and test success require review.')
        print(json.dumps(result))
        return 0
    except (Denied, ValueError, KeyError, TypeError, OSError) as error:
        reason = 'Backlog harness: ' + str(error)
        if isinstance(payload, dict) and payload.get('hook_event_name') == 'Stop' and payload.get('stop_hook_active') is True:
            print(json.dumps({'continue': False, 'stopReason': reason + ' Unresolved; task completion is not established.'}))
            return 0
        print(json.dumps({'decision': 'block', 'reason': reason}))
        print(reason, file=sys.stderr)
        return 2


if __name__ == '__main__':
    sys.exit(main())
