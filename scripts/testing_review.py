"""Explicit owner actions for human outcomes, defects and fresh-candidate retests."""
from contextlib import contextmanager
from datetime import datetime, timezone
import fcntl
import hashlib
from html import unescape
import json
import re

from testing_release import backlog, document_body, md

FIELDS = ['case', 'result', 'tester', 'date', 'environment', 'actual', 'evidence', 'defect', 'retestOf']
RESULTS = {'Not run', 'pending', 'pass', 'fail', 'blocked'}


@contextmanager
def candidate_state(args):
    if not re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._-]{0,79}', args.candidate):
        raise ValueError('Unsafe candidate ID')
    folder = args.backlog_root / '.local/testing-releases'
    path = folder / (args.candidate+'.json')
    with (folder / (args.candidate+'.lock')).open('a') as lock:
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        state = json.loads(path.read_text())
        yield state, path


def outcome_rows(body):
    lines = body.splitlines()
    headers = [i for i, line in enumerate(lines) if line.startswith('| Case | Result |')]
    if len(headers) != 1:
        raise ValueError('Expected one human outcomes table')
    start = headers[0] + 2
    end = start
    rows = []
    while end < len(lines) and lines[end].startswith('|'):
        cells = [unescape(c.strip()) for c in lines[end].split('|')[1:-1]]
        if len(cells) != len(FIELDS):
            raise ValueError('Malformed human result row')
        row = dict(zip(FIELDS, cells))
        if row['result'] not in RESULTS:
            raise ValueError('Unknown manual result')
        rows.append(row)
        end += 1
    if len({r['case'] for r in rows}) != len(rows):
        raise ValueError('Duplicate manual case rows')
    return lines, start, end, rows


def replace_rows(body, rows):
    lines, start, end, _ = outcome_rows(body)
    return '\n'.join(lines[:start] + ['| '+' | '.join(md(row[f]) for f in FIELDS)+' |' for row in rows] + lines[end:])+'\n'


def save_review(args, state, path, before, body):
    if args.expected_hash and hashlib.sha256(before.encode()).hexdigest() != args.expected_hash:
        raise ValueError('Stale document hash; reload before recording a result')
    if document_body(args.backlog_root, state['docId']) != before:
        raise ValueError('Document changed during action; retry after review')
    backlog(args.backlog_root, 'doc', 'update', state['docId'], '--content', body)
    actual = document_body(args.backlog_root, state['docId'])
    state['documentHash'] = hashlib.sha256(actual.encode()).hexdigest()
    path.write_text(json.dumps(state, indent=2)+'\n')


def check_expected_hash(args, body):
    if args.expected_hash and hashlib.sha256(body.encode()).hexdigest() != args.expected_hash:
        raise ValueError('Stale document hash; reload before recording an action')


def record_manual(args):
    date = datetime.fromisoformat(args.date.replace('Z', '+00:00'))
    if date.utcoffset() is None or date.utcoffset().total_seconds() != 0:
        raise ValueError('Supply an explicit UTC test date/time')
    if any(not value.strip() or '\n' in value or '\r' in value for value in
           [args.tester, args.environment, args.actual]):
        raise ValueError('Tester, environment and actual outcome must be nonempty single lines')
    with candidate_state(args) as (state, path):
        before = document_body(args.backlog_root, state['docId'])
        check_expected_hash(args, before)
        _, _, _, rows = outcome_rows(before)
        if args.case not in {c['id'] for c in state['cases']}:
            raise ValueError('Unknown case for this candidate')
        row = next(r for r in rows if r['case'] == args.case)
        if row['result'] == 'fail' and args.result == 'pass':
            raise ValueError('A failed candidate needs a fresh-candidate retest; original failure stays visible')
        previous = dict(row)
        defect = row['defect']
        if args.retest_of:
            old_id, old_case = args.retest_of.split('/', 1)
            if old_id == args.candidate or old_case != args.case or not re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._-]{0,79}', old_id):
                raise ValueError('Retest must reference the same case on a different candidate')
            old = json.loads((path.parent / (old_id+'.json')).read_text())
            if old['candidate']['apk']['sha256'] == state['candidate']['apk']['sha256']:
                raise ValueError('Retest requires a fresh candidate artifact')
            _, _, _, old_rows = outcome_rows(document_body(args.backlog_root, old['docId']))
            original = next(r for r in old_rows if r['case'] == args.case)
            if original['result'] not in ('fail', 'blocked'):
                raise ValueError('Retest source must retain an original failed/blocked outcome')
            defect = original['defect']
        row.update(result=args.result, tester=args.tester, date=date.isoformat(), environment=args.environment,
                   actual=args.actual, evidence=args.evidence or '', defect=defect, retestOf=args.retest_of or '')
        event = {'candidate': args.candidate, 'case': args.case, 'previous': previous, 'outcome': dict(row),
                 'sourceSha': state['candidate']['sourceSha'], 'apkSha256': state['candidate']['apk']['sha256'],
                 'recordedAt': datetime.now(timezone.utc).isoformat()}
        body = replace_rows(before, rows) + '\n### Human outcome history\n\n'+md(json.dumps(event, sort_keys=True))+'\n'
        state.setdefault('manualHistory', []).append(event)
        save_review(args, state, path, before, body)
        if args.retest_of and defect:
            note = 'Human retest on '+args.candidate+'; case '+args.case+'; result '+args.result+'; source '+state['candidate']['sourceSha']+'; APK '+state['candidate']['apk']['sha256']+'; tester '+args.tester+'; tested '+date.isoformat()+'. Actual: '+args.actual+'. This records evidence, not automatic defect closure.'
            backlog(args.backlog_root, 'task', 'edit', defect, '--append-notes', note)
        print(json.dumps({'candidate': args.candidate, 'case': args.case, 'result': args.result, 'document': state['docId']}))
    return 0


def finding_task(root, fingerprint):
    listing = json.loads(backlog(root, 'task', 'list', '--labels', 'release-quality', '--search', fingerprint, '--json'))
    matching = []
    for task in listing['tasks']:
        view = json.loads(backlog(root, 'task', task['id'], '--json'))['task']
        if 'Finding identity: '+fingerprint in (view.get('description') or ''):
            matching.append(view['id'])
    if len(matching) > 1:
        raise ValueError('Duplicate finding tasks already exist; review before creating another')
    return matching[0] if matching else None


def create_defect(args):
    with candidate_state(args) as (state, path):
        before = document_body(args.backlog_root, state['docId'])
        check_expected_hash(args, before)
        _, _, _, rows = outcome_rows(before)
        row = next((r for r in rows if r['case'] == args.case), None)
        if row is None or row['result'] != 'fail':
            raise ValueError('Only an actual recorded failed case can create a defect')
        case = next(c for c in state['cases'] if c['id'] == args.case)
        candidate = state['candidate']
        fingerprint = hashlib.sha256(json.dumps([args.candidate, args.case, row['actual'], row['evidence']]).encode()).hexdigest()
        description = ('Business value: fix the observed candidate failure before release.\n\n'
                       'Candidate: '+args.candidate+'\nSource SHA: '+candidate['sourceSha']+'\nAPK SHA256: '+candidate['apk']['sha256']+
                       '\nCase: '+args.case+'\nReport: '+state['docId']+' ('+state['docPath']+')'+
                       '\nEnvironment: '+row['environment']+'\nTester/date: '+row['tester']+' / '+row['date']+
                       '\nPreconditions: '+case['preconditions']+'\nSteps: '+case['steps']+'\nExpected: '+case['expected']+
                       '\nActual: '+row['actual']+'\nEvidence: '+(row['evidence'] or 'None attached')+
                       '\nSeverity: '+args.severity+'\nRelease blocking: '+('yes' if args.blocking else 'no')+
                       '\nFinding identity: '+fingerprint+'\n\nA fresh-candidate human retest is required; code or CI alone does not verify this defect.')
        if args.dry_run:
            print(description+'\nDRY RUN: no task or document changed.')
            return 0
        task_id = finding_task(args.backlog_root, fingerprint)
        if not task_id:
            result = backlog(args.backlog_root, 'task', 'create', 'DEF: '+args.candidate+' — '+case['name'],
                             '-d', description, '--type', 'bug', '--priority', args.severity, '-l', 'release-quality,uat',
                             '--doc', state['docPath'],
                             '--ac', 'Given the recorded reproduction, when the fix is applied, then the expected behavior is restored and relevant automated regressions pass.',
                             '--ac', 'A fresh candidate retains the original failure and records an explicit human retest for this case.',
                             '--ac', 'README impact and business requirements impact use canonical delivery-governance wording.')
            match = re.search(r'Created task ([A-Za-z][A-Za-z0-9_-]*-\d+(?:\.\d+)*)', result)
            if not match:
                raise ValueError('Task creation response could not be identified; review Backlog before retry')
            task_id = match[1]
        existing = state.setdefault('defects', {}).get(fingerprint)
        if existing and (existing['blocking'] != args.blocking or existing['severity'] != args.severity):
            raise ValueError('Existing defect severity/disposition differs; record an explicit reviewed update')
        state['defects'][fingerprint] = {'taskId': task_id, 'case': args.case, 'severity': args.severity, 'blocking': args.blocking}
        row['defect'] = task_id
        body = replace_rows(before, rows)
        if not existing:
            body += '\n### Linked defect '+task_id+'\n\nSeverity: '+args.severity+'; release blocking: '+('yes' if args.blocking else 'no')+'. Case: '+args.case+'. Finding: '+fingerprint+'.\n'
        save_review(args, state, path, before, body)
        print(json.dumps({'defect': task_id, 'candidate': args.candidate, 'case': args.case, 'blocking': args.blocking}))
    return 0
