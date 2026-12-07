"""HTML dashboard behavior through its command interface."""
import json
import base64
import re
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
CLI = ROOT / 'scripts/testing.py'


class DashboardTest(unittest.TestCase):
    def test_allure_report_is_generated_from_real_command_evidence(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            tasks = root / 'tasks.json'
            tasks.write_text('[]')
            archive = root / 'evidence'
            run = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'run',
                                  '--suite', 'api-rating', '--format', 'stage', '--', sys.executable, '-c', 'pass'],
                                 cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, run.returncode, run.stderr)
            result = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'dashboard',
                                     '--tasks', str(tasks), '--backlog-root', str(root), '--allure', '--output', str(root / 'html')],
                                    cwd=ROOT, capture_output=True, text=True, timeout=120)
            self.assertEqual(0, result.returncode, result.stdout + result.stderr)
            self.assertTrue((root / 'html/execution/index.html').exists())
            html = (root / 'html/index.html').read_text()
            self.assertIn('Run history', html)
            self.assertIn('api-rating', html)
            self.assertIn('Current source', html)
            self.assertIn('Open Allure execution report', html)
            report_html = (root / 'html/execution/index.html').read_text()
            self.assertNotIn('src="https://www.googletagmanager.com', report_html)
            self.assertIn('Content-Security-Policy', report_html)

    def test_every_case_gets_a_working_plain_text_log(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            report = root / 'cases.xml'
            archive = root / 'evidence'
            xml = '<testsuite><testcase name="one"/><testcase name="two"/></testsuite>'
            run = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'run', '--suite', 'application',
                                  '--format', 'junit', '--report', str(report), '--', sys.executable, '-c',
                                  'from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(xml)+'); print("fixture log")'],
                                 cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, run.returncode, run.stderr)
            tasks = root / 'tasks.json'; tasks.write_text('[]')
            result = subprocess.run([sys.executable, str(CLI), '--archive', str(archive), 'dashboard', '--tasks', str(tasks), '--backlog-root', str(root),
                                     '--allure', '--output', str(root / 'html')], cwd=ROOT, capture_output=True, text=True, timeout=120)
            self.assertEqual(0, result.returncode, result.stderr)
            html = (root / 'html/execution/index.html').read_text()
            data = [json.loads(base64.b64decode(body)) for name, body in re.findall(r'd\("([^\"]+)","([^\"]+)"\)', html)
                    if name.startswith('data/test-results/')]
            self.assertEqual(2, len(data))
            for case in data:
                self.assertFalse(case['attachments'][0]['link']['missed'])
                self.assertEqual('text/plain', case['attachments'][0]['link']['contentType'])
                self.assertIn({'name':'testLevel','value':'unclassified'},case['labels'],
                              'Unknown fixture cases must not inherit a guessed test level')

    def test_outline_failure_remains_visible_under_its_catalog_case(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);archive=root/'evidence';report=root/'outline.json';tasks=root/'tasks.json';tasks.write_text('[]')
            data=[{'elements':[{'id':'ratings;save;;'+str(i),'keyword':'Scenario Outline','name':'Fixture outline',
                'tags':[{'name':'@case-list-rate'}],'steps':[{'name':'fixture '+str(i),'result':{'status':status}}]}
                for i,status in [(2,'failed'),(3,'passed')]]}]
            result=subprocess.run([sys.executable,str(CLI),'--archive',str(archive),'run','--suite','bdd','--format','cucumber',
                '--report',str(report),'--',sys.executable,'-c','from pathlib import Path; Path('+repr(str(report))+').write_text('+repr(json.dumps(data))+')'],cwd=ROOT,capture_output=True,text=True)
            self.assertNotEqual(0,result.returncode)
            result=subprocess.run([sys.executable,str(CLI),'--archive',str(archive),'dashboard','--tasks',str(tasks),
                '--backlog-root',str(root),'--output',str(root/'html')],cwd=ROOT,capture_output=True,text=True)
            self.assertEqual(0,result.returncode,result.stderr)
            rows=re.findall(r'<tr data-context=.*?</tr>',(root/'html/index.html').read_text(),re.S)
            row=next(row for row in rows if 'case-list-rate ·' in row)
            self.assertIn('<strong>failed</strong>',row)

    def test_catalog_and_unmapped_criteria_remain_visible_without_runs(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            tasks = root / 'tasks.json'
            tasks.write_text(json.dumps([{'id': 'TASK-9', 'title': '<script>alert(1)</script>',
                'status': 'Done', 'acceptanceCriteria': [{'index': 1, 'text': 'Unmapped changed criterion'}]}]))
            output = root / 'html'
            run = subprocess.run([sys.executable, str(CLI), '--archive', str(root / 'evidence'),
                                  'dashboard', '--tasks', str(tasks), '--backlog-root', str(root), '--output', str(output)],
                                 cwd=ROOT, text=True, capture_output=True)
            self.assertEqual(0, run.returncode, run.stderr)
            html = (output / 'index.html').read_text()
            self.assertIn('case-list-rate', html)
            self.assertIn('Mapped, not run', html)
            self.assertIn('Unmapped acceptance gap', html)
            self.assertIn('Mapping changed', html)
            self.assertNotIn('<script>alert(1)</script>', html)
            self.assertIn('&lt;script&gt;', html)
            self.assertIn('No release candidate report', html)
            self.assertTrue('Given a delivered festival fixture with an active and an archived festival' in html,
                            'Background preconditions must remain visible with scenario reproduction steps')
            ids = re.findall(r'\bid="([^"]+)"', html)
            self.assertEqual(len(ids), len(set(ids)), 'Navigation targets and filters must have distinct IDs')
            for fragment in re.findall(r'href="#([^"]+)"', html):
                self.assertEqual(1, ids.count(fragment), 'Each navigation fragment needs one target')
                self.assertRegex(html, r'<(?:section|details) id="'+re.escape(fragment)+'"',
                                 'Navigation must land on a content section, not a filter')


if __name__ == '__main__':
    unittest.main()
