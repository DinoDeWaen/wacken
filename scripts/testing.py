#!/usr/bin/env python3
"""Local testing evidence commands. No application runtime dependency."""
import argparse
import glob
from datetime import datetime, timezone
import hashlib
import json
import os
from pathlib import Path
import platform
import re
import subprocess
import sys
import time
import uuid
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
SCHEMA_VERSION = 1


def now():
    return datetime.now(timezone.utc).isoformat()


def git(*args):
    return subprocess.check_output(['git', *args], cwd=ROOT).decode().strip()


def provenance():
    dirty = git('status', '--porcelain')
    digest = hashlib.sha256(git('diff', '--binary', 'HEAD').encode())
    digest.update(dirty.encode())
    # Include relevant untracked implementation files, never output their contents.
    for name in git('ls-files', '--others', '--exclude-standard').splitlines():
        if name.startswith(('scripts/', 'testing/', 'application/', 'domain/', 'infrastructure/', 'app/')):
            path = ROOT / name
            if path.is_file():
                digest.update(name.encode())
                digest.update(path.read_bytes())
    return {'sha': git('rev-parse', 'HEAD'), 'branch': git('branch', '--show-current'),
            'dirty': bool(dirty), 'dirtyDigest': digest.hexdigest() if dirty else None}


def safe_text(value):
    text = str(value)
    text = re.sub(r'(?i)(bearer\s+)[\w.\-]+', r'\1[redacted]', text)
    text = re.sub(r'(?i)((?:token|password|secret|api[_-]?key)\s*[=:]\s*)[^\s,;]+', r'\1[redacted]', text)
    text = re.sub(r'eyJ[\w-]+\.[\w-]+\.[\w-]+', '[redacted-jwt]', text)
    text = re.sub(r'(?:/Users/|/home/|/private/tmp/)[^\s<>"\']+', '[local-path]', text)
    return text[:100000]


def safe_record(value):
    if isinstance(value, dict):
        return {key: safe_record(item) for key, item in value.items()}
    if isinstance(value, list):
        return [safe_record(item) for item in value]
    return safe_text(value) if isinstance(value, str) else value


def junit_cases(paths):
    cases = []
    for path in paths:
        content = path.read_bytes()
        if len(content) > 10000000 or b'<!DOCTYPE' in content.upper() or b'<!ENTITY' in content.upper():
            raise ValueError('Unsafe or oversized XML report')
        root = ET.fromstring(content)
        if root.tag not in ('testsuite', 'testsuites'):
            raise ValueError('Expected JUnit testsuite XML')
        if root.get('tests') is not None and int(root.get('tests')) != len(list(root.iter('testcase'))):
            raise ValueError('JUnit declared case count does not match available cases')
        for node in root.iter('testcase'):
            failure = node.find('failure')
            error = node.find('error')
            status = 'failed' if failure is not None else 'error' if error is not None else 'skipped' if node.find('skipped') is not None else 'passed'
            detail = failure if failure is not None else error
            cases.append({'caseId': node.get('classname', '') + '#' + node.get('name', ''),
                          'name': safe_text(node.get('name', 'Unnamed test')), 'status': status,
                          'durationMs': round(float(node.get('time', 0)) * 1000),
                          'expected': None, 'actual': None,
                          'valuesUnavailable': 'Runner does not emit structured assertion operands',
                          'detail': safe_text(detail.get('message', '') if detail is not None else '')})
    if not cases:
        raise ValueError('Required report contains zero cases')
    identities = [case['caseId'] for case in cases]
    if len(identities) != len(set(identities)):
        raise ValueError('Duplicate case identities within a suite attempt')
    return cases


def cucumber_cases(paths):
    cases = []
    for path in paths:
        for feature in json.loads(path.read_text()):
            for scenario in feature.get('elements', []):
                if scenario.get('type') == 'background':
                    continue
                steps = scenario.get('before', []) + scenario.get('steps', []) + scenario.get('after', [])
                outcomes = [step.get('result', {}).get('status', 'missing') for step in steps]
                tags = [t['name'][1:] for t in scenario.get('tags', []) if t['name'].startswith('@case-')]
                status = next((s for s in ['failed', 'undefined', 'pending', 'ambiguous', 'missing', 'skipped'] if s in outcomes), 'passed')
                if not outcomes:
                    status = 'missing'
                catalog_id=tags[0] if len(tags)==1 else None
                identity=catalog_id or scenario.get('id',scenario['name'])
                # A Gherkin outline is one catalog definition with multiple invocations.
                # Retain its framework example identity even when a selection runs only one.
                if catalog_id and (scenario.get('keyword')=='Scenario Outline' or ';;' in scenario.get('id','')):
                    invocation=scenario.get('id')
                    if not invocation: raise ValueError('Outline invocation identity is missing')
                    identity += '#example:'+hashlib.sha256(invocation.encode()).hexdigest()[:16]
                cases.append({'caseId': identity, 'catalogCaseId': catalog_id,
                              'name': safe_text(scenario['name']), 'status': status if status in ['passed', 'failed', 'skipped', 'missing'] else 'error',
                              'steps': [{'name': safe_text(s.get('name', 'hook')), 'status': s.get('result', {}).get('status', 'missing')} for s in steps],
                              'durationMs': round(sum(s.get('result', {}).get('duration', 0) for s in steps) / 1000000),
                              'expected': None, 'actual': None, 'valuesUnavailable': 'See scenario steps; structured operands unavailable'})
    if not cases:
        raise ValueError('Cucumber report contains zero selected cases')
    return cases


def stage_cases(args, paths, exit_code):
    metrics = []
    if args.format == 'coverage':
        for path in paths:
            root = ET.parse(path).getroot()
            for counter in root.findall('counter'):
                metrics.append({'name': counter.get('type'), 'covered': int(counter.get('covered')),
                                'total': int(counter.get('covered')) + int(counter.get('missed')), 'unit': 'count'})
        if not metrics:
            raise ValueError('Coverage report lacks top-level counters')
    elif args.format == 'lint':
        for path in paths:
            root = ET.parse(path).getroot()
            if root.tag != 'issues':
                raise ValueError('Expected Android lint issues report')
            metrics.append({'name': 'lintIssues', 'value': len(root.findall('issue')), 'unit': 'count'})
            if any(i.get('severity') in ('Fatal', 'Error') for i in root.findall('issue')):
                exit_code = 1
    elif args.format == 'groma':
        for path in paths:
            data = json.loads(path.read_text())
            if 'errors' not in data or 'counts' not in data:
                raise ValueError('Incomplete Groma report')
            if data['errors']:
                exit_code = 1
            metrics.extend({'name': k, 'value': v, 'unit': 'count'} for k, v in data['counts'].items())
            metrics.append({'name': 'scannerWarnings', 'value': len(data.get('warnings', [])), 'unit': 'count'})
    return [{'caseId': args.suite + '#stage', 'name': args.suite + ' command gate',
             'automation': 'stage', 'status': 'passed' if exit_code == 0 else 'failed',
             'expected': 0, 'actual': exit_code, 'unit': 'exit code', 'metrics': metrics,
             'valuesUnavailable': 'Only command/stage evidence; individual assertions are not inferred'}]


def validate_record(record):
    if record.get('schemaVersion') != SCHEMA_VERSION:
        raise ValueError('Unsupported evidence schema')
    uuid.UUID(record['recordId'])
    if not re.fullmatch(r'[a-zA-Z0-9_-]+', record['suite']):
        raise ValueError('Unsafe suite identity')
    if not re.fullmatch(r'[0-9a-f]{40}', record['source']['sha']):
        raise ValueError('Invalid source revision')
    if record.get('candidateApkSha256') is not None and not re.fullmatch(r'[0-9a-f]{64}', record['candidateApkSha256']):
        raise ValueError('Invalid candidate APK binding')
    statuses = {'passed', 'failed', 'error', 'skipped', 'blocked', 'cancelled', 'running', 'missing', 'not-applicable'}
    if record['status'] not in statuses or any(c['status'] not in statuses for c in record['cases']):
        raise ValueError('Invalid evidence status')
    identities = [c['caseId'] for c in record['cases']]
    if len(identities) != len(set(identities)):
        raise ValueError('Duplicate case identities')
    if record['status'] == 'passed' and (not record['cases'] or any(c['status'] != 'passed' for c in record['cases'])):
        raise ValueError('A passing record requires actual passing cases')
    if record['source']['dirty'] and not record['source'].get('dirtyDigest'):
        raise ValueError('Dirty source requires content identity')
    if record.get('log') and (Path(record['log']).name != record['log'] or '\\' in record['log']):
        raise ValueError('Unsafe attachment path')


def import_record(args):
    source = args.file.resolve()
    record = json.loads(source.read_text())
    validate_record(record)
    target = args.archive / (record['recordId'] + '.json')
    log = source.parent / record.get('log', '')
    if record.get('log'):
        if log.is_symlink() or not log.is_file():
            raise ValueError('Missing or unsafe evidence log')
        if hashlib.sha256(log.read_bytes()).hexdigest() != record.get('logSha256'):
            raise ValueError('Evidence log digest mismatch')
    if target.exists():
        if json.loads(target.read_text()) != record:
            raise ValueError('Conflicting duplicate evidence identity')
        print('Already imported ' + record['recordId'])
        return 0
    # Reapply redaction at the external import boundary.
    if safe_record(record) != record:
        raise ValueError('Imported record contains unsafe or sensitive text')
    if record.get('log'):
        args.archive.mkdir(parents=True, exist_ok=True)
        (args.archive / log.name).write_text(safe_text(log.read_text()))
    save_record(args.archive, record)
    print('Imported ' + record['recordId'])
    return 0


def save_record(archive, record):
    archive.mkdir(parents=True, exist_ok=True)
    target = archive / (record['recordId'] + '.json')
    temporary = target.with_suffix('.tmp')
    temporary.write_text(json.dumps(record, indent=2) + '\n')
    temporary.replace(target)


def evidence_index(archive):
    current = provenance()
    runs = []
    for path in sorted(archive.glob('*.json')):
        record = json.loads(path.read_text())
        validate_record(record)
        record['currentSource'] = record['source'] == current
        runs.append(record)
    runs.sort(key=lambda r: (r['startedAt'], r['recordId']))
    definitions = json.loads((ROOT / 'testing/suites.json').read_text())['suites']
    known = {s['id'] for s in definitions}
    definitions += [{'id': s, 'name': s} for s in sorted({r['suite'] for r in runs} - known)]
    suites = []
    for definition in definitions:
        matching = [r for r in runs if r['suite'] == definition['id'] and r['currentSource']]
        latest = matching[-1] if matching else None
        suites.append(dict(definition, status=latest['status'] if latest else 'missing',
                           recordId=latest['recordId'] if latest else None))
    return {'schemaVersion': 1, 'generatedAt': now(), 'source': current, 'runs': runs,
            'suites': suites, 'ready': False,
            'readinessReason': 'Automation collection alone cannot establish candidate readiness or owner acceptance'}


def run_command(args):
    command = args.command[1:] if args.command[:1] == ['--'] else args.command
    if not command:
        raise ValueError('A command is required after --')
    started = time.time()
    source = provenance()
    artifact_hash = hashlib.sha256(args.candidate_apk.read_bytes()).hexdigest() if args.candidate_apk else None
    record = {'schemaVersion': SCHEMA_VERSION, 'recordId': str(uuid.uuid4()),
              'suite': args.suite, 'source': source, 'startedAt': now(),
              'executable': Path(command[0]).name,
              'commandDigest': hashlib.sha256(json.dumps(command).encode()).hexdigest(),
              'origin': 'ci' if os.environ.get('GITHUB_ACTIONS') == 'true' else 'local',
              'runId': os.environ.get('GITHUB_RUN_ID') or str(uuid.uuid4()),
              'attempt': os.environ.get('GITHUB_RUN_ATTEMPT', '1'),
              'job': os.environ.get('GITHUB_JOB'), 'environment': args.environment or platform.system(),
              'pythonVersion': platform.python_version(), 'status': 'running', 'cases': []}
    if artifact_hash:
        record['candidateApkSha256'] = artifact_hash
    save_record(args.archive, record)
    try:
        result = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, timeout=args.timeout)
    except (OSError, subprocess.TimeoutExpired) as error:
        record.update(status='error', endedAt=now(), collectionError=safe_text(error))
        save_record(args.archive, record)
        return 2
    except KeyboardInterrupt:
        record.update(status='cancelled', endedAt=now())
        save_record(args.archive, record)
        return 130
    record.update(endedAt=now(), durationMs=round((time.time() - started) * 1000),
                  exitCode=result.returncode)
    log = args.archive / (record['recordId'] + '.log')
    log.write_text(safe_text(result.stdout + result.stderr))
    record['log'] = log.name
    record['logSha256'] = hashlib.sha256(log.read_bytes()).hexdigest()
    try:
        reports = sorted({Path(p) for pattern in args.report for p in glob.glob(pattern, recursive=True)})
        if not reports and args.format != 'stage':
            raise ValueError('Required reports are missing')
        if any(p.is_symlink() or not p.is_file() or p.stat().st_mtime < started - 0.1 for p in reports):
            raise ValueError('Required reports must be fresh files from this invocation')
        record['reports'] = [{'name': p.name, 'sha256': hashlib.sha256(p.read_bytes()).hexdigest()} for p in reports]
        record['cases'] = (junit_cases(reports) if args.format == 'junit' else
                           cucumber_cases(reports) if args.format == 'cucumber' else stage_cases(args, reports, result.returncode))
        statuses = {case['status'] for case in record['cases']}
        record['status'] = ('failed' if result.returncode != 0 or 'failed' in statuses else
                            'error' if 'error' in statuses else 'missing' if 'missing' in statuses else 'skipped' if 'skipped' in statuses else 'passed')
        if provenance() != source:
            raise ValueError('Source changed while the command was running')
        if args.candidate_apk and hashlib.sha256(args.candidate_apk.read_bytes()).hexdigest() != artifact_hash:
            raise ValueError('Candidate artifact changed while the command was running')
        validate_record(record)
    except (ValueError, OSError, ET.ParseError) as error:
        record.update(status='error', collectionError=safe_text(error))
        # An invalid parsed payload must not poison indexing of every retained run.
        # Keep it for diagnosis, outside the validated invocation identities.
        record['unvalidatedCases']=record['cases']
        record['cases']=[{'caseId':args.suite+'#collection-error','name':'Evidence collection failed',
                          'status':'error','actual':safe_text(error)}]
    save_record(args.archive, record)
    print(json.dumps({'recordId': record['recordId'], 'suite': args.suite, 'status': record['status']}))
    if args.skip_policy:
        record['skipPolicy'] = safe_text(args.skip_policy)
        save_record(args.archive, record)
    return 0 if record['status'] == 'passed' or record['status'] == 'skipped' and args.skip_policy else 1


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--archive', type=Path, default=ROOT / ('build/testing-evidence' if os.environ.get('GITHUB_ACTIONS') == 'true' else '.local/testing-evidence'))
    sub = parser.add_subparsers(dest='action', required=True)
    run = sub.add_parser('run', help='Run a check and retain attributable evidence')
    run.add_argument('--suite', required=True)
    run.add_argument('--format', choices=['junit', 'cucumber', 'stage', 'coverage', 'lint', 'groma'], required=True)
    run.add_argument('--environment', help='Device/API or explicit runner environment identity')
    run.add_argument('--timeout', type=int, default=3600)
    run.add_argument('--skip-policy', help='Document an existing environment-gated skip policy; status remains skipped')
    run.add_argument('--report', action='append', default=[])
    run.add_argument('--candidate-apk', type=Path, help='Bind an artifact-level test to this unchanged candidate APK')
    run.add_argument('command', nargs=argparse.REMAINDER)
    imp = sub.add_parser('import', help='Import an immutable evidence record and its safe log')
    imp.add_argument('file', type=Path)
    imp_dir = sub.add_parser('import-dir', help='Import downloaded per-job evidence archives')
    imp_dir.add_argument('directory', type=Path)
    index = sub.add_parser('index', help='Index all retained attempts and missing expected suites')
    index.add_argument('--output', type=Path, required=True)
    dashboard = sub.add_parser('dashboard', help='Generate the HTML catalog and acceptance coverage entrypoint')
    dashboard.add_argument('--tasks', type=Path, help='Use an explicit Backlog snapshot instead of reading current tasks')
    dashboard.add_argument('--output', type=Path, default=ROOT / 'build/testing-dashboard')
    dashboard.add_argument('--allure', action='store_true', help='Generate pinned Allure execution and retained-run HTML')
    dashboard.add_argument('--backlog-root', type=Path, default=ROOT)
    candidate = sub.add_parser('candidate', help='Designate a verified signed candidate and generate its Backlog test report')
    candidate.add_argument('--id', required=True)
    candidate.add_argument('--apk', type=Path, required=True)
    candidate.add_argument('--baseline', type=Path, required=True)
    candidate.add_argument('--build-record', required=True)
    candidate.add_argument('--install-url', required=True)
    candidate.add_argument('--backlog-root', type=Path, default=ROOT)
    candidate.add_argument('--sdk-tools', type=Path)
    manual = sub.add_parser('manual', help='Explicitly record an owner-executed human test outcome')
    manual.add_argument('--candidate', required=True)
    manual.add_argument('--case', required=True)
    manual.add_argument('--result', choices=['pending', 'pass', 'fail', 'blocked'], required=True)
    manual.add_argument('--tester', required=True)
    manual.add_argument('--date', required=True, help='Actual test time in UTC')
    manual.add_argument('--environment', required=True)
    manual.add_argument('--actual', required=True)
    manual.add_argument('--evidence')
    manual.add_argument('--retest-of', help='Original candidate/case identity')
    manual.add_argument('--expected-hash')
    manual.add_argument('--backlog-root', type=Path, default=ROOT)
    defect = sub.add_parser('defect', help='Explicitly create or reuse a Backlog defect from a failed human case')
    defect.add_argument('--candidate', required=True)
    defect.add_argument('--case', required=True)
    defect.add_argument('--severity', choices=['low', 'medium', 'high'], required=True)
    disposition = defect.add_mutually_exclusive_group(required=True)
    disposition.add_argument('--blocking', action='store_true', dest='blocking')
    disposition.add_argument('--non-blocking', action='store_false', dest='blocking')
    defect.add_argument('--dry-run', action='store_true')
    defect.add_argument('--expected-hash')
    defect.add_argument('--backlog-root', type=Path, default=ROOT)
    for name, help_text in [('readiness', 'Check publication readiness without inferring owner approval'),
                            ('review', 'Record an explicit owner decision from a reviewed JSON file')]:
        gate = sub.add_parser(name, help=help_text)
        gate.add_argument('--candidate', required=True)
        gate.add_argument('--gate-task', default='266', help='Release gate task whose delivery prerequisites must be Done')
        gate.add_argument('--backlog-root', type=Path, default=ROOT)
        if name == 'review':
            gate.add_argument('--decision', type=Path, required=True)
            gate.add_argument('--expected-hash')
    args = parser.parse_args()
    try:
        if args.action in ('readiness', 'review'):
            from testing_gate import readiness, record_decision
            return readiness(args) if args.action == 'readiness' else record_decision(args)
        if args.action in ('manual', 'defect'):
            from testing_review import record_manual, create_defect
            return record_manual(args) if args.action == 'manual' else create_defect(args)
        if args.action == 'candidate':
            from testing_release import create_candidate
            return create_candidate(args)
        if args.action == 'import-dir':
            files = sorted(args.directory.rglob('*.json'))
            for path in files:
                value = json.loads(path.read_text())
                if 'recordId' not in value and 'runs' in value and 'suites' in value:
                    continue  # Optional per-job generated index, not a case/run record.
                args.file = path
                import_record(args)
            print('Imported available job evidence; absent jobs remain missing')
            return 0
        if args.action == 'dashboard':
            from testing_dashboard import render, snapshot_tasks
            tasks = json.loads(args.tasks.read_text()) if args.tasks else snapshot_tasks()
            catalog = json.loads((ROOT / 'testing/catalog.json').read_text())
            index = evidence_index(args.archive)
            if args.allure:
                from testing_allure import generate
                generate(args.output, index, args.archive)
            render(args.output, index, catalog, tasks, args.archive, args.backlog_root)
            print('Generated ' + str(args.output / 'index.html'))
            return 0
        if args.action == 'index':
            data = evidence_index(args.archive)
            args.output.parent.mkdir(parents=True, exist_ok=True)
            args.output.write_text(json.dumps(data, indent=2) + '\n')
            print('Indexed ' + str(len(data['runs'])) + ' retained suite attempts')
            return 0
        return import_record(args) if args.action == 'import' else run_command(args)
    except (ValueError, KeyError, TypeError, OSError, ET.ParseError) as error:
        print(safe_text(error), file=sys.stderr)
        return 2


if __name__ == '__main__':
    raise SystemExit(main())
