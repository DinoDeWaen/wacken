"""Discover tests and join reviewed boundary/feature mappings to real evidence."""
import ast
from collections import Counter, defaultdict
import hashlib
from html import escape
import json
from pathlib import Path
import re

LEVELS = {
    'unit': 'One policy, value, helper or adapter with controlled collaborators; no real external service.',
    'application-component': 'Public application workflow plus domain behavior with controlled ports.',
    'adapter-integration': 'Real filesystem, database or protocol boundary, with its actual environment stated.',
    'native-device': 'Android instrumentation driving or inspecting actual installed UI/device behavior.',
    'system-api': 'Real isolated PostgreSQL/PostgREST system and SQL/HTTP contracts.',
    'system-upgrade': 'Signed baseline-to-candidate installation and retained-state checks.',
    'static-contract': 'Source/XML/configuration assertion; does not execute native UI.',
    'architecture': 'Dependency, module or architecture-map contract.',
    'tooling': 'Build/test/reporting/release-runner behavior; not an Android product feature.',
    'unclassified': 'A new or unsupported test needs explicit boundary review.',
}


def checked_path(root, source):
    path = root / source
    if Path(source).is_absolute() or not path.resolve().is_relative_to(root.resolve()) or path.is_symlink():
        raise ValueError('Unsafe inventory source: '+source)
    return path


def java_definitions(text, source):
    # Ignore examples inside comments/string literals without losing line positions.
    masked = re.sub(r'""".*?"""|"(?:\\.|[^"\\])*"|\x27(?:\\.|[^\x27\\])*\x27|//[^\n]*|/\*.*?\*/',
                    lambda m: re.sub(r'[^\n]', ' ', m[0]), text, flags=re.S)
    package = re.search(r'\bpackage\s+([\w.]+)\s*;', masked)
    class_name = (package[1]+'.' if package else '')+Path(source).stem
    found = {}
    for annotation in re.finditer(r'@(?:[\w.]+\.)?(Test|ParameterizedTest|RepeatedTest|TestFactory)\b', masked):
        match = re.search(r'\b[\w.<>,?\[\]]+\s+(\w+)\s*\(', masked[annotation.end():annotation.end()+1600])
        if match:
            name = match[1]
            found[name] = {'name': name, 'line': masked[:annotation.start()].count('\n')+1,
                           'framework': 'JUnit5' if 'jupiter' in text or annotation[1] != 'Test' else 'JUnit',
                           'style': 'code', 'runnerClass': class_name, 'parameterized': annotation[1] in ('ParameterizedTest','RepeatedTest','TestFactory')}
    for method in re.finditer(r'\bpublic\s+void\s+(test\w+)\s*\(', masked):
        found.setdefault(method[1], {'name': method[1], 'line': masked[:method.start()].count('\n')+1,
                                    'framework':'JUnit3/instrumentation','style':'code','runnerClass':class_name,'parameterized':False})
    return list(found.values())


def discover_file(path, source):
    text = path.read_text()
    if path.suffix == '.java': return java_definitions(text, source)
    if path.suffix == '.py':
        tree = ast.parse(text)
        tests = [{'name': n.name, 'line': n.lineno, 'framework':'Python unittest/script', 'style':'code',
                  'parameterized':False} for n in ast.walk(tree) if isinstance(n, (ast.FunctionDef, ast.AsyncFunctionDef)) and n.name.startswith('test_')]
        if not tests and (any(isinstance(n, ast.Assert) for n in ast.walk(tree)) or Path(source).name.startswith('verify-')):
            tests = [{'name':'script contract', 'line':1,'framework':'Python contract','style':'script','assertionCount':sum(isinstance(n,ast.Assert) for n in ast.walk(tree))}]
        return tests
    if path.suffix in ('.ts','.js','.mjs'):
        return [{'name':m[2], 'line':text[:m.start()].count('\n')+1,'framework':'Bun/JavaScript','style':'code'}
                for m in re.finditer(r'\b(?:test|it)(?:\.(?:skip|only))?\s*\(\s*([\x27"])(.*?)\1',text)]
    if path.suffix == '.sql':
        # Anonymous assertion blocks are the source test units; statements aren't invented cases.
        return [{'name':'SQL assertion block '+str(i+1), 'line':text[:m.start()].count('\n')+1,
                 'framework':'PostgreSQL','style':'SQL contract'} for i,m in enumerate(re.finditer(r'\bDO\s+\$[\w]*\$',text,re.I))]
    if path.suffix == '.sh': return [{'name':'script contract','line':1,'framework':'Shell contract','style':'script'}]
    return []


def source_files(root):
    paths = set()
    for module in root.iterdir():
        if not module.is_dir() or module.is_symlink() or not (module/'src').is_dir(): continue
        for tree in (module/'src').iterdir():
            if tree.is_dir() and 'test' in tree.name.lower():
                paths.update(tree.rglob('*.java')); paths.update(tree.rglob('*.feature'))
    for pattern in ('scripts/tests/*.py','scripts/tests/*.test.ts','scripts/tests/*.test.js',
                    'backend/flyway/tests/*.py','backend/flyway/tests/*.sql','scripts/verify-*.sh','scripts/verify-*.py'):
        paths.update(root.glob(pattern))
    return sorted(p for p in paths if p.is_file() and not p.is_symlink())


def build_inventory(root, catalog, index, manifest):
    if manifest.get('schemaVersion') != 1: raise ValueError('Unsupported inventory mapping version')
    features = {f['id']:f for f in manifest.get('features',[])}
    mappings = manifest.get('sources',{})
    for source, mapping in mappings.items():
        checked_path(root, source)
        for entry in [mapping]+list(mapping.get('tests',{}).values()):
            if entry.get('level', mapping.get('level','unclassified')) not in LEVELS: raise ValueError('Unknown test level')
            if set(entry.get('featureIds',[]))-features.keys(): raise ValueError('Unknown feature in '+source)
    cases = {c['caseId']:c for c in catalog['cases']}
    if len(cases) != len(catalog['cases']): raise ValueError('Duplicate catalog case identities')
    definitions = []; issues = []; discovered = set()
    changed = [source for source,mapping in mappings.items() if mapping.get('sourceSha256') and checked_path(root,source).is_file()
               and hashlib.sha256(checked_path(root,source).read_bytes()).hexdigest()!=mapping['sourceSha256']]

    def add(source, item, case=None):
        base = mappings.get(source,{})
        mapping = dict(base, **base.get('tests',{}).get(item['name'],{}))
        feature_ids = case.get('featureIds',[]) if case else mapping.get('featureIds',[])
        if set(feature_ids)-features.keys(): raise ValueError('Unknown catalog feature for '+item['name'])
        if (case.get('level','unclassified') if case else mapping.get('level','unclassified')) not in LEVELS:
            raise ValueError('Unknown catalog test level')
        definition = dict(item, id=case['caseId'] if case else source+'::'+item['name'], source=source,
                          level=case.get('level','unclassified') if case else mapping.get('level','unclassified'),
                          featureIds=feature_ids, criteria=case.get('criteria',[]) if case else mapping.get('criteria',[]),
                          mappingState='review-needed' if source in changed else 'mapped' if feature_ids else 'unmapped', mappingScope='case' if case else mapping.get('mappingScope','source'),
                          rationale=case.get('coverageScope','Reviewed BDD boundary') if case else mapping.get('rationale','Boundary not yet reviewed'),
                          limits=case.get('evidenceLimits','') if case else mapping.get('limits',''),
                          suites=case.get('relatedSuites',[]) if case else mapping.get('suites',[]),
                          enabled=mapping.get('enabled',True), execution=case.get('execution','default') if case else mapping.get('execution','normal runner'),
                          observations=[])
        definitions.append(definition)

    for path in source_files(root):
        source = path.relative_to(root).as_posix(); discovered.add(source)
        try:
            if path.suffix == '.feature':
                text=path.read_text(); tags=[]
                for number,line in enumerate(text.splitlines(),1):
                    stripped=line.strip()
                    if stripped.startswith('@'): tags += re.findall(r'@([\w.-]+)',stripped)
                    match=re.match(r'Scenario(?: Outline)?:\s*(.+)',stripped)
                    if match:
                        case=next((c for c in cases.values() if c['source']==source and c.get('scenario')==match[1]),None)
                        add(source,{'name':match[1], 'line':number,'framework':'Cucumber','style':'BDD',
                                    'parameterized':stripped.startswith('Scenario Outline')},case)
                        tags=[]
            else:
                found=discover_file(path,source)
                for item in found: add(source,item)
                if not found and (path.name.endswith(('Test.java','.test.ts','.test.js')) or path.name.startswith('test_') and path.suffix=='.py'):
                    issues.append({'source':source,'reason':'Test source discovered but no supported test definitions parsed'})
                    add(source,{'name':'Unparsed test source','line':1,'framework':'unparsed','style':'unknown'})
        except (SyntaxError,UnicodeError) as error:
            issues.append({'source':source,'reason':str(error)})
            add(source,{'name':'Unparsed test source','line':1,'framework':'unparsed','style':'unknown'})
    for source,mapping in mappings.items():
        if not checked_path(root,source).is_file(): continue
        for entry in mapping.get('contracts',[]):
            add(source,dict(entry,framework=entry.get('framework','Build/contract'),style='contract',line=entry.get('line',1)))
    if len({d['id'] for d in definitions}) != len(definitions): raise ValueError('Duplicate source test identities')
    by_id={d['id']:d for d in definitions}
    observations=[]; unmatched=[]
    for run in index['runs']:
        for case in run['cases']:
            definition=by_id.get(case.get('catalogCaseId') or case['caseId'])
            if not definition and '#' in case['caseId']:
                cls,name=case['caseId'].split('#',1); method=re.match(r'([\w]+)',name)
                matching=[d for d in definitions if d.get('runnerClass')==cls and method and d['name']==method[1]]
                if len(matching)==1: definition=matching[0]
            if not definition and case['caseId'].endswith('#stage'):
                definition=by_id.get(manifest.get('suiteBindings',{}).get(run['suite']))
            observation={'id':run['recordId']+'/'+case['caseId'],'caseId':case['caseId'],'name':case['name'],
                         'definitionId':definition['id'] if definition else None,'recordId':run['recordId'],
                         'level':definition['level'] if definition else 'unclassified',
                         'featureIds':definition['featureIds'] if definition else [],
                         'suite':run['suite'],'environment':run.get('environment','Unavailable'),
                         'startedAt':run['startedAt'],'sourceSha':run['source']['sha'],
                         'currentSource':run.get('currentSource',False),'status':case['status']}
            observations.append(observation)
            if definition: definition['observations'].append(observation)
            else: unmatched.append(observation)
    for definition in definitions:
        current=[o for o in definition['observations'] if o['currentSource']]
        latest={}
        for o in sorted(current,key=lambda x:(x['startedAt'],x['recordId'])):
            # Preserve parameterized invocation and build/environment variants.
            latest[(o['suite'],o['environment'],o['caseId'])]=o
        definition['currentVariants']=list(latest.values())
        statuses={o['status'] for o in latest.values()}
        if statuses:
            definition['result']=next((s for s in ('failed','error','blocked','cancelled','running','missing') if s in statuses),
                                      next(iter(statuses)) if len(statuses)==1 else 'mixed')
        else:
            indirect=[r for r in index['runs'] if r.get('currentSource') and r['suite'] in definition['suites']]
            definition['result']='suite-only' if indirect else 'stale' if definition['observations'] else 'not-run'
        definition['relatedEvidence']=[{'suite':r['suite'],'recordId':r['recordId'],'status':r['status']} for r in index['runs'] if r.get('currentSource') and r['suite'] in definition['suites']]
    stale=[s for s in mappings if not checked_path(root,s).is_file()]
    stale_tests=[s+'::'+name for s,m in mappings.items() for name in m.get('tests',{}) if s+'::'+name not in by_id]
    return {'schemaVersion':1,'levels':LEVELS,'features':list(features.values()),'definitions':definitions,
            'observations':observations,'unmatchedObservations':unmatched,'staleMappings':stale,
            'staleTestMappings':stale_tests,'changedMappings':changed,'discoveryIssues':issues,'discoveredSources':sorted(discovered),
            'stats':{'definitions':len(definitions),'observations':len(observations),'unmatchedObservations':len(unmatched),
                     'mappingGaps':sum(d['mappingState']!='mapped' for d in definitions),
                     'unclassified':sum(d['level']=='unclassified' for d in definitions)}}


def inventory_html(data, source_link):
    features={f['id']:f for f in data['features']}; levels=data['levels']
    def e(value): return escape(str(value),quote=True)
    rows=[]
    for d in data['definitions']:
        names=', '.join(features[f]['name'] for f in d['featureIds']) or 'Feature mapping missing'
        tasks=sorted({task for f in d['featureIds'] for task in features[f].get('tasks',[])} | {c['taskId'] for c in d['criteria']})
        variants=''.join('<li>'+e(o['suite'])+' / '+e(o['environment'])+': '+e(o['status'])+' · '+e(o['caseId'])+'</li>' for o in d['currentVariants'])
        attempts=''.join('<li><a href="runs/'+e(o['recordId'])+'/index.html">'+e(o['suite'])+' · '+e(o['status'])+'</a> · '+e(o['startedAt'])+' · '+('current' if o['currentSource'] else 'stale')+'</li>' for o in d['observations'][-5:])
        related='; '.join(e(r['suite'])+': '+e(r['status']) for r in d['relatedEvidence'])
        rows.append('<tr data-level="'+e(d['level'])+'" data-feature="'+e(' '.join(d['featureIds']))+'" data-map="'+e(d['mappingState'])+'" data-result="'+e(d['result'])+'"><td><strong>'+e(d['name'])+'</strong><small>'+e(d.get('runnerClass',d['id']))+'</small>'+source_link(d['source'])+'<small>line '+e(d['line'])+' · '+e(d['framework'])+' · '+e(d['style'])+(' · parameterized/factory definition' if d.get('parameterized') else '')+'</small></td><td><strong>'+e(d['level'])+'</strong>'+e(names)+'<small>'+e(', '.join(tasks))+' · '+e(d['mappingState'])+' · '+e(d['mappingScope'])+' link · '+e(d['execution'])+(' · inactive helper' if not d['enabled'] else '')+'</small><details><summary>Boundary and evidence scope</summary><p>'+e(d['rationale'])+'</p><p>'+e(d['limits'])+'</p></details></td><td><strong>'+e(d['result'])+'</strong><ul>'+variants+'</ul><small>'+e(len(d['observations']))+' retained invocation observations</small><details><summary>Retained evidence</summary><ul>'+attempts+'</ul><p>'+related+'</p><p>Suite-only evidence does not establish an individual test pass. All observations are retained in inventory.json.</p></details></td></tr>')
    matrix=[]
    for feature in features.values():
        cells=[]
        for level in levels:
            definitions=[d for d in data['definitions'] if feature['id'] in d['featureIds'] and d['level']==level and d['enabled'] and d['mappingState']=='mapped']
            count=Counter(d['result'] for d in definitions)
            cells.append('<td>'+('No mapped tests' if not definitions else '<strong>'+str(len(definitions))+' defined</strong>'+e(' · '.join(str(n)+' '+s for s,n in sorted(count.items()))))+'</td>')
        matrix.append('<tr><th>'+e(feature['name'])+'<small>'+e(', '.join(feature.get('tasks',[])))+'</small></th>'+''.join(cells)+'</tr>')
    stats=data['stats']
    gaps='<p>Mapping gaps: '+str(stats['mappingGaps'])+' definitions; '+str(stats['unclassified'])+' unclassified; '+str(len(data['unmatchedObservations']))+' unmatched executed observations. Stale source mappings: '+e(', '.join(data['staleMappings']) or 'none')+'. Stale method mappings: '+e(', '.join(data['staleTestMappings']) or 'none')+'.</p>'
    if data['discoveryIssues']: gaps+='<pre>'+e(json.dumps(data['discoveryIssues'],indent=2))+'</pre>'
    if data['changedMappings']: gaps+='<p>Changed sources needing mapping review: '+e(', '.join(data['changedMappings']))+'. Their historical associations remain visible but are excluded from the reviewed feature matrix.</p>'
    observations=''.join('<tr><td>'+e(o['caseId'])+'</td><td>'+e(o['suite'])+' / '+e(o['environment'])+'</td><td>'+e(o['status'])+' · '+('current' if o['currentSource'] else 'stale')+'</td></tr>' for o in data['unmatchedObservations'])
    return '''<style>
#inventory .definition-table{table-layout:fixed;min-width:700px}#inventory .definition-table td,#inventory .definition-table th{overflow-wrap:anywhere}#inventory .definition-table td:last-child{min-width:0}#inventory .definition-table th:first-child{width:38%}#inventory .definition-table th:nth-child(2),#inventory .definition-table th:nth-child(3){width:31%}#inventory .matrix-scroll{max-height:520px}#inventory .feature-matrix{min-width:1500px}#inventory .feature-matrix thead th{position:sticky;top:0;background:var(--panel);z-index:2}#inventory .feature-matrix th:first-child{position:sticky;left:0;min-width:220px;background:var(--panel);z-index:1}#inventory .feature-matrix thead th:first-child{z-index:3}#inventory summary h3{display:inline;margin:0;font-size:18px}#inventory button{padding:8px 12px;border:1px solid var(--line);border-radius:6px;background:var(--panel);color:var(--ink);font:inherit}#inventory button:disabled{opacity:.5}
</style><section id="inventory"><h2>All tests, levels and features</h2>
<p>Source definitions are separate from execution observations. BDD is a specification style, not an end-to-end level. Native/device, real SQL/API and static source/XML assertions retain distinct scopes.</p>
<p><strong>Source definitions: '''+str(stats['definitions'])+''' · Retained invocation observations: '''+str(stats['observations'])+'''</strong><a href="inventory.json">Full inventory JSON</a></p>'''+gaps+'''
<details><summary>Test level definitions</summary><dl>'''+''.join('<dt>'+e(k)+'</dt><dd>'+e(v)+'</dd>' for k,v in levels.items())+'''</dl></details>
<details><summary><h3>Feature × test level</h3></summary><p>Counts are reviewed source links, not proof of complete feature acceptance. Inactive helpers are excluded. Suite-only/stale/not-run are never counted as individual passes.</p><div class="scroll matrix-scroll"><table class="feature-matrix"><thead><tr><th>Feature</th>'''+''.join('<th>'+e(k)+'</th>' for k in levels)+'''</tr></thead><tbody>'''+''.join(matrix)+'''</tbody></table></div></details>
<div class="filters"><input id="inv-search" aria-label="Filter all tests" placeholder="Test, feature, source, task or boundary"><select id="inv-level" aria-label="Test level"><option value="">All levels</option>'''+''.join('<option>'+e(k)+'</option>' for k in levels)+'''</select><select id="inv-feature" aria-label="Linked feature"><option value="">All features</option>'''+''.join('<option value="'+e(f['id'])+'">'+e(f['name'])+'</option>' for f in features.values())+'''</select><select id="inv-map" aria-label="Feature mapping"><option value="">All mappings</option><option value="mapped">Mapped</option><option value="unmapped">Unmapped</option><option value="review-needed">Review needed</option></select><select id="inv-result" aria-label="Inventory result"><option value="">All results</option>'''+''.join('<option>'+s+'</option>' for s in ('passed','failed','error','skipped','mixed','not-run','stale','suite-only'))+'''</select></div>
<p id="inv-count" role="status"></p><button id="inv-prev" type="button">Previous tests</button> <button id="inv-next" type="button">Next tests</button>
<div class="scroll"><table class="definition-table"><thead><tr><th>Test definition and source</th><th>Test level and linked feature</th><th>Individual evidence / variants</th></tr></thead><tbody id="inv-rows">'''+''.join(rows)+'''</tbody></table></div>
<details><summary>Unmatched executed tests · '''+str(len(data['unmatchedObservations']))+''' observations</summary><p>These real results could not be joined to a current source definition. No feature or test level is guessed. Full attempt/source details are in inventory.json.</p><table><thead><tr><th>Case</th><th>Suite/environment</th><th>Outcome</th></tr></thead><tbody>'''+observations+'''</tbody></table></details></section>
<script>(()=>{const controls=['inv-search','inv-level','inv-feature','inv-map','inv-result'].map(id=>document.getElementById(id));const rows=[...document.querySelectorAll('#inv-rows>tr')];let page=0;const size=40;function update(){const[q,l,f,m,s]=controls.map(c=>c.value.toLowerCase());const matching=rows.filter(r=>r.textContent.toLowerCase().includes(q)&&(!l||r.dataset.level===l)&&(!f||r.dataset.feature.split(' ').includes(f))&&(!m||r.dataset.map===m)&&(!s||r.dataset.result===s));page=Math.max(0,Math.min(page,Math.ceil(matching.length/size)-1));rows.forEach(r=>r.hidden=true);matching.slice(page*size,(page+1)*size).forEach(r=>r.hidden=false);document.getElementById('inv-count').textContent=matching.length+' matching definitions · page '+(page+1)+' of '+Math.max(1,Math.ceil(matching.length/size));document.getElementById('inv-prev').disabled=page===0;document.getElementById('inv-next').disabled=(page+1)*size>=matching.length;}controls.forEach(c=>c.addEventListener('input',()=>{page=0;update();}));document.getElementById('inv-prev').addEventListener('click',()=>{page--;update();});document.getElementById('inv-next').addEventListener('click',()=>{page++;update();});update();})();</script>'''
