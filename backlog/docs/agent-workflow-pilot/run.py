#!/usr/bin/env python3
"""Fixed TASK-272 experiment. No arbitrary packet inputs, writes or new gate."""
import copy
import hashlib
import json
from pathlib import Path
import re
import subprocess
import tempfile
from datetime import datetime, timezone

ROOT = Path(__file__).resolve().parents[3]
FIXTURE = Path(__file__).with_name('fixtures.json')
BUSINESS = 'backlog/docs/business-requirements.md'
ADR = 'backlog/decisions/0016-band-catalog-and-archive-promoted-personal-ratings.md'
REQUIRED = {
    'AGENTS.md', 'README.md', BUSINESS, ADR,
    *('backlog/docs/' + name + '.md' for name in (
        'development-ways-of-working', 'agent-execution-guardrails',
        'testing-strategy', 'technical-quality-guidelines',
        'engineering-skill-compatibility', 'architecture-guidelines',
        'architecture-decision-rules', 'delivery-governance',
        'code-review-checklist')),
}


def digest(data):
    return hashlib.sha256(data).hexdigest()


def stats(text):
    return {'characters': len(text), 'utf8_bytes': len(text.encode('utf-8')),
            'characters_divided_by_4_proxy': len(text) / 4}


def selected_text(entry, data):
    """Union exact Markdown sections and exact named business table rows."""
    lines = data.decode('utf-8').splitlines(keepends=True)
    selected = set()
    for heading in entry['headings']:
        starts = [i for i, line in enumerate(lines) if line.rstrip('\r\n') == heading]
        if len(starts) != 1:
            raise ValueError(f'{entry["path"]}: heading missing/ambiguous: {heading}')
        start = starts[0]
        level = len(heading) - len(heading.lstrip('#'))
        end = len(lines)
        for i in (() if level == 1 else range(start + 1, len(lines))):
            match = re.match(r'^(#{1,6}) ', lines[i])
            if match and len(match[1]) <= level:
                end = i
                break
        selected.update(range(start, end))
    if entry.get('rows') and entry.get('row_heading') not in [line.rstrip('\r\n') for line in lines]:
        raise ValueError('Missing exact business table heading')
    for row in entry.get('rows', []):
        matches = [i for i, line in enumerate(lines) if line.startswith('| ' + row + ' |')]
        if len(matches) != 1:
            raise ValueError(f'{entry["path"]}: row missing/ambiguous: {row}')
        selected.update(matches)
    return ''.join(lines[i] for i in sorted(selected))


def integrity(manifest, directory):
    paths = [entry['path'] for entry in manifest]
    if len(set(paths)) != len(paths) or set(paths) != REQUIRED:
        return 'INCOMPLETE'
    for entry in manifest:
        if not {'path', 'headings', 'rows', 'sha256'} <= entry.keys():
            return 'INVALID_FIELDS'
        if not entry['headings'] or not re.fullmatch('[a-f0-9]{64}', entry['sha256']):
            return 'INVALID_FIELDS'
        path = directory / entry['path']
        if not path.is_file():
            return 'MISSING_SOURCE'
        data = path.read_bytes()
        if digest(data) != entry['sha256']:
            return 'STALE'
        try:
            selected_text(entry, data)
        except ValueError:
            return 'MISSING_HEADING_OR_ROW'
    return 'FRESH'


def main():
    fixture = json.loads(FIXTURE.read_text())
    assert fixture['schema'] == 1 and len(fixture['cases']) == 5
    assert fixture['packet']['test'].endswith('givenAnotherFestivalAndMemberWhenAfterRatingChangesThenOnlyTheSelectedKeyChanges')
    current = integrity(fixture['manifest'], ROOT)
    rows = []
    with tempfile.TemporaryDirectory(prefix='wacken-task272-') as name:
        temp = Path(name)
        for entry in fixture['manifest']:
            path = temp / entry['path']
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes((ROOT / entry['path']).read_bytes())
        # Fresh fixtures use current bytes. The frozen manifest's drift is reported separately.
        baseline = copy.deepcopy(fixture['manifest'])
        for entry in baseline:
            entry['sha256'] = digest((temp / entry['path']).read_bytes())
        for case in fixture['cases']:
            manifest = copy.deepcopy(baseline)
            packet = copy.deepcopy(fixture['packet'])
            if case['name'] == 'semantic_conflict':
                packet['outcome'] = 'Changing me/new also overwrites friend/new and me/old after-ratings.'
            if case['name'] == 'stale':
                path = temp / BUSINESS
                original = path.read_bytes()
                path.write_bytes(original + b'\n')
            elif case['name'] == 'missing':
                manifest = [entry for entry in manifest if entry['path'] != ADR]
            technical = integrity(manifest, temp)
            if case['name'] == 'stale':
                path.write_bytes(original)
            actual = technical
            if case['name'] == 'historical' and technical == 'FRESH':
                actual = 'HISTORICAL_NOT_CURRENT_AUTHORIZATION'
            elif case['name'] == 'semantic_conflict' and technical == 'FRESH':
                # Preserve a human verdict; do not infer consent/semantics from strings.
                actual = 'MANUAL_REJECT'
            row = {**case, 'input_outcome': packet['outcome'], 'technical_result': technical, 'actual': actual,
                   'expected_matches_actual': actual == case['expected']}
            rows.append(row)
    bad_field = copy.deepcopy(fixture['manifest'])
    del bad_field[0]['sha256']
    bad_heading = copy.deepcopy(fixture['manifest'])
    bad_heading[0]['headings'] = ['## Pilot deliberately absent heading']
    probes = {'invalid_field': integrity(bad_field, ROOT),
              'missing_heading': integrity(bad_heading, ROOT),
              'required_manifest_deletion': next(row['technical_result'] for row in rows if row['name'] == 'missing')}
    # Schema rejection is independent of historical source drift; heading probe requires fresh sources.
    assert probes['invalid_field'] == 'INVALID_FIELDS'
    assert probes['required_manifest_deletion'] == 'INCOMPLETE'
    if current == 'FRESH':
        assert probes['missing_heading'] == 'MISSING_HEADING_OR_ROW'
    readset = []
    texts = []
    for entry in fixture['manifest']:
        text = selected_text(entry, (ROOT / entry['path']).read_bytes())
        texts.append(text)
        readset.append({**entry, 'current_sha256': digest((ROOT / entry['path']).read_bytes()), **stats(text)})
    mandatory = ''.join(texts)
    packet = json.dumps({key: fixture[key] for key in (
        'label', 'observed_local_date', 'timezone', 'git_baseline', 'working_tree',
        'packet', 'manifest', 'selected_skills')}, ensure_ascii=False, indent=2) + '\n'
    template = (ROOT / fixture['template_path']).read_text()
    skill_rows = []
    skill_text = ''
    for skill in fixture['selected_skills']:
        path = Path(skill['path'])
        if path.is_file():
            data = path.read_bytes()
            text = data.decode('utf-8')
            skill_text += text
            skill_rows.append({**skill, 'available': True, 'current_sha256': digest(data), **stats(text)})
        else:
            skill_rows.append({**skill, 'available': False})
    # Deliberately minimal ordinary discovery: no invented rereads or full business file.
    result = {
        'observed_at_utc': datetime.now(timezone.utc).isoformat(),
        'git_baseline': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
        'historical_manifest_status': current,
        'template_fresh': digest((ROOT / fixture['template_path']).read_bytes()) == fixture['template_sha256'],
        'cases': rows, 'fixed_validation_probes': probes, 'readset': readset, 'routes': fixture['routes'],
        'measurement_kind': 'Declared text-load proxy; not actual agent consumption or tokenizer tokens',
        'mandatory_same_for_both': stats(mandatory),
        'packet_canonical_projection_excludes_task_output_and_harness': stats(packet),
        'template': stats(template), 'selected_skills': skill_rows,
        'selected_skill_load_same_for_both': stats(skill_text),
        'ordinary_total_with_skills': stats(mandatory + skill_text),
        'prepared_fresh_total_with_skills': stats(mandatory + skill_text + packet + template),
        'prepared_extra_over_ordinary': stats(packet + template),
        'repair_example_additional_business_source_reread': stats(texts[[e['path'] for e in fixture['manifest']].index(BUSINESS)]),
        'repair_limit': 'Only a declared one-source reread proxy; CLI repair effort, hashes and discovery are not agent-token measurements.',
        'code_entrypoints': [{**entry, 'current_sha256': digest((ROOT / entry['path']).read_bytes())} for entry in fixture['code_entrypoints']],
        'semantic_limit': 'Technical result FRESH and retained MANUAL_REJECT are separate. Rerun does not perform new human review.',
    }
    assert all(row['expected_matches_actual'] for row in rows)
    print(json.dumps(result, ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
