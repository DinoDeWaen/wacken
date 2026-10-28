"""HTML dashboard behavior through its command interface."""
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]
CLI = ROOT / 'scripts/testing.py'


class DashboardTest(unittest.TestCase):
    def test_catalog_and_unmapped_criteria_remain_visible_without_runs(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            tasks = root / 'tasks.json'
            tasks.write_text(json.dumps([{'id': 'TASK-9', 'title': '<script>alert(1)</script>',
                'status': 'Done', 'acceptanceCriteria': [{'index': 1, 'text': 'Unmapped changed criterion'}]}]))
            output = root / 'html'
            run = subprocess.run([sys.executable, str(CLI), '--archive', str(root / 'evidence'),
                                  'dashboard', '--tasks', str(tasks), '--output', str(output)],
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


if __name__ == '__main__':
    unittest.main()
