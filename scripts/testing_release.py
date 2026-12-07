"""Candidate-specific Backlog documents; automation never writes human results."""
import hashlib
import fcntl
from html import escape
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
from urllib.parse import urlparse
import uuid

ROOT = Path(__file__).resolve().parents[1]
AUTO_START = '<!-- testing:auto:start -->'
AUTO_END = '<!-- testing:auto:end -->'


def backlog(root, *args):
    # Bun-based Backlog versions can exit before a large piped stdout flushes.
    # A regular-file sink retains complete native CLI output before we read it.
    with tempfile.TemporaryFile(mode='w+', encoding='utf-8') as output:
        subprocess.run(['backlog', *args], cwd=root, stdout=output, text=True, check=True)
        output.seek(0)
        return output.read()


def document_body(root, doc_id):
    raw = backlog(root, 'doc', 'view', doc_id, '--plain')
    return re.sub(r'\A---\r?\n.*?\r?\n---\r?\n', '', raw, count=1, flags=re.S).lstrip('\n')


def md(value):
    return escape(str(value)).replace('|', '&#124;').replace('[', '&#91;').replace(']', '&#93;').replace('`', '&#96;').replace('\n', ' ')


def sdk_directory(explicit):
    if explicit:
        return explicit
    sdk = os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT')
    props = ROOT / 'local.properties'
    if not sdk and props.exists():
        match = re.search(r'^sdk\.dir=(.+)$', props.read_text(), re.M)
        if match:
            sdk = match[1].replace('\\:', ':').replace('\\ ', ' ')
    sdk = Path(sdk) if sdk else Path.home() / 'Library/Android/sdk'
    preferred = sdk / 'build-tools/36.0.0'
    if preferred.is_dir():
        return preferred
    raise ValueError('Android build-tools36.0.0 unavailable; supply --sdk-tools directory')


def apk_identity(apk, sdk):
    verify = subprocess.run([str(sdk / 'apksigner'), 'verify', '--verbose', '--print-certs', str(apk)],
                            capture_output=True, text=True)
    if verify.returncode:
        raise ValueError('APK signing verification failed; no candidate document was created')
    signer = re.search(r'Signer #1 certificate SHA-256 digest:\s*([a-fA-F0-9:]+)', verify.stdout)
    badging = subprocess.check_output([str(sdk / 'aapt'), 'dump', 'badging', str(apk)], text=True)
    package = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging)
    minimum = re.search(r"sdkVersion:'(\d+)'", badging)
    if not signer or not package or not minimum:
        raise ValueError('Incomplete APK signer/package metadata')
    certificate = signer[1].replace(':', '').lower()
    if len(certificate) != 64:
        raise ValueError('Invalid certificate SHA256')
    return {'sha256': hashlib.sha256(apk.read_bytes()).hexdigest(), 'signer': certificate,
            'package': package[1], 'versionCode': int(package[2]), 'versionName': package[3], 'minSdk': int(minimum[1])}


def at_revision(sha, path):
    return json.loads(subprocess.check_output(['git', 'show', sha + ':' + path], cwd=ROOT, text=True))


def checklist(catalog):
    cases = [{'id': 'manual-' + c['caseId'], 'name': c['name'],
              'preconditions': 'Isolated test installation, selected fixture festival/member; no production destructive actions',
              'steps': c.get('scenario', c['name']), 'expected': c['expected'],
              'environment': 'Supported Android API23/API36; both appearances; include relevant large-font checks'}
             for c in catalog['cases'] if c['status'] != 'superseded']
    cases += [
        {'id': 'manual-startup', 'name': 'Install and open cached application',
         'preconditions': 'Use the exact signed candidate APK and disposable/explicitly backed-up test data',
         'steps': 'Install candidate, launch, inspect cached bands/schedule/settings, close and reopen',
         'expected': 'No crash; correct selected festival and cached values; no lost pending work', 'environment': 'API23/API36; dark/light'},
        {'id': 'manual-offline', 'name': 'Offline and recovery',
         'preconditions': 'Isolated test device with known cached fixture/session and pending edit',
         'steps': 'Disable connectivity manually, reopen cached views, edit a fixture rating, restore connectivity and review sync',
         'expected': 'Cached work remains usable; pending edit survives; acknowledged data converges without duplication', 'environment': 'API23/API36; dark/light'},
        {'id': 'manual-upgrade', 'name': 'Supported signed upgrade',
         'preconditions': 'Isolated device with verified same-signer baseline and safe cached/pending fixtures; never uninstall to force update',
         'steps': 'Install the higher-versionCode candidate over the baseline and inspect retained session, preferences, festivals and pending work',
         'expected': 'Compatible update preserves data and launches normally; signed upgrade automation remains required', 'environment': 'Supported baseline/API; both appearances'}]
    return cases


def automated_section(candidate, records, suites):
    source = candidate['sourceSha']
    eligible = [r for r in records if r['source']['sha'] == source and not r['source']['dirty']]
    latest = {}
    for run in sorted(eligible, key=lambda r: (r.get('startedAt', ''), r['recordId'])):
        latest[run['suite']] = run
    lines = [AUTO_START, '## Candidate identity and automated evidence', '',
             '| Field | Value |', '| --- | --- |',
             '| Candidate | '+md(candidate['id'])+' |', '| Source SHA | '+source+' |',
             '| APK SHA256 | '+candidate['apk']['sha256']+' |',
             '| Package/version | '+md(candidate['apk']['package'])+' / '+md(candidate['apk']['versionName'])+' / code '+str(candidate['apk']['versionCode'])+' |',
             '| Signer SHA256 | '+candidate['apk']['signer']+' |',
             '| Baseline | '+md(candidate['baseline']['versionName'])+' / code '+str(candidate['baseline']['versionCode'])+' / '+candidate['baseline']['sha256']+' |',
             '| Installable artifact | [Download candidate]('+candidate['installUrl']+') — verify digest after download |',
             '| Source binding | Clean build record '+candidate['buildRecord']+' and matching APK digest |', '',
             'Only exact-source clean runs count below. Older/mismatched/dirty evidence is excluded.', '',
             '| Required suite | Outcome | Evidence |', '| --- | --- | --- |']
    for suite in suites:
        run = latest.get(suite['id'])
        lines.append('| '+md(suite['name'])+' | '+md(run['status'] if run else 'Missing')+' | '+
                     (md(run['recordId'])+'; '+str(len(run['cases']))+' observed cases/stages' if run else 'No attributable evidence')+' |')
    lines += ['', 'Dashboard: [case/run evidence](http://127.0.0.1:8765). Stage-only checks and unavailable operands remain labelled in that evidence.',
              '', 'Known risk: missing, failed or skipped required evidence blocks readiness. A report does not itself approve publication.', AUTO_END]
    return '\n'.join(lines)


def new_report(candidate, catalog, auto):
    cases = checklist(catalog)
    lines = ['# Release test report — '+candidate['id'], '', auto, '', '## Human checklist', '',
             'Use safe test data and the exact candidate above. These cases start Not run; automation does not fill human results.', '']
    for case in cases:
        lines += ['### '+case['id']+' — '+case['name'], '', '- Preconditions: '+case['preconditions'],
                  '- Environment: '+case['environment'], '- Steps: '+case['steps'], '- Expected: '+case['expected'], '']
    lines += ['## Human outcomes', '', '| Case | Result | Tester | UTC date | Environment | Actual outcome | Evidence | Defect | Retest of |',
              '| --- | --- | --- | --- | --- | --- | --- | --- | --- |']
    lines += ['| '+case['id']+' | Not run | | | | | | | |' for case in cases]
    lines += ['', '## Owner acceptance', '', 'Initial status: Not accepted. Only a valid explicit owner decision for this exact source/APK/report supersedes this default. Record it after required evidence and retests are complete.',
              '', '## Defects, retests and named deferrals', '', 'None recorded. No exception or human execution is inferred.', '']
    return '\n'.join(lines), cases


def _create_candidate(args):
    from testing import validate_record
    if not re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._-]{0,79}', args.id):
        raise ValueError('Candidate ID must be a simple unique identifier')
    uuid.UUID(args.build_record)
    build = json.loads((args.archive / (args.build_record + '.json')).read_text())
    validate_record(build)
    if build['suite'] != 'candidate-build' or build['status'] != 'passed' or build['source']['dirty']:
        raise ValueError('A passed clean-source candidate-build record is required')
    apk_hash = hashlib.sha256(args.apk.read_bytes()).hexdigest()
    if not any(report['sha256'] == apk_hash for report in build.get('reports', [])):
        raise ValueError('APK does not match the recorded build artifact')
    link = urlparse(args.install_url)
    if link.username or link.password or link.scheme not in ('http', 'https') or not link.hostname or (link.scheme == 'http' and link.hostname not in ('127.0.0.1', 'localhost', '::1')) or any(c in args.install_url for c in ['\n', '\r', ')', '<', '>']):
        raise ValueError('Install link must use HTTPS or explicit loopback HTTP without credentials')
    sdk = sdk_directory(args.sdk_tools)
    apk, baseline = apk_identity(args.apk, sdk), apk_identity(args.baseline, sdk)
    if apk['package'] != 'be.wacken.planner' or apk['package'] != baseline['package'] or apk['signer'] != baseline['signer'] or apk['versionCode'] <= baseline['versionCode'] or apk['minSdk'] != 23:
        raise ValueError('Candidate requires the same package/signer and a higher versionCode than baseline')
    candidate = {'id': args.id, 'sourceSha': build['source']['sha'], 'apk': apk, 'baseline': baseline,
                 'buildRecord': args.build_record, 'installUrl': args.install_url}
    registry = args.backlog_root / '.local/testing-releases'
    registry.mkdir(parents=True, exist_ok=True)
    target = registry / (args.id + '.json')
    existing = json.loads(target.read_text()) if target.exists() else None
    if existing and existing['candidate'] != candidate:
        raise ValueError('Candidate identity is immutable; use a new ID for a rebuild/fix')
    catalog = at_revision(candidate['sourceSha'], 'testing/catalog.json')
    suites = at_revision(candidate['sourceSha'], 'testing/suites.json')['suites']
    records = [json.loads(path.read_text()) for path in args.archive.glob('*.json')]
    for record in records:
        validate_record(record)
    auto = automated_section(candidate, records, suites)
    if existing:
        doc_id = existing['docId']
        before = document_body(args.backlog_root, doc_id)
        if not before.strip() and existing.get('state') == 'initializing':
            body, cases = new_report(candidate, catalog, auto)
        elif before.count(AUTO_START) != 1 or before.count(AUTO_END) != 1 or before.index(AUTO_START) > before.index(AUTO_END):
            raise ValueError('Generated-section markers changed; refusing to overwrite document')
        else:
            body = before[:before.index(AUTO_START)] + auto + before[before.index(AUTO_END)+len(AUTO_END):]
            cases = existing['cases']
        if document_body(args.backlog_root, doc_id) != before:
            raise ValueError('Document changed during regeneration; retry after review')
        doc_path = existing['docPath']
    else:
        result = backlog(args.backlog_root, 'doc', 'create', 'Release test report '+args.id, '-p', 'testing/releases', '-t', 'other', '--plain')
        doc_id = re.search(r'Created document (doc-\d+)', result)[1]
        doc_path = re.search(r'^Path: (.+)$', result, re.M)[1]
        body, cases = new_report(candidate, catalog, auto)
        target.write_text(json.dumps({'candidate': candidate, 'docId': doc_id, 'docPath': doc_path,
                                      'cases': cases, 'state': 'initializing'}, indent=2)+'\n')
    backlog(args.backlog_root, 'doc', 'update', doc_id, '--content', body)
    actual = document_body(args.backlog_root, doc_id)
    state = {**(existing or {}), 'candidate': candidate, 'docId': doc_id, 'docPath': doc_path, 'cases': cases, 'state': 'recorded',
             'documentHash': hashlib.sha256(actual.encode()).hexdigest()}
    target.write_text(json.dumps(state, indent=2)+'\n')
    shutil.copyfile(args.apk, registry / (args.id + '.apk'))
    print(json.dumps({'candidate': args.id, 'document': doc_id, 'path': doc_path, 'humanAcceptance': 'Not accepted'}))
    return 0


def create_candidate(args):
    if not re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._-]{0,79}', args.id):
        raise ValueError('Unsafe candidate ID')
    registry = args.backlog_root / '.local/testing-releases'
    registry.mkdir(parents=True, exist_ok=True)
    with (registry / (args.id+'.lock')).open('a') as lock:
        fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        return _create_candidate(args)


def export_reports(output, project):
    links = []

    def export_document(doc_id, name, filename):
        if not re.fullmatch(r'doc-\d+', doc_id):
            raise ValueError('Invalid report document ID')
        body = document_body(project, doc_id)
        target = output / 'reports' / filename
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text('<!doctype html><meta charset="utf-8"><title>'+escape(name)+'</title><style>body{max-width:1000px;margin:40px auto;padding:20px;font:16px/1.6 system-ui}pre{white-space:pre-wrap;overflow-wrap:anywhere}</style><h1>'+escape(name)+'</h1><p>Backlog document '+escape(doc_id)+' is the source of truth. This is a read-only exported copy.</p><pre>'+escape(body)+'</pre>')
        return '<a href="reports/'+filename+'">'+escape(name)+' · '+doc_id+'</a>'

    registry = project / '.local/testing-releases'
    for path in sorted(registry.glob('*.json')):
        state = json.loads(path.read_text())
        candidate = state['candidate']
        identity = candidate['id']
        if not re.fullmatch(r'[A-Za-z0-9][A-Za-z0-9._-]{0,79}', identity):
            raise ValueError('Unsafe candidate identity')
        link = export_document(state['docId'], 'Release test report '+identity, identity+'.html')
        apk = registry / (identity+'.apk')
        if apk.is_file() and not apk.is_symlink() and hashlib.sha256(apk.read_bytes()).hexdigest() == candidate['apk']['sha256']:
            (output / 'releases').mkdir(parents=True, exist_ok=True)
            shutil.copyfile(apk, output / 'releases' / (identity+'.apk'))
            link += ' · <a href="releases/'+identity+'.apk">Verified candidate APK</a>'
        else:
            link += ' · Local APK unavailable'
        links.append('<li>'+link+' · source '+escape(candidate['sourceSha'][:12])+' · human acceptance: inspect document</li>')
    if not links:
        links.append('<li>No release candidate report has been generated. No APK or human result is invented.</li>')
    for template in sorted((project / 'backlog/docs/testing/templates').glob('doc-*.md')):
        match = re.match(r'(doc-\d+) ', template.name)
        if match:
            links.append('<li>'+export_document(match[1], 'Report format template (not a candidate)', match[1]+'.html')+'</li>')
    return '<section id="releases"><h2>Release reports</h2><ul>'+''.join(links)+'</ul></section>'
