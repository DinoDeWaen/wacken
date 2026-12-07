"""Conservative, read-only publication readiness and explicit owner decisions."""
from datetime import datetime
import hashlib
import json
import re

from testing_release import at_revision, backlog, document_body
from testing_review import candidate_state, outcome_rows, save_review

START = '<!-- testing:decision:start -->'
END = '<!-- testing:decision:end -->'
ARTIFACT_SUITES = {'native-api23', 'native-api36', 'upgrade'}


def without_decision(body):
    if START not in body and END not in body:
        return body.rstrip()+'\n'
    if body.count(START) != 1 or body.count(END) != 1 or body.index(START) > body.index(END):
        raise ValueError('Malformed owner decision section')
    return (body[:body.index(START)] + body[body.index(END)+len(END):]).rstrip()+'\n'


def review_digest(body):
    return hashlib.sha256(without_decision(body).encode()).hexdigest()


def decision_block(decision):
    # JSON is data inside a reserved section, never executable HTML.
    encoded = json.dumps(decision, indent=2).replace('<', '\\u003c').replace('>', '\\u003e')
    return START+'\n'+encoded+'\n'+END+'\n'


def decision_from_body(body):
    without_decision(body)
    return json.loads(body.split(START)[1].split(END)[0]) if START in body else None


def named(value):
    return isinstance(value, str) and bool(value.strip()) and '\n' not in value and '\r' not in value


def utc(value):
    try:
        parsed = datetime.fromisoformat(value.replace('Z', '+00:00'))
        return parsed.utcoffset() is not None and parsed.utcoffset().total_seconds() == 0
    except (ValueError, AttributeError, TypeError):
        return False


def assess(candidate, cases, rows, records, suites, defects, decision, digest, prerequisites):
    problems = []
    def block(key, reason): problems.append({'key': key, 'reason': reason})
    eligible = [r for r in records if r['source']['sha'] == candidate['sourceSha'] and not r['source']['dirty']]
    latest = {}
    for run in sorted(eligible, key=lambda r: (r['startedAt'], r['recordId'])):
        if run['suite'] not in ARTIFACT_SUITES or run.get('candidateApkSha256') == candidate['apk']['sha256']:
            latest[run['suite']] = run
    for suite in suites:
        run = latest.get(suite['id'])
        if not run or run['status'] != 'passed':
            block('automation:'+suite['id'], run['status'] if run else 'Missing exact-source/candidate evidence')
    by_case = {r['case']: r for r in rows}
    for case in cases:
        row = by_case.get(case['id'], {})
        if row.get('result') != 'pass' or not all(named(row.get(f)) for f in ('tester', 'environment', 'actual')) or not utc(row.get('date')):
            block('human:'+case['id'], 'Required human case lacks a complete passing result')
    for task, defect in defects.items():
        if defect['blocking'] and (defect['status'] != 'Done' or not defect['retested']):
            block('defect:'+task, 'Blocking defect needs explicit closure and fresh-candidate passing retest')
    for task, status in prerequisites.items():
        if status != 'Done': block('prerequisite:'+task, 'Required delivery prerequisite is '+status)
    valid = (isinstance(decision, dict) and decision.get('accepted') is True and named(decision.get('owner')) and
             utc(decision.get('date')) and decision.get('sourceSha') == candidate['sourceSha'] and
             decision.get('apkSha256') == candidate['apk']['sha256'] and decision.get('reportDigest') == digest)
    deferrals = decision.get('deferrals', []) if valid else []
    if not isinstance(deferrals, list): deferrals = []
    accepted = {d.get('key'): d for d in deferrals if isinstance(d, dict) and
                all(named(d.get(f)) for f in ('key', 'owner', 'rationale', 'risk')) and utc(d.get('date'))}
    deferred = [dict(p, decision=accepted[p['key']]) for p in problems if p['key'] in accepted and not p['key'].startswith('prerequisite:')]
    unresolved = [p for p in problems if p['key'] not in {d['key'] for d in deferred}]
    if not valid: unresolved.append({'key': 'owner-acceptance', 'reason': 'No explicit owner decision for this exact source, APK and report'})
    return {'candidate': candidate['id'], 'ready': not unresolved, 'blocking': unresolved, 'deferred': deferred,
            'observedProblems': problems, 'reportDigest': digest, 'ownerAccepted': bool(valid)}


def evaluate(args, state, body, decision=None):
    from testing import validate_record
    records = [json.loads(p.read_text()) for p in args.archive.glob('*.json')]
    for record in records: validate_record(record)
    candidate = state['candidate']
    build = next((r for r in records if r['recordId'] == candidate['buildRecord']), None)
    if not build or build['suite'] != 'candidate-build' or build['status'] != 'passed' or build['source']['dirty'] or build['source']['sha'] != candidate['sourceSha'] or not any(
            report.get('sha256') == candidate['apk']['sha256'] for report in build.get('reports', [])):
        raise ValueError('Candidate build binding is missing or invalid')
    artifact = args.backlog_root / '.local/testing-releases' / (candidate['id']+'.apk')
    if hashlib.sha256(artifact.read_bytes()).hexdigest() != candidate['apk']['sha256']:
        raise ValueError('Registered candidate artifact changed')
    _, _, _, rows = outcome_rows(body)
    defects = {}
    for path in sorted(artifact.parent.glob('*.json')):
        old = json.loads(path.read_text())
        for defect in old.get('defects', {}).values():
            task = defect['taskId']
            view = json.loads(backlog(args.backlog_root, 'task', task, '--json'))['task']
            retested = (old['candidate']['apk']['sha256'] != candidate['apk']['sha256'] and any(
                r['case'] == defect['case'] and r['result'] == 'pass' and r['defect'] == task and
                r['retestOf'] == old['candidate']['id']+'/'+defect['case'] for r in rows))
            defects[task] = {'blocking': defect['blocking'], 'status': view['status'], 'retested': retested}
    if any(row.get('defect') and row['defect'] not in defects for row in rows):
        raise ValueError('Report links a defect without retained finding/disposition metadata; review before readiness')
    gate = json.loads(backlog(args.backlog_root, 'task', args.gate_task, '--json'))['task']
    prerequisites = {task: json.loads(backlog(args.backlog_root, 'task', task, '--json'))['task']['status']
                     for task in gate['dependencies']}
    suites = at_revision(candidate['sourceSha'], 'testing/suites.json')['suites']
    return assess(candidate, state['cases'], rows, records, suites, defects,
                  decision if decision is not None else decision_from_body(body), review_digest(body), prerequisites)


def readiness(args):
    with candidate_state(args) as (state, _):
        body = document_body(args.backlog_root, state['docId'])
        result = evaluate(args, state, body)
        print(json.dumps(result, indent=2))
        return 0 if result['ready'] else 1


def record_decision(args):
    decision = json.loads(args.decision.read_text())
    with candidate_state(args) as (state, path):
        before = document_body(args.backlog_root, state['docId'])
        result = evaluate(args, state, before, decision)
        if not result['ready']:
            raise ValueError('Decision cannot approve this report: '+json.dumps(result['blocking']))
        body = without_decision(before) + decision_block(decision)
        save_review(args, state, path, before, body)
        print(json.dumps({'candidate': args.candidate, 'ownerDecisionRecorded': True, 'deferred': result['deferred']}))
    return 0
