"""TASK-275: exercise the public CLI/hook boundary in disposable repositories."""
import hashlib
import json
import os
from pathlib import Path
import shlex
import shutil
import subprocess
import sys
import tempfile
import unittest

HARNESS = Path(__file__).resolve().parents[1] / 'backlog_harness.py'


class HarnessTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        subprocess.run(['git', 'init', '-q', str(self.root)], check=True)
        self.bin = self.root / 'bin'
        self.bin.mkdir()
        (self.root / '.gitignore').write_text('.local/\nbin/\nfixture.json\ncli-calls.jsonl\n')
        self.task = dict(id='TASK-1', status='In Progress', assignees=['@codex'],
                         implementationPlan='Implement the agreed fixture.',
                         implementationNotes='Architecture-significant change: no', modifiedFiles=[],
                         acceptanceCriteria=[dict(index=1, text='Fixture behavior', checked=False)],
                         definitionOfDone=[])
        self.save_task()
        cli = self.bin / 'backlog'
        cli.write_text('#!' + sys.executable + '\n' + '''import json, pathlib, sys
root = pathlib.Path.cwd()
with (root / 'cli-calls.jsonl').open('a') as log:
    log.write(json.dumps(sys.argv[1:]) + '\\n')
if sys.argv[1:] == ['task', 'TASK-1', '--json']:
    print(json.dumps({'schemaVersion': 1, 'kind': 'task-view', 'task': json.loads((root / 'fixture.json').read_text())}))
elif sys.argv[1:] == ['--version']:
    print('1.55.0')
elif sys.argv[1:4] == ['task', 'edit', 'TASK-1']:
    path = root / 'fixture.json'
    task = json.loads(path.read_text())
    if '--append-notes' in sys.argv:
        task['implementationNotes'] += '\\n' + sys.argv[sys.argv.index('--append-notes') + 1]
    if '--modified-file' in sys.argv:
        task['modifiedFiles'] = [sys.argv[i+1] for i,v in enumerate(sys.argv) if v == '--modified-file']
    path.write_text(json.dumps(task))
    if 'path' in task:
        (root / task['path']).write_text(json.dumps(task))
    print('Updated task TASK-1')
else:
    sys.exit(1)
''')
        cli.chmod(0o755)
        self.env = dict(os.environ, PATH=str(self.bin) + os.pathsep + os.environ['PATH'])

    def save_task(self):
        (self.root / 'fixture.json').write_text(json.dumps(self.task))

    def run_cli(self, *args, ok=True, stdin=None):
        run = subprocess.run([sys.executable, str(HARNESS), *args], cwd=self.root,
                             env=self.env, input=stdin, text=True, capture_output=True)
        if ok:
            self.assertEqual(0, run.returncode, run.stderr + run.stdout)
        else:
            self.assertEqual(2, run.returncode, run.stderr + run.stdout)
        return run

    def hook(self, event, tool='apply_patch', command='*** Begin Patch\n*** End Patch', ok=True, **extra):
        payload = dict(hook_event_name=event, session_id='fixture-session', cwd=str(self.root),
                       tool_name=tool, tool_use_id='call-1', tool_input=dict(command=command))
        payload.update(extra)
        return self.run_cli('hook', stdin=json.dumps(payload), ok=ok)

    def bind(self):
        return self.run_cli('bind', '--session', 'fixture-session', '--task', 'TASK-1', '--assignee', '@codex')

    def unobserved_cli_update(self):
        self.task['path'] = 'backlog/tasks/task-1.md'
        path = self.root / self.task['path']
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('baseline task bytes')
        self.save_task()
        self.bind()
        subprocess.run(['backlog', 'task', 'edit', 'TASK-1', '--append-notes', 'Approved CLI update missed by hooks.'],
                       cwd=self.root, env=self.env, check=True, capture_output=True)
        return path

    def test_explicit_reconciliation_keeps_source_changes_pending_and_does_not_claim_hooks(self):
        path = self.unobserved_cli_update()
        (self.root / 'pending.py').write_text('must still be checkpointed')
        self.run_cli('check', '--session', 'fixture-session', ok=False)
        digest = hashlib.sha256(path.read_bytes()).hexdigest()
        result = self.run_cli('reconcile', '--session', 'fixture-session', '--task-sha256', digest,
                              '--reason', 'Owner approved recovery of the verified CLI update.')
        self.assertIn('pending.py', result.stdout)
        self.assertIn('pending.py', self.run_cli('check', '--session', 'fixture-session', ok=False).stderr)
        self.run_cli('task-edit', '--session', 'fixture-session', '--', '--modified-file', 'pending.py')
        result = json.loads(self.run_cli('doctor', '--session', 'fixture-session').stdout)
        self.assertEqual([], result['observedEvents'])
        self.assertFalse(result['activationVerified'])
        self.assertIn('Owner approved recovery', json.loads((self.root / 'fixture.json').read_text())['implementationNotes'])

    def test_reconciliation_rejects_stale_fingerprint_and_unrelated_task_changes(self):
        path = self.unobserved_cli_update()
        self.run_cli('reconcile', '--session', 'fixture-session', '--task-sha256', '0'*64,
                     '--reason', 'Owner approved inspected CLI updates.', ok=False)
        unrelated = self.root / 'backlog/tasks/task-2.md'
        unrelated.write_text('never acknowledge unrelated task changes')
        self.run_cli('reconcile', '--session', 'fixture-session', '--task-sha256', hashlib.sha256(path.read_bytes()).hexdigest(),
                     '--reason', 'Owner approved inspected CLI updates.', ok=False)
        self.run_cli('check', '--session', 'fixture-session', ok=False)

    def test_task_edit_checkpoints_only_files_recorded_through_cli(self):
        self.task['path'] = 'backlog/tasks/task-1.md'
        path = self.root / self.task['path']
        path.parent.mkdir(parents=True)
        path.write_text('baseline')
        self.save_task()
        self.bind()
        (self.root / 'pending.py').write_text('pending')
        self.run_cli('task-edit', '--session', 'fixture-session', '--', '--append-notes', 'Missing file checkpoint.', ok=False)
        self.assertIn('pending.py', self.run_cli('check', '--session', 'fixture-session', ok=False).stderr)
        self.run_cli('task-edit', '--session', 'fixture-session', '--', '--modified-file', 'pending.py')
        self.run_cli('check', '--session', 'fixture-session')
        self.run_cli('task-edit', '--session', 'fixture-session', '--', '-s', 'Done', ok=False)

    def test_given_no_task_implementation_is_denied_until_live_cli_task_is_bound(self):
        denial = self.hook('PreToolUse', ok=False)
        self.assertIn('bind', denial.stderr)
        self.bind()
        self.hook('PreToolUse')
        calls = [json.loads(line) for line in (self.root / 'cli-calls.jsonl').read_text().splitlines()]
        self.assertGreaterEqual(calls.count(['task', 'TASK-1', '--json']), 2)

    def test_given_task_becomes_unready_the_next_tool_is_denied(self):
        self.bind()
        for field, value in [('status', 'To Do'), ('assignees', []), ('implementationPlan', '')]:
            old = self.task[field]
            self.task[field] = value
            self.save_task()
            self.hook('PreToolUse', ok=False)
            self.task[field] = old
        self.save_task()

    def test_malformed_events_and_unknown_mutation_tools_fail_closed(self):
        self.bind()
        for data in ['{', '[]', '{}', 'null']:
            self.run_cli('hook', stdin=data, ok=False)
        self.hook('SurpriseEvent', ok=False)
        self.hook('PreToolUse', tool='mcp__filesystem__write_file', ok=False)

    def test_discovery_and_recovery_work_without_an_active_task(self):
        self.hook('SessionStart')
        self.hook('PreToolUse', tool='Bash', command='backlog task TASK-1 --plain')
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --plan "Implement fixture"')
        self.hook('PreToolUse', tool='Bash', command='git status --short')
        self.hook('PreToolUse', tool='Bash', command='python3 -c "print(1)"', ok=False)
        self.hook('Stop')

    def test_direct_task_file_access_and_shell_camouflage_are_denied(self):
        self.bind()
        for script in [
            'cat backlog/tasks/task-1.md',
            'echo bad > backlog/tasks/task-1.md',
            'backlog task TASK-1 --plain; python3 -c "print(1)"',
            'backlog task TASK-1 --plain\necho bad',
            'backlog task TASK-1 --plain $(touch bypass)',
            'python3 -c "print(1)"',
            'sh -c "backlog task TASK-1 --plain"',
            'git show HEAD:backlog/tasks/task-1.md',
        ]:
            with self.subTest(script=script):
                self.hook('PreToolUse', tool='Bash', command=script, ok=False)
        for path in ['backlog/tasks/task-1.md', 'backlog/drafts/task-1.md',
                     'backlog/archive/tasks/task-1.md', 'backlog/../backlog/tasks/task-1.md']:
            self.hook('PreToolUse', command='*** Begin Patch\n*** Add File: ' + path + '\n+x\n*** End Patch', ok=False)

    def test_changed_files_block_more_work_until_recorded_and_checkpointed(self):
        # A baseline edit belongs to existing work; a later edit to that same file is ours.
        source = self.root / 'existing.py'
        source.write_text('before')
        self.bind()
        self.hook('PreToolUse')
        source.write_text('after')
        self.hook('PostToolUse', ok=False)
        denial = self.hook('PreToolUse', ok=False)
        self.assertIn('existing.py', denial.stderr)
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --modified-file existing.py')
        self.task['modifiedFiles'] = ['existing.py']
        self.save_task()
        self.hook('PostToolUse', tool='Bash', command='backlog task edit TASK-1 --modified-file existing.py')
        self.hook('PreToolUse')

    def test_missing_approval_and_incomplete_completion_are_denied(self):
        self.task['implementationNotes'] = 'Architecture-significant change: yes'
        self.save_task()
        self.run_cli('bind', '--session', 'fixture-session', '--task', 'TASK-1', '--assignee', '@codex', ok=False)
        self.task['implementationNotes'] += '\nApproval received: user approved fixture in chat.'
        self.save_task()
        self.bind()
        self.run_cli('complete', '--session', 'fixture-session', ok=False)
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 -s Done', ok=False)

    def test_unavailable_or_malformed_cli_is_a_denial(self):
        self.bind()
        (self.bin / 'backlog').write_text('#!' + sys.executable + '\nprint("not JSON")\n')
        self.hook('PreToolUse', ok=False)

    def test_rebinding_cannot_erase_pending_changes(self):
        self.bind()
        (self.root / 'new.py').write_text('change')
        self.run_cli('bind', '--session', 'fixture-session', '--task', 'TASK-1', '--assignee', '@codex', ok=False)

    def test_stop_reports_pending_work_and_does_not_loop_forever(self):
        self.bind()
        (self.root / 'new.py').write_text('change')
        self.hook('Stop', ok=False, stop_hook_active=False)
        result = self.hook('Stop', stop_hook_active=True)
        self.assertFalse(json.loads(result.stdout)['continue'])

    def completed_task(self):
        self.task['acceptanceCriteria'][0]['checked'] = True
        self.task['implementationNotes'] = '\n\n'.join('## ' + title + '\nFixture evidence.' for title in (
            'Implementation summary', 'Acceptance criteria validation', 'How to test',
            'TDD / BDD / approval-test evidence', 'Architecture impact', 'README impact',
            'Business requirements impact', 'Diagram impact', 'Commits / logical change list',
            'Risks and follow-up'))
        self.task['implementationNotes'] += '''
Architecture-significant change: no
README impact: updated fixture instructions.
Business requirements impact: none, because fixture only.
Diagram impact: none, because fixture only.
ADR impact: none, because fixture only.
'''
        self.save_task()

    def test_completion_requires_all_criteria_dod_and_each_validation_section(self):
        self.bind()
        self.completed_task()
        self.run_cli('complete', '--session', 'fixture-session')
        self.task['definitionOfDone'] = [dict(index=1, text='Fixture DoD', checked=False)]
        self.save_task()
        self.run_cli('complete', '--session', 'fixture-session', ok=False)
        self.task['definitionOfDone'][0]['checked'] = True
        self.task['implementationNotes'] = self.task['implementationNotes'].replace('## How to test', '## Not evidence')
        self.save_task()
        self.run_cli('complete', '--session', 'fixture-session', ok=False)

    def test_done_flag_variants_cannot_bypass_completion(self):
        self.bind()
        for flag in ['--status=Done', '-sDone', '--status Done', '-s Done']:
            self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 ' + flag, ok=False)

    def test_task_edit_detection_is_sticky_and_cannot_be_laundered_by_cli(self):
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        path = taskdir / 'task-1.md'
        path.write_text('fixture baseline')
        self.bind()
        path.write_text('unobserved direct edit')
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --notes repair', ok=False)
        self.run_cli('bind', '--session', 'fixture-session', '--task', 'TASK-1', '--assignee', '@codex', ok=False)

    def test_cli_changes_are_acknowledged_only_after_matching_pre_event(self):
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        self.bind()
        cli = 'backlog task edit TASK-1 --append-notes progress'
        self.hook('PreToolUse', tool='Bash', command=cli)
        (taskdir / 'task-1.md').write_text('fixture CLI result')
        self.hook('PostToolUse', tool='Bash', command=cli)
        self.hook('PreToolUse')

    def test_second_mutation_is_denied_while_first_is_running(self):
        self.bind()
        self.hook('PreToolUse')
        self.hook('PreToolUse', tool_use_id='call-2', ok=False)
        self.hook('PostToolUse')
        self.hook('PreToolUse', tool_use_id='call-2')

    def test_task_symlinks_multi_file_patches_and_ignored_shell_escapes_are_denied(self):
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        (self.root / 'alias').symlink_to(taskdir, target_is_directory=True)
        self.bind()
        self.hook('PreToolUse', command='*** Begin Patch\n*** Add File: alias/task-1.md\n+x\n*** End Patch', ok=False)
        self.hook('PreToolUse', command='*** Begin Patch\n*** Add File: a.py\n+x\n*** Add File: b.py\n+y\n*** End Patch', ok=False)
        for script in ['sed -i s/a/b/ README.md', 'git diff --no-index /tmp/a /tmp/b',
                       'git log -p', 'backlog task', 'python3 scripts/tests/../../bypass.py']:
            self.hook('PreToolUse', tool='Bash', command=script, ok=False)

    def test_unknown_cli_schema_and_malformed_task_metadata_are_explicit_denials(self):
        self.bind()
        for field, value in [('assignees', None), ('implementationNotes', []),
                             ('status', ['In Progress']), ('modifiedFiles', None)]:
            old = self.task[field]
            self.task[field] = value
            self.save_task()
            self.hook('PreToolUse', ok=False)
            self.task[field] = old
        self.save_task()

    def test_discovery_diff_excludes_task_content_and_live_state_is_refreshed(self):
        self.bind()
        before = (self.root / 'cli-calls.jsonl').read_text().count('\n')
        result = self.hook('PreToolUse', tool='Bash', command='git diff --stat')
        after = (self.root / 'cli-calls.jsonl').read_text().count('\n')
        self.assertGreater(after, before)
        rewritten = json.loads(result.stdout)['hookSpecificOutput']['updatedInput']['command']
        self.assertIn(':(top,exclude)backlog/tasks/**', rewritten)

    def test_session_mismatch_stale_state_and_doctor_do_not_report_false_activation(self):
        self.bind()
        self.hook('PreToolUse', session_id='other-session', ok=False)
        report = json.loads(self.run_cli('doctor', '--session', 'fixture-session').stdout)
        self.assertFalse(report['activationVerified'])
        digest = hashlib.sha256(b'fixture-session').hexdigest()
        path = self.root / '.local/backlog-harness' / (digest + '.json')
        state = json.loads(path.read_text())
        state['root'] = '/different/worktree'
        path.write_text(json.dumps(state))
        self.run_cli('check', '--session', 'fixture-session', ok=False)

    def test_required_project_discovery_remains_available_but_no_tty_escape(self):
        self.hook('SessionStart')
        self.hook('PreToolUse', tool='Bash', command='groma agent-instructions backlog')
        self.hook('PreToolUse', tool='Bash', command='rg --files scripts')
        self.hook('PreToolUse', tool='Bash', command='rg --pre bypass pattern scripts', ok=False)
        self.hook('PreToolUse', tool='Bash', command='cat README.md',
                  tool_input=dict(command='cat README.md', tty=True), ok=False)

    def test_completion_cannot_be_requested_for_unbound_task(self):
        self.completed_task()
        self.hook('SessionStart')
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --status=Done', ok=False)

    def test_doctor_never_confuses_injected_event_coverage_with_client_trust(self):
        self.bind()
        self.hook('SessionStart')
        self.hook('PreToolUse', tool='Bash', command='git status --short')
        self.hook('PostToolUse', tool='Bash', command='git status --short')
        self.hook('Stop')
        report = json.loads(self.run_cli('doctor', '--session', 'fixture-session').stdout)
        self.assertTrue(report['eventCoverageObserved'])
        self.assertFalse(report['activationVerified'])

    def test_multi_task_and_comma_task_mutations_are_denied(self):
        self.bind()
        for targets in ['TASK-1 TASK-2', 'TASK-1,TASK-2']:
            self.hook('PreToolUse', tool='Bash', command='backlog task edit ' + targets + ' --append-notes progress', ok=False)

    def test_git_log_is_limited_to_explicit_metadata_options(self):
        self.bind()
        for option in ['--patch-with-stat', '--cc', '-c', '--patch-with-raw', '--full-diff']:
            self.hook('PreToolUse', tool='Bash', command='git log ' + option, ok=False)

    def test_paths_resolve_from_actual_tool_directory(self):
        (self.root / 'scripts').mkdir()
        self.bind()
        for extra in [dict(cwd=str(self.root / 'scripts')),
                      dict(tool_input=dict(command='cat ../backlog/tasks/task-1.md', workdir=str(self.root / 'scripts')))]:
            self.hook('PreToolUse', tool='Bash', command='cat ../backlog/tasks/task-1.md', ok=False, **extra)

    def test_malformed_cli_and_state_cannot_create_repeated_stop_loop(self):
        self.bind()
        (self.bin / 'backlog').write_text('#!' + sys.executable + '\nprint("not JSON")\n')
        self.hook('Stop', stop_hook_active=False, ok=False)
        result = self.hook('Stop', stop_hook_active=True)
        self.assertFalse(json.loads(result.stdout)['continue'])
        path = self.root / '.local/backlog-harness' / (hashlib.sha256(b'fixture-session').hexdigest() + '.json')
        path.write_text('broken')
        result = self.hook('Stop', stop_hook_active=True)
        self.assertFalse(json.loads(result.stdout)['continue'])

    def test_cancel_recovery_clears_only_inflight_and_preserves_pending_changes(self):
        self.bind()
        self.hook('PreToolUse')
        (self.root / 'new.py').write_text('must remain pending')
        self.run_cli('recover', '--session', 'fixture-session', '--reason', 'Cancelled original tool after inspecting its termination.')
        self.hook('PreToolUse', ok=False)
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --modified-file new.py')

    def test_task_read_cli_remains_available_to_investigate_integrity_failure(self):
        self.bind()
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        (taskdir / 'task-1.md').write_text('unobserved change')
        self.hook('PreToolUse', tool='Bash', command='backlog task TASK-1 --plain')
        self.hook('PreToolUse', tool='Bash', command='backlog task edit TASK-1 --notes progress', ok=False)

    def test_shell_globs_cannot_hide_task_paths_but_quoted_notes_remain_literal(self):
        self.bind()
        for script in ['cat backlo?/*/task-1.md', 'cat backlo[g]/tasks/task-1.md',
                       'backlog task edit TASK-1 --plain TASK-2 --notes progress',
                       'backlog task create Finished -s Done']:
            self.hook('PreToolUse', tool='Bash', command=script, ok=False)
        self.hook('PreToolUse', tool='Bash', command="backlog task edit TASK-1 --append-notes 'Literal $value; `data` and * are prose.'")

    def test_unknown_edit_flag_or_terminal_mutation_with_other_changes_is_denied(self):
        self.bind()
        for script in ['backlog task edit TASK-1 --future-flag TASK-2',
                       'backlog task edit TASK-1 --status Done --uncheck-ac 1']:
            self.hook('PreToolUse', tool='Bash', command=script, ok=False)

    def test_rewritten_git_diff_excludes_real_task_changes_from_subdirectory(self):
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        path = taskdir / 'task-1.md'
        path.write_text('fixture baseline')
        source = self.root / 'scripts'
        source.mkdir()
        subprocess.run(['git', 'add', '.'], cwd=self.root, check=True)
        subprocess.run(['git', '-c', 'user.name=Fixture', '-c', 'user.email=fixture@example.test',
                        'commit', '-qm', 'Fixture baseline'], cwd=self.root, check=True)
        path.write_text('TASK_CONTENT_MUST_NOT_BE_READ')
        self.bind()
        output = self.hook('PreToolUse', tool='Bash', command='git diff', cwd=str(source))
        rewritten = json.loads(output.stdout)['hookSpecificOutput']['updatedInput']['command']
        result = subprocess.run(shlex.split(rewritten), cwd=source, text=True, capture_output=True, check=True)
        self.assertNotIn('TASK_CONTENT_MUST_NOT_BE_READ', result.stdout)

    @unittest.skipUnless(shutil.which('rg'), 'ripgrep execution probe requires rg')
    def test_rewritten_ripgrep_excludes_real_task_content_from_parent_search(self):
        taskdir = self.root / 'backlog/tasks'
        taskdir.mkdir(parents=True)
        (taskdir / 'task-1.md').write_text('TASK_CONTENT_MUST_NOT_BE_READ')
        source = self.root / 'scripts'
        source.mkdir()
        self.bind()
        output = self.hook('PreToolUse', tool='Bash', command='rg TASK_CONTENT_MUST_NOT_BE_READ ..', cwd=str(source))
        rewritten = json.loads(output.stdout)['hookSpecificOutput']['updatedInput']['command']
        result = subprocess.run(shlex.split(rewritten), cwd=source, text=True, capture_output=True)
        self.assertNotIn('TASK_CONTENT_MUST_NOT_BE_READ', result.stdout)

    def test_doctor_checks_hook_registration_without_inferring_trust(self):
        self.bind()
        config = self.root / '.codex/hooks.json'
        config.parent.mkdir()
        # Configuration is pre-existing installation data, not a workflow source edit.
        config.write_text((HARNESS.parents[1] / '.codex/hooks.json').read_text())
        self.task['modifiedFiles'] = ['.codex/hooks.json']
        self.save_task()
        cli = 'backlog task edit TASK-1 --modified-file .codex/hooks.json'
        self.hook('PreToolUse', tool='Bash', command=cli)
        self.hook('PostToolUse', tool='Bash', command=cli)
        report = json.loads(self.run_cli('doctor', '--session', 'fixture-session').stdout)
        self.assertTrue(report['hookConfigurationComplete'])
        self.assertFalse(report['activationVerified'])

    def test_delivery_commands_check_task_context_and_allow_cli_managed_task_staging(self):
        self.hook('PreToolUse', tool='Bash', command='git commit -m "Fixture commit"', ok=False)
        self.bind()
        for script in ['git add -- backlog/tasks/task-1.md', 'git commit -m "Fixture commit"',
                       'git switch -c codex/fixture']:
            self.hook('PreToolUse', tool='Bash', command=script)
            self.hook('PostToolUse', tool='Bash', command=script)
        self.hook('PreToolUse', tool='Bash', command='git restore backlog/tasks/task-1.md', ok=False)


if __name__ == '__main__':
    unittest.main()
