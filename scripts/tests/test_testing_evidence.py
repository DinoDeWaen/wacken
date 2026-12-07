"""Behavior checks at the evidence command/bundle boundary."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
CLI = ROOT / 'scripts/testing.py'


class EvidenceTest(unittest.TestCase):
    def test_candidate_artifact_binding_rejects_artifact_changed_during_test(self):
        with tempfile.TemporaryDirectory() as tmp:
            apk = Path(tmp) / 'fixture.apk'; apk.write_bytes(b'explicit fixture')
            archive = Path(tmp) / 'evidence'
            base = [sys.executable, str(CLI), '--archive', str(archive), 'run', '--suite', 'upgrade',
                    '--format', 'stage', '--candidate-apk', str(apk), '--', sys.executable, '-c']
            passed = subprocess.run(base+['pass'], cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, passed.returncode, passed.stderr)
            self.assertEqual(64, len(json.loads(next(archive.glob('*.json')).read_text())['candidateApkSha256']))
            failed = subprocess.run(base+['from pathlib import Path; Path('+repr(str(apk))+').write_bytes(b"changed")'],
                                    cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, failed.returncode)
            self.assertIn('error', [json.loads(p.read_text())['status'] for p in archive.glob('*.json')])

    def test_index_exposes_missing_suites_and_retries(self):
        with tempfile.TemporaryDirectory() as tmp:
            archive = Path(tmp) / 'evidence'
            self.collect(tmp, '<testsuite><testcase name="ok"/></testsuite>')
            self.collect(tmp, '<testsuite><testcase name="ok"/></testsuite>')
            output = Path(tmp) / 'index.json'
            r = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'index', '--output', str(output)],
                               cwd=ROOT, text=True, capture_output=True)
            self.assertEqual(0, r.returncode, r.stderr)
            data = json.loads(output.read_text())
            self.assertEqual(2, len(data['runs']))
            self.assertEqual('missing', next(s for s in data['suites'] if s['id'] == 'native-api23')['status'])
            self.assertFalse(data['ready'])

    def test_missing_stale_and_duplicate_inputs_cannot_pass(self):
        for xml in ['<testsuite><testcase name="same"/><testcase name="same"/></testsuite>']:
            with tempfile.TemporaryDirectory() as tmp:
                result, record = self.collect(tmp, xml)
                self.assertNotEqual(0, result.returncode)
                self.assertEqual('error', record['status'])
        with tempfile.TemporaryDirectory() as tmp:
            archive = Path(tmp) / 'evidence'
            stale = Path(tmp) / 'stale.xml'
            stale.write_text('<testsuite><testcase name="ok"/></testsuite>')
            import os
            os.utime(stale, (1, 1))
            for file in [stale, Path(tmp) / 'missing.xml']:
                r = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'run', '--suite', 'application',
                                    '--format', 'junit', '--report', str(file), '--', sys.executable, '-c', 'pass'],
                                   cwd=ROOT, capture_output=True)
                self.assertNotEqual(0, r.returncode)
            self.assertTrue(all(json.loads(p.read_text())['status'] == 'error' for p in archive.glob('*.json')))

    def test_cucumber_retains_stable_ids_and_stage_results_are_explicit(self):
        with tempfile.TemporaryDirectory() as tmp:
            archive = Path(tmp) / 'evidence'
            report = Path(tmp) / 'cucumber.json'
            data = [{'name': 'Ratings', 'elements': [{'name': 'Saved', 'tags': [{'name': '@case-list-rate'}],
                    'steps': [{'name': 'save rating', 'result': {'status': 'passed', 'duration': 1000000}}]}]}]
            command = [sys.executable, str(CLI), '--archive', str(archive), 'run', '--suite', 'bdd',
                       '--format', 'cucumber', '--report', str(report), '--', sys.executable, '-c',
                       'from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(json.dumps(data))+')']
            result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True)
            self.assertEqual(0, result.returncode, result.stderr)
            record = json.loads(next(archive.glob('*.json')).read_text())
            self.assertEqual('case-list-rate', record['cases'][0]['caseId'])
            result = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'run',
                                     '--suite', 'api-rating', '--format', 'stage', '--',
                                     sys.executable, '-c', 'pass'], cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, result.returncode, result.stderr)
            records = [json.loads(p.read_text()) for p in archive.glob('*.json')]
            stage = next(r for r in records if r['suite'] == 'api-rating')['cases'][0]
            self.assertEqual('stage', stage['automation'])
            self.assertEqual(0, stage['actual'])

    def test_cucumber_outline_examples_have_distinct_invocations_and_one_catalog_identity(self):
        sys.path.insert(0,str(ROOT/'scripts'))
        from testing import cucumber_cases
        with tempfile.TemporaryDirectory() as tmp:
            path=Path(tmp)/'outline.json'
            path.write_text(json.dumps([{'elements':[
                {'id':'ratings;independent;;2','name':'Independent values','tags':[{'name':'@case-opinion-matrix'}],
                 'steps':[{'name':'overall 3','result':{'status':'passed'}}]},
                {'id':'ratings;independent;;3','name':'Independent values','tags':[{'name':'@case-opinion-matrix'}],
                 'steps':[{'name':'overall 4','result':{'status':'passed'}}]}]}]))
            cases=cucumber_cases([path])
            self.assertEqual(2,len({c['caseId'] for c in cases}))
            self.assertEqual({'case-opinion-matrix'},{c['catalogCaseId'] for c in cases})
            self.assertNotEqual(cases[0]['steps'],cases[1]['steps'])
            self.assertEqual(cases,cucumber_cases([path]))

    def test_duplicate_report_error_remains_indexable_with_unvalidated_inputs_retained(self):
        with tempfile.TemporaryDirectory() as tmp:
            archive=Path(tmp)/'evidence';report=Path(tmp)/'duplicate.json'
            scenario={'id':'same-scenario','name':'Same','tags':[{'name':'@case-same'}],
                      'steps':[{'name':'same','result':{'status':'passed'}}]}
            data=[{'elements':[scenario,scenario]}]
            command=[sys.executable,str(CLI),'--archive',str(archive),'run','--suite','bdd','--format','cucumber',
                     '--report',str(report),'--',sys.executable,'-c','from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(json.dumps(data))+')']
            self.assertNotEqual(0,subprocess.run(command,cwd=ROOT,capture_output=True).returncode)
            result=subprocess.run([sys.executable,str(CLI),'--archive',str(archive),'index','--output',str(Path(tmp)/'index.json')],cwd=ROOT,capture_output=True,text=True)
            self.assertEqual(0,result.returncode,result.stderr)
            record=json.loads(next(archive.glob('*.json')).read_text())
            self.assertEqual('error',record['status']);self.assertEqual(2,len(record['unvalidatedCases']))

    def test_import_is_idempotent_and_conflicting_duplicate_is_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            result, record = self.collect(tmp, '<testsuite><testcase name="ok"/></testsuite>')
            source = next((Path(tmp) / 'evidence').glob('*.json'))
            target = Path(tmp) / 'imported'
            command = [sys.executable, str(CLI), '--archive', str(target), 'import', str(source)]
            for _ in range(2):
                r = subprocess.run(command, cwd=ROOT, capture_output=True, text=True)
                self.assertEqual(0, r.returncode, r.stderr)
            self.assertEqual(1, len(list(target.glob('*.json'))))
            record['status'] = 'skipped'
            source.write_text(json.dumps(record))
            self.assertNotEqual(0, subprocess.run(command, cwd=ROOT, capture_output=True).returncode)

    def collect(self, tmp, xml, code=0):
        report = Path(tmp) / 'report.xml'
        command = [sys.executable, str(CLI), '--archive', str(Path(tmp) / 'evidence'), 'run',
                   '--suite', 'application', '--format', 'junit', '--report', str(report),
                   '--', sys.executable, '-c', 'from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(xml)+'); raise SystemExit('+str(code)+')']
        result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True)
        record = json.loads(next((Path(tmp) / 'evidence').glob('*.json')).read_text())
        return result, record

    def test_empty_and_malformed_reports_are_errors(self):
        for xml in ['<testsuite tests="0"/>', '<broken']:
            with tempfile.TemporaryDirectory() as tmp:
                result, record = self.collect(tmp, xml)
                self.assertNotEqual(0, result.returncode)
                self.assertEqual('error', record['status'])

    def test_report_failure_cannot_be_green_when_command_exits_zero(self):
        with tempfile.TemporaryDirectory() as tmp:
            result, record = self.collect(tmp, '<testsuite><testcase name="bad"><failure message="expected4 actual5"/></testcase></testsuite>')
            self.assertNotEqual(0, result.returncode)
            self.assertEqual('failed', record['status'])

    def test_skipped_required_suite_stays_skipped(self):
        with tempfile.TemporaryDirectory() as tmp:
            result, record = self.collect(tmp, '<testsuite><testcase name="notRun"><skipped/></testcase></testsuite>')
            self.assertNotEqual(0, result.returncode)
            self.assertEqual('skipped', record['status'])

    def test_nonzero_exit_and_log_secrets_are_preserved_safely(self):
        with tempfile.TemporaryDirectory() as tmp:
            result, record = self.collect(tmp, '<testsuite><testcase name="bad"><failure message="token=private-value"/></testcase></testsuite>', 1)
            self.assertNotEqual(0, result.returncode)
            self.assertEqual('failed', record['status'])
            self.assertNotIn('private-value', json.dumps(record))

    def test_run_collects_attributable_junit_cases(self):
        with tempfile.TemporaryDirectory() as tmp:
            report = Path(tmp) / 'report.xml'
            archive = Path(tmp) / 'evidence'
            xml = '<testsuite tests="1"><testcase classname="Example" name="rating" time="0.125"/></testsuite>'
            command = [sys.executable, str(CLI), '--archive', str(archive), 'run',
                       '--suite', 'application', '--format', 'junit', '--report', str(report),
                       '--', sys.executable, '-c', 'from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(xml)+')']
            result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True)
            self.assertEqual(0, result.returncode, result.stdout + result.stderr)
            record = json.loads(next(archive.glob('*.json')).read_text())
            self.assertEqual('passed', record['status'])
            self.assertEqual('passed', record['cases'][0]['status'])
            self.assertEqual(125, record['cases'][0]['durationMs'])
            self.assertEqual(40, len(record['source']['sha']))
            self.assertIn('dirtyDigest', record['source'])


if __name__ == '__main__':
    unittest.main()
