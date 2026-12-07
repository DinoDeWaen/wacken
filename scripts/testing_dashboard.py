"""Generate the small Backlog-specific index beside Allure execution reports."""
from concurrent.futures import ThreadPoolExecutor
from collections import Counter
import hashlib
from html import escape
import json
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parents[1]


def snapshot_tasks():
    listing = json.loads(subprocess.check_output(['backlog', 'task', 'list', '--json'], cwd=ROOT))

    def read(task):
        full = json.loads(subprocess.check_output(['backlog', 'task', task['id'], '--json'], cwd=ROOT))['task']
        return {key: full.get(key) for key in ['id', 'title', 'status', 'labels', 'milestone', 'updatedAt', 'acceptanceCriteria']}

    with ThreadPoolExecutor(max_workers=6) as pool:
        return list(pool.map(read, listing['tasks']))


def source_link(source, output):
    path = (ROOT / source).resolve()
    if not path.is_relative_to(ROOT) or path.suffix not in ('.feature', '.java', '.md', '.json', '.py', '.sql', '.sh', '.ts', '.js', '.mjs', '.gradle') or not path.is_file():
        return escape(source) + ' (source unavailable)'
    target = 'sources/' + hashlib.sha256(source.encode()).hexdigest()[:16] + '.txt'
    (output / target).parent.mkdir(parents=True, exist_ok=True)
    from testing import safe_text
    (output / target).write_text(safe_text(path.read_text()))
    return '<a href="' + target + '">' + escape(source) + '</a>'


def steps_text(case):
    path = (ROOT / case['source']).resolve()
    if not path.is_relative_to(ROOT) or not path.is_file() or path.suffix != '.feature':
        return case.get('steps', 'See source / manual reproduction')
    selected = False
    steps = []
    background = []
    in_background = False
    for line in path.read_text().splitlines():
        if line.strip().startswith('Background:'):
            in_background = True
        elif line.strip().startswith(('Scenario:', 'Scenario Outline:')):
            in_background = False
            selected = line.split(':', 1)[1].strip() == case.get('scenario')
            if selected:
                steps = list(background)
        elif line.strip().startswith(('Given ', 'When ', 'Then ', 'And ', 'But ')):
            if in_background:
                background.append(line.strip())
            elif selected:
                steps.append(line.strip())
    return '\n'.join(steps) or 'See source / manual reproduction'


def run_history(index, output, archive):
    rows = []
    for run in reversed(index['runs']):
        counts = Counter(case['status'] for case in run['cases'])
        count_text = ' · '.join(status + ': ' + str(counts[status]) for status in
                                ['passed', 'failed', 'error', 'skipped', 'blocked', 'missing'])
        detail = output / 'runs' / run['recordId'] / 'index.html'
        link = '<a href="runs/'+run['recordId']+'/index.html">Inspect in Allure</a>' if detail.exists() else 'Detailed HTML outside the retained 30-run window or not generated'
        log_link = 'Log unavailable'
        if run.get('log'):
            log = archive / run['log']
            if log.is_file() and not log.is_symlink() and hashlib.sha256(log.read_bytes()).hexdigest() == run.get('logSha256'):
                target = output / 'logs' / (run['recordId'] + '.txt')
                target.parent.mkdir(parents=True, exist_ok=True)
                from testing import safe_text
                target.write_text(safe_text(log.read_text()))
                log_link = '<a href="logs/'+run['recordId']+'.txt">Exact sanitized command log</a>'
        metrics = [metric for case in run['cases'] for metric in case.get('metrics', [])]
        metrics_text = '\n'.join(json.dumps(m, sort_keys=True) for m in metrics) or 'No emitted coverage/measurement values'
        rows.append('<tr data-date="{date}" data-result="{result}"><td><strong>{suite} · {result}</strong>{origin} · {fresh}<small>{date_time} · candidate: {candidate}</small><code>{sha}</code><small>{branch} · {environment} · run {run_id} · attempt {attempt}</small>{link}<br>{log_link}</td><td>{counts}<p>{duration} ms</p><pre>{metrics}</pre><small>Expected/actual operands are unavailable unless emitted; open Allure for case values and steps.</small></td></tr>'.format(
            date=escape(run['startedAt'][:10], quote=True), result=escape(run['status'], quote=True), suite=escape(run['suite']),
            origin=escape(run['origin']), fresh='Current source' if run['currentSource'] else 'Stale source',
            date_time=escape(run['startedAt']), candidate=escape(run.get('candidateId') or 'None assigned'),
            sha=escape(run['source']['sha']), branch=escape(run['source']['branch']), environment=escape(run['environment']),
            run_id=escape(run['runId']), attempt=escape(run['attempt']), link=link, log_link=log_link,
            counts=escape(count_text), duration=run.get('durationMs', 'Unavailable'), metrics=escape(metrics_text)))
    return '<section id="history"><h2>Run history</h2><p>All retained attempts remain visible; detailed Allure pages are generated for the latest 30. Compare the same suite and environment for duration/failure/coverage trends. Missing samples are never interpolated.</p><div class="filters"><input id="run-search" aria-label="Filter run history" placeholder="Candidate, source, branch, suite or environment"><select id="run-result" aria-label="Run result"><option value="">All outcomes</option>'+''.join('<option>'+s+'</option>' for s in ['passed','failed','error','skipped','blocked','cancelled','running','missing','not-applicable'])+'</select><label>From UTC <input type="date" id="run-from"></label><label>Through UTC <input type="date" id="run-to"></label></div><div class="scroll"><table><thead><tr><th>Identity, source and evidence</th><th>Observed counts and measurements</th></tr></thead><tbody>'+''.join(rows)+'</tbody></table></div></section><script>const runControls=["run-search","run-result","run-from","run-to"].map(id=>document.getElementById(id));function filterRuns(){const [q,s,f,t]=runControls.map(x=>x.value.toLowerCase());document.querySelectorAll("#history tbody tr").forEach(row=>row.hidden=!(row.textContent.toLowerCase().includes(q)&&(!s||row.dataset.result===s)&&(!f||row.dataset.date>=f)&&(!t||row.dataset.date<=t)));}runControls.forEach(x=>x.addEventListener("input",filterRuns));</script>'


def render(output, index, catalog, tasks, archive=None, backlog_root=ROOT):
    output.mkdir(parents=True, exist_ok=True)
    (output / 'evidence.json').write_text(json.dumps(index, indent=2) + '\n')
    (output / 'tasks.json').write_text(json.dumps(tasks, indent=2) + '\n')
    task_map = {task['id']: task for task in tasks}
    latest = {}
    for run in index['runs']:
        if run['currentSource']:
            for case in run['cases']:
                latest[case['caseId']] = (case, run)
    grouped={}
    for observed,run in latest.values():
        grouped.setdefault(observed.get('catalogCaseId') or observed['caseId'],[]).append((observed,run))
    for identity,variants in grouped.items():
        statuses={case['status'] for case,_ in variants}
        status=next((s for s in ('failed','error','blocked','cancelled','running','missing') if s in statuses),
                    next(iter(statuses)) if len(statuses)==1 else 'mixed')
        latest[identity]=({'status':status},variants[-1][1])
    mappings = {}
    case_rows = []
    changed = set()
    for case in catalog['cases']:
        identity = case['caseId']
        result = latest.get(identity)
        state = 'Manual only' if case['automation'] == 'manual' else 'Mapped, executed' if result and result[0]['status'] not in ('skipped', 'missing') else 'Mapped, not run'
        refs = []
        for criterion in case.get('criteria', []):
            key = (criterion['taskId'], criterion['index'])
            current = next((c for c in (task_map.get(key[0], {}).get('acceptanceCriteria') or []) if c['index'] == key[1]), None)
            if current and current['text'] == criterion['text']:
                mappings.setdefault(key, []).append((case, state))
            else:
                changed.add(identity)
            refs.append(criterion['taskId'] + ' #' + str(criterion['index']) + (' (partial scope)' if criterion.get('coverage') == 'partial' else ''))
        outcome = result[0]['status'] if result else 'No current result'
        note = ' · Mapping changed; review required' if identity in changed else ''
        case_rows.append('<tr data-context="{context}" data-status="{status}" data-automation="{automation}"><td><strong>{name}</strong><small>{identity} · {context} · {automation} · {status}</small><pre>{steps}</pre><p>Expected: {expected}</p>{source}<small>{refs}</small></td><td>{state}<strong>{outcome}</strong><small>Level: {level} · {execution}</small><p>{scope}</p><small>{limits}</small>{note}</td></tr>'.format(
            context=escape(case['context'], quote=True), status=escape(case['status'], quote=True),
            automation=escape(case['automation'], quote=True), name=escape(case['name']), identity=escape(identity),
            steps=escape(steps_text(case)), expected=escape(case.get('expected', 'Unavailable')),
            source=source_link(case['source'], output), refs=escape(', '.join(refs)), state=state, outcome=escape(outcome), note=note,
            level=escape(case.get('level','unclassified')), execution=escape(case.get('execution','default')),
            scope=escape(case.get('coverageScope','See reviewed test boundary in the full inventory')),
            limits=escape(case.get('evidenceLimits',''))))
    coverage_rows = []
    gaps = 0
    for task in tasks:
        for criterion in task.get('acceptanceCriteria') or []:
            matches = mappings.get((task['id'], criterion['index']), [])
            state = ', '.join(sorted({s for _, s in matches})) if matches else 'Unmapped acceptance gap'
            if not matches:
                gaps += 1
            context = matches[0][0]['context'] if matches else 'Unmapped'
            coverage_rows.append('<tr data-context="{context}"><td><strong>{task} #{number} · {title}</strong><small>{status} task · {refs}</small>{text}</td><td>{state}</td></tr>'.format(
                context=escape(context, quote=True), task=escape(task['id']), number=criterion['index'], title=escape(task['title']),
                status=escape(task['status']), refs=escape(', '.join(c['caseId'] for c, _ in matches)), text=escape(criterion['text']), state=state))
    suite_rows = ''.join('<tr><td>'+escape(s['name'])+'</td><td>'+escape(s['status'])+'</td></tr>' for s in index['suites'])
    audit_rows = ''.join('<tr><td>'+escape(row['taskId'])+'</td><td>'+escape(row['status'])+'</td><td>'+escape(row['note'])+'</td></tr>' for row in catalog.get('historicalAudit', []))
    contexts = sorted({case['context'] for case in catalog['cases']} | {'Unmapped'})
    options = ''.join('<option>'+escape(context)+'</option>' for context in contexts)
    html = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Wacken · Testing dashboard</title><style>
:root{color-scheme:dark;--bg:#101318;--panel:#1b2029;--line:#394353;--ink:#eef2f8;--muted:#b0bed0;--accent:#ffc76e}*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--ink);font:16px/1.55 system-ui,sans-serif}main{max-width:1280px;margin:auto;padding:40px 24px}h1{font-size:38px;margin:8px 0}h2{margin-top:48px}a{color:#9dcaff}nav{display:flex;gap:22px;flex-wrap:wrap;margin:24px 0}.eyebrow{color:var(--accent);font-weight:700;letter-spacing:.15em}.cards{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:16px}.card,.notice{padding:20px;background:var(--panel);border:1px solid var(--line);border-radius:12px}.number{display:block;font-size:30px;font-weight:700}.notice{margin:24px 0;border-left:4px solid var(--accent)}small{display:block;color:var(--muted);margin:8px 0}strong{display:block}table{width:100%;border-collapse:collapse;background:var(--panel)}td,th{padding:16px;text-align:left;vertical-align:top;border-bottom:1px solid var(--line)}td:last-child{min-width:190px}pre{font:14px/1.6 ui-monospace,monospace;white-space:pre-wrap;overflow-wrap:anywhere}input,select{background:var(--panel);color:var(--ink);border:1px solid var(--line);border-radius:8px;padding:12px;font:inherit}input{flex:1;min-width:200px}.filters{display:flex;gap:10px;flex-wrap:wrap;position:sticky;top:0;background:var(--bg);padding:14px 0;z-index:1}.scroll{overflow:auto}code{overflow-wrap:anywhere}.muted{color:var(--muted)}[hidden]{display:none!important}@media(max-width:650px){main{padding:24px 12px}h1{font-size:30px}td,th{padding:10px}.filters{position:static}}
section[id],details[id]{scroll-margin-top:180px}@media(max-width:650px){section[id],details[id]{scroll-margin-top:24px}}
</style><main><div class="eyebrow">WACKEN · RELEASE QUALITY</div><h1>Testing dashboard</h1><p class="muted">Cases, acceptance coverage and attributable automation evidence.</p>
<nav><a href="#inventory">All tests &amp; levels</a><a href="#cases">BDD cases</a><a href="#coverage">Acceptance coverage</a><a href="#automation">Automation</a><a href="#releases">Release reports</a><a href="evidence.json">Evidence JSON</a></nav>
<div class="cards"><div class="card"><span class="number">DEFINITIONCOUNT</span>Source test/check definitions</div><div class="card"><span class="number">CASECOUNT</span>BDD catalog cases</div><div class="card"><span class="number">GAPCOUNT</span>Unmapped criteria in snapshot</div><div class="card"><span class="number">RUNCOUNT</span>Retained suite attempts</div></div>
<div class="notice"><strong>Evidence is incomplete · owner acceptance is separate</strong>Test counts are not business coverage. Old task criteria can be historical or superseded. Missing current evidence and changed mappings remain visible.<small>Source: SOURCE · generated GENERATED</small></div>
TESTINVENTORY
<div class="filters"><input id="search" aria-label="Search cases and acceptance criteria" placeholder="Search feature, case, task or criterion"><select id="context" aria-label="Capability"><option value="">All capabilities</option>OPTIONS</select><select id="status" aria-label="Case status"><option value="">All case states</option><option>active</option><option>superseded</option><option>manual</option></select><select id="automation-filter" aria-label="Automation type"><option value="">All automation</option><option>cucumber</option><option>junit</option><option>manual</option><option>stage</option></select></div>
<section id="cases"><h2>Test cases</h2><p>Executable delivered-feature cases. Application, system/API and native evidence have separate scopes; future product behavior stays in the domain milestone.</p><div class="scroll"><table><thead><tr><th>Purpose, reproduction and source</th><th>Coverage and latest current result</th></tr></thead><tbody>CASEROWS</tbody></table></div></section>
<details id="coverage"><summary><h2>Acceptance coverage · expand to inspect criteria</h2></summary><p>Literal Backlog criterion snapshot. Completed tasks retain their historical state; gaps are not silently validated.</p><div class="scroll"><table><thead><tr><th>Task and acceptance criterion</th><th>Evidence mapping</th></tr></thead><tbody>COVERAGEROWS</tbody></table></div></details>
<section id="automation"><h2>Automation suites</h2><p>Current-source status. Retained prior runs remain available in the evidence bundle.</p><p>EXECUTIONLINK</p><table><thead><tr><th>Expected suite</th><th>Status</th></tr></thead><tbody>SUITEROWS</tbody></table></section>
RUNHISTORY
<details><summary><h2>Historical BDD audit · reconciled tasks</h2></summary><table><thead><tr><th>Task</th><th>State</th><th>Reconciliation</th></tr></thead><tbody>AUDITROWS</tbody></table></details>
RELEASEREPORTS
<footer><small>Local generated view · no browser write service · automated results never imply human approval</small></footer></main>
<script>const controls=['search','context','status','automation-filter'].map(id=>document.getElementById(id));function filter(){const [q,c,s,a]=controls.map(x=>x.value.toLowerCase());document.querySelectorAll('#cases tbody tr,#coverage tbody tr').forEach(row=>{row.hidden=!(row.textContent.toLowerCase().includes(q)&&(!c||(row.dataset.context||'').toLowerCase()===c)&&(!s||!row.dataset.status||row.dataset.status.toLowerCase()===s)&&(!a||!row.dataset.automation||row.dataset.automation.toLowerCase()===a));});}controls.forEach(x=>x.addEventListener('input',filter));</script></html>'''
    replacements = {'CASECOUNT': str(len(catalog['cases'])), 'GAPCOUNT': str(gaps), 'RUNCOUNT': str(len(index['runs'])),
                    'SOURCE': escape(index['source']['sha'][:12] + (' · local edits' if index['source']['dirty'] else ' · clean')),
                    'GENERATED': escape(index['generatedAt']), 'OPTIONS': options, 'CASEROWS': ''.join(case_rows),
                    'COVERAGEROWS': ''.join(coverage_rows), 'SUITEROWS': suite_rows, 'AUDITROWS': audit_rows,
                    'RUNHISTORY': run_history(index, output, archive or ROOT / '.local/testing-evidence'),
                    'EXECUTIONLINK': '<a href="execution/index.html">Open Allure execution report</a>' if (output / 'execution/index.html').exists() else 'Allure execution report not generated yet.'}
    from testing_release import export_reports
    replacements['RELEASEREPORTS'] = export_reports(output, backlog_root)
    from testing_inventory import build_inventory, inventory_html
    inventory = build_inventory(ROOT, catalog, index, json.loads((ROOT / 'testing/test-map.json').read_text()))
    (output / 'inventory.json').write_text(json.dumps(inventory, indent=2)+'\n')
    replacements['TESTINVENTORY'] = inventory_html(inventory, lambda source: source_link(source, output))
    replacements['DEFINITIONCOUNT'] = str(inventory['stats']['definitions'])
    for key, value in replacements.items():
        html = html.replace(key, value)
    (output / 'index.html').write_text(html)
