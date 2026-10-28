"""Generate the small Backlog-specific index beside Allure execution reports."""
from concurrent.futures import ThreadPoolExecutor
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
    if not path.is_relative_to(ROOT) or path.suffix not in ('.feature', '.java', '.md', '.json') or not path.is_file():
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
    for line in path.read_text().splitlines():
        if line.strip().startswith(('Scenario:', 'Scenario Outline:')):
            selected = line.split(':', 1)[1].strip() == case.get('scenario')
        elif selected and line.strip().startswith(('Given ', 'When ', 'Then ', 'And ', 'But ')):
            steps.append(line.strip())
    return '\n'.join(steps) or 'See source / manual reproduction'


def render(output, index, catalog, tasks):
    output.mkdir(parents=True, exist_ok=True)
    (output / 'evidence.json').write_text(json.dumps(index, indent=2) + '\n')
    (output / 'tasks.json').write_text(json.dumps(tasks, indent=2) + '\n')
    task_map = {task['id']: task for task in tasks}
    latest = {}
    for run in index['runs']:
        if run['currentSource']:
            for case in run['cases']:
                latest[case['caseId']] = (case, run)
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
            refs.append(criterion['taskId'] + ' #' + str(criterion['index']))
        outcome = result[0]['status'] if result else 'No current result'
        note = ' · Mapping changed; review required' if identity in changed else ''
        case_rows.append('<tr data-context="{context}" data-status="{status}" data-automation="{automation}"><td><strong>{name}</strong><small>{identity} · {context} · {automation} · {status}</small><pre>{steps}</pre><p>Expected: {expected}</p>{source}<small>{refs}</small></td><td>{state}<strong>{outcome}</strong>{note}</td></tr>'.format(
            context=escape(case['context'], quote=True), status=escape(case['status'], quote=True),
            automation=escape(case['automation'], quote=True), name=escape(case['name']), identity=escape(identity),
            steps=escape(steps_text(case)), expected=escape(case.get('expected', 'Unavailable')),
            source=source_link(case['source'], output), refs=escape(', '.join(refs)), state=state, outcome=escape(outcome), note=note))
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
</style><main><div class="eyebrow">WACKEN · RELEASE QUALITY</div><h1>Testing dashboard</h1><p class="muted">Cases, acceptance coverage and attributable automation evidence.</p>
<nav><a href="#cases">Test cases</a><a href="#coverage">Acceptance coverage</a><a href="#automation">Automation</a><a href="#releases">Release reports</a><a href="evidence.json">Evidence JSON</a></nav>
<div class="cards"><div class="card"><span class="number">CASECOUNT</span>Catalog cases</div><div class="card"><span class="number">GAPCOUNT</span>Unmapped criteria in snapshot</div><div class="card"><span class="number">RUNCOUNT</span>Retained suite attempts</div></div>
<div class="notice"><strong>Evidence is incomplete · owner acceptance is separate</strong>Test counts are not business coverage. Old task criteria can be historical or superseded. Missing current evidence and changed mappings remain visible.<small>Source: SOURCE · generated GENERATED</small></div>
<div class="filters"><input id="search" aria-label="Search cases and acceptance criteria" placeholder="Search feature, case, task or criterion"><select id="context" aria-label="Capability"><option value="">All capabilities</option>OPTIONS</select><select id="status" aria-label="Case status"><option value="">All case states</option><option>active</option><option>superseded</option><option>manual</option></select><select id="automation" aria-label="Automation type"><option value="">All automation</option><option>cucumber</option><option>junit</option><option>manual</option><option>stage</option></select></div>
<section id="cases"><h2>Test cases</h2><p>Initial three preserved QA examples; expanded business features remain tracked separately.</p><div class="scroll"><table><thead><tr><th>Purpose, reproduction and source</th><th>Coverage and latest current result</th></tr></thead><tbody>CASEROWS</tbody></table></div></section>
<details id="coverage"><summary><h2>Acceptance coverage · expand to inspect criteria</h2></summary><p>Literal Backlog criterion snapshot. Completed tasks retain their historical state; gaps are not silently validated.</p><div class="scroll"><table><thead><tr><th>Task and acceptance criterion</th><th>Evidence mapping</th></tr></thead><tbody>COVERAGEROWS</tbody></table></div></details>
<section id="automation"><h2>Automation suites</h2><p>Current-source status. Retained prior runs remain available in the evidence bundle.</p><p>EXECUTIONLINK</p><table><thead><tr><th>Expected suite</th><th>Status</th></tr></thead><tbody>SUITEROWS</tbody></table></section>
<details><summary><h2>Historical BDD audit · reconciled tasks</h2></summary><table><thead><tr><th>Task</th><th>State</th><th>Reconciliation</th></tr></thead><tbody>AUDITROWS</tbody></table></details>
<section id="releases"><h2>Release reports</h2><p>No release candidate report has been generated. Candidate APK evidence and human test results must be supplied explicitly.</p></section>
<footer><small>Local generated view · no browser write service · automated results never imply human approval</small></footer></main>
<script>const controls=['search','context','status','automation'].map(id=>document.getElementById(id));function filter(){const [q,c,s,a]=controls.map(x=>x.value.toLowerCase());document.querySelectorAll('#cases tbody tr,#coverage tbody tr').forEach(row=>{row.hidden=!(row.textContent.toLowerCase().includes(q)&&(!c||(row.dataset.context||'').toLowerCase()===c)&&(!s||!row.dataset.status||row.dataset.status.toLowerCase()===s)&&(!a||!row.dataset.automation||row.dataset.automation.toLowerCase()===a));});}controls.forEach(x=>x.addEventListener('input',filter));</script></html>'''
    replacements = {'CASECOUNT': str(len(catalog['cases'])), 'GAPCOUNT': str(gaps), 'RUNCOUNT': str(len(index['runs'])),
                    'SOURCE': escape(index['source']['sha'][:12] + (' · local edits' if index['source']['dirty'] else ' · clean')),
                    'GENERATED': escape(index['generatedAt']), 'OPTIONS': options, 'CASEROWS': ''.join(case_rows),
                    'COVERAGEROWS': ''.join(coverage_rows), 'SUITEROWS': suite_rows, 'AUDITROWS': audit_rows,
                    'EXECUTIONLINK': '<a href="execution/index.html">Open Allure execution report</a>' if (output / 'execution/index.html').exists() else 'Allure execution report not generated yet.'}
    for key, value in replacements.items():
        html = html.replace(key, value)
    (output / 'index.html').write_text(html)
