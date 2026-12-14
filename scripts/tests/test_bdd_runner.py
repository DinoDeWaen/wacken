"""Exercise the actual QA command, including deliberate build failures."""
import json
from collections import Counter
import os
from pathlib import Path
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[2]


class BddRunnerTest(unittest.TestCase):
    def test_controls_fail_and_normal_selection_executes_the_catalog(self):
        log_dir = ROOT / 'build' / 'bdd-controls'
        log_dir.mkdir(parents=True, exist_ok=True)
        for tag, marker in [('@undefined', 'UndefinedStepException'),
                            ('@pending', 'PendingException'),
                            ('@failure', 'AssertionFailedError'),
                            ('@does-not-exist', 'No Cucumber scenarios selected')]:
            with self.subTest(tag=tag):
                run = subprocess.run(['./gradlew', ':application:qaTest', '-PqaTags=' + tag],
                                     cwd=ROOT, text=True, capture_output=True, timeout=180)
                output = run.stdout + run.stderr
                (log_dir / (tag[1:] + '.txt')).write_text(output)
                self.assertNotEqual(0, run.returncode, output)
                # A compiler/setup failure is not evidence that the intended control worked.
                self.assertIn(marker, output, output)
        run = subprocess.run(['./gradlew', ':application:qaTest'], cwd=ROOT,
                             text=True, capture_output=True, timeout=180)
        self.assertEqual(0, run.returncode, run.stdout + run.stderr)
        report = json.loads((ROOT / 'application/build/reports/cucumber/cucumber.json').read_text())
        cases = [s for feature in report for s in feature['elements']]
        catalog_cases = json.loads((ROOT / 'testing/catalog.json').read_text())['cases']
        expected = {c['caseId'] for c in catalog_cases if c['automation'] == 'cucumber' and c['status'] == 'active' and c.get('execution') != 'opt-in'}
        observed = [tag['name'][1:] for case in cases for tag in case.get('tags', []) if tag['name'].startswith('@case-')]
        self.assertEqual(expected, set(observed))
        expected_counts = {c['caseId']: c.get('expectedExecutions', 1) for c in catalog_cases
                           if c['caseId'] in expected}
        self.assertEqual(expected_counts, dict(Counter(observed)),
                         'Each catalog scenario or Examples row must execute exactly as declared')
        self.assertTrue(all(step['result']['status'] == 'passed' for s in cases for step in s['steps']))


if __name__ == '__main__':
    unittest.main()
