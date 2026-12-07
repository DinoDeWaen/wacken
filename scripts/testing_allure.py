"""Translate validated evidence into plain-text-only Allure results."""
from datetime import datetime
import hashlib
from html import escape
import json
import re
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
ALLURE = ROOT / 'tools/testing/node_modules/.bin/allure'
STATUSES = {'passed': 'passed', 'failed': 'failed', 'error': 'broken', 'skipped': 'skipped'}


def text(value):
    # No descriptionHtml, raw HTML/DOM attachments or sanitizer configuration.
    return escape(str(value), quote=True)


def result_files(folder, runs, archive, traces=None):
    folder.mkdir(parents=True, exist_ok=True)
    for run in runs:
        start = int(datetime.fromisoformat(run['startedAt']).timestamp() * 1000)
        log_text = None
        if run.get('log'):
            log = archive / run['log']
            if log.is_file() and not log.is_symlink() and hashlib.sha256(log.read_bytes()).hexdigest() == run.get('logSha256'):
                from testing import safe_text
                log_text = safe_text(log.read_text())
        for case in run['cases']:
            trace = (traces or {}).get((run['recordId'],case['caseId']),{})
            identity = hashlib.sha256((run['recordId'] + case['caseId']).encode()).hexdigest()
            attachment = identity + '-attachment.txt' if log_text is not None else None
            if attachment:
                (folder / attachment).write_text(log_text)
            history = hashlib.sha256((run['suite'] + run['environment'] + case['caseId']).encode()).hexdigest()
            duration = case.get('durationMs', run.get('durationMs', 0))
            value = {'uuid': identity, 'historyId': history, 'testCaseId': history,
                     'name': text(case['name']), 'fullName': text(run['suite'] + ':' + case['caseId']),
                     'status': STATUSES.get(case['status'], 'unknown'), 'start': start, 'stop': start + duration,
                     'statusDetails': {'message': text('Original outcome: ' + case['status'] + '. ' + case.get('detail', ''))},
                     'description': text(case.get('valuesUnavailable', 'Actual emitted values are listed below') +
                                         '. Case timestamp is anchored to command start; individual start offsets are unavailable.'),
                     'labels': [{'name': key, 'value': text(item)} for key, item in
                                [('suite', run['suite']), ('host', run['environment']), ('tag', run['source']['sha']),
                                 ('tag', run['origin']), ('tag', 'current source' if run['currentSource'] else 'stale source')]],
                     'parameters': [{'name': key, 'value': text(item), 'excluded': True} for key, item in
                                    [('caseId', case['caseId']), ('source', run['source']['sha']), ('attempt', run['attempt']),
                                     ('expected', case.get('expected') if case.get('expected') is not None else 'Unavailable'),
                                     ('actual', case.get('actual') if case.get('actual') is not None else 'Unavailable')]],
                     'attachments': [{'name': 'Sanitized command log', 'source': attachment, 'type': 'text/plain'}] if attachment else [],
                     'steps': [{'name': text(step['name']), 'status': STATUSES.get(step['status'], 'unknown')}
                               for step in case.get('steps', [])]}
            for metric in case.get('metrics', []):
                value['parameters'].append({'name': text(metric['name']), 'value': text(json.dumps(metric)), 'excluded': True})
            level=trace.get('level','unclassified')
            value['labels'] += [{'name':'testLevel','value':text(level)}, {'name':'tag','value':text('level: '+level)},
                                {'name':'tag','value':text('style: '+trace.get('style','unclassified'))}]
            for feature in trace.get('features',[]):
                value['labels'].append({'name':'feature','value':text(feature)})
            value['labels'].append({'name':'tag','value':text('feature mapping: '+trace.get('mappingScope','unmapped'))})
            value['description'] += text(' Mapping scope: '+trace.get('mappingScope','unmapped')+'. '+trace.get('rationale','No exact source definition was matched; test level and feature are unclassified.')+' '+trace.get('limits','')+
                                         (' Historical execution is associated with the current source mapping; it is not current evidence.' if not run['currentSource'] else ''))
            if trace.get('source'):
                value['parameters'].append({'name':'testDefinition','value':text(trace['source']+':'+str(trace['line'])),'excluded':True})
            (folder / (identity + '-result.json')).write_text(json.dumps(value))


def offline_html(target):
    path = target / 'index.html'
    html = path.read_text()
    html = re.sub(r'<script\b[^>]*\bsrc=["\']https?://[^>]+>.*?</script>', '', html, flags=re.S | re.I)
    html = re.sub(r'<script\b[^>]*>[^<]*?gtag\([^<]*?</script>', '', html, flags=re.S | re.I)
    policy = "default-src 'self' data: blob:; script-src 'self' 'unsafe-inline' blob:; style-src 'self' 'unsafe-inline'; connect-src 'self' data: blob:; img-src 'self' data: blob:; font-src 'self' data:; frame-src 'self' data: blob:; object-src 'none'; base-uri 'self'; form-action 'none'"
    html = html.replace('<head>', '<head><meta http-equiv="Content-Security-Policy" content="'+policy+'">', 1)
    path.write_text(html)


def generate(output, index, archive):
    if not ALLURE.is_file():
        raise ValueError('Install pinned reporting tools first: npm ci --prefix tools/testing --ignore-scripts')
    selected = index['runs'][-30:]
    from testing_inventory import build_inventory
    manifest=json.loads((ROOT/'testing/test-map.json').read_text())
    inventory=build_inventory(ROOT,json.loads((ROOT/'testing/catalog.json').read_text()),index,manifest)
    definitions={d['id']:d for d in inventory['definitions']}
    features={f['id']:f['name'] for f in inventory['features']}
    traces={}
    for observation in inventory['observations']:
        definition=definitions.get(observation['definitionId'])
        if definition:
            traces[(observation['recordId'],observation['caseId'])]=dict(definition,features=[features[f] for f in definition['featureIds']],
                mappingScope=definition['mappingScope']+' / '+definition['mappingState'])
    # Recompute history from available evidence, so regenerating adds no samples.
    with tempfile.TemporaryDirectory(prefix='wacken-allure-') as tmp:
        tmp = Path(tmp)
        for run in selected:
            inputs = tmp / run['recordId']
            result_files(inputs, [run], archive, traces)
            history_id = hashlib.sha256((run['suite'] + run['environment']).encode()).hexdigest()
            target = output / 'runs' / run['recordId']
            subprocess.run([str(ALLURE), 'awesome', '--single-file', '--output', str(target),
                            '--history-path', str(tmp / (history_id + '.jsonl')), str(inputs)], check=True,
                           stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
            offline_html(target)
        latest = {}
        for run in index['runs']:
            if run['currentSource']:
                latest[run['suite']] = run
        inputs = tmp / 'current'
        result_files(inputs, latest.values(), archive, traces)
        subprocess.run([str(ALLURE), 'awesome', '--single-file', '--output', str(output / 'execution'), str(inputs)],
                       check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
        offline_html(output / 'execution')
