"""Given candidate evidence, publication needs explicit, exact-report approval."""
import copy
import hashlib
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from testing_gate import assess, review_digest, decision_from_body, decision_block


class GateTest(unittest.TestCase):
    def setUp(self):
        self.candidate = {'id': 'fixture', 'sourceSha': 'a'*40, 'apk': {'sha256': 'b'*64}}
        self.cases = [{'id': 'manual-startup'}]
        self.rows = [{'case': 'manual-startup', 'result': 'pass', 'tester': 'Fixture tester',
                      'date': '2026-10-28T12:00:00Z', 'environment': 'Fixture device', 'actual': 'Expected launch'}]
        self.records = [{'recordId': 'fixture', 'suite': 'native-api23', 'startedAt': '2026-10-28',
                         'source': {'sha': 'a'*40, 'dirty': False}, 'status': 'passed', 'candidateApkSha256': 'b'*64}]
        self.suites = [{'id': 'native-api23'}]
        self.body = 'Fixture report.\n'
        self.decision = {'owner': 'Fixture owner', 'date': '2026-10-28T13:00:00Z', 'accepted': True,
                         'sourceSha': 'a'*40, 'apkSha256': 'b'*64, 'reportDigest': review_digest(self.body), 'deferrals': []}

    def assess(self, decision=None, defects=None):
        return assess(self.candidate, self.cases, self.rows, self.records, self.suites,
                      defects or {}, decision, review_digest(self.body), {})

    def test_green_automation_and_manual_results_never_infer_owner_acceptance(self):
        self.assertFalse(self.assess()['ready'])
        self.assertTrue(self.assess(self.decision)['ready'])

    def test_missing_failed_skipped_wrong_source_artifact_and_unrun_human_block(self):
        for mutation in ('missing', 'failed', 'skipped', 'source', 'artifact', 'manual', 'dirty'):
            with self.subTest(mutation=mutation):
                self.setUp()
                if mutation == 'missing': self.records = []
                elif mutation in ('failed', 'skipped'): self.records[0]['status'] = mutation
                elif mutation == 'source': self.records[0]['source']['sha'] = 'c'*40
                elif mutation == 'artifact': self.records[0].pop('candidateApkSha256')
                elif mutation == 'dirty': self.records[0]['source']['dirty'] = True
                else: self.rows[0]['result'] = 'Not run'
                self.assertFalse(self.assess(self.decision)['ready'])

    def test_closed_defect_still_needs_fresh_retest_and_explicit_risk_deferral(self):
        defects = {'TASK-1': {'blocking': True, 'status': 'Done', 'retested': False}}
        self.assertFalse(self.assess(self.decision, defects)['ready'])
        decision = copy.deepcopy(self.decision)
        decision['deferrals'] = [{'key': 'defect:TASK-1', 'owner': 'Fixture owner',
                                  'date': decision['date'], 'rationale': 'Fixture exception', 'risk': 'Fixture risk'}]
        result = self.assess(decision, defects)
        self.assertTrue(result['ready'])
        self.assertEqual('defect:TASK-1', result['deferred'][0]['key'])
        decision['deferrals'][0]['risk'] = ''
        self.assertFalse(self.assess(decision, defects)['ready'])

    def test_report_changes_invalidate_approval_and_decision_is_round_trippable(self):
        body = self.body + decision_block(self.decision)
        self.assertEqual(self.decision, decision_from_body(body))
        self.assertEqual(review_digest(self.body), review_digest(body))
        self.body += 'Changed human outcome.\n'
        self.assertFalse(self.assess(self.decision)['ready'])

    def test_unfinished_delivery_prerequisites_cannot_be_deferred(self):
        decision = copy.deepcopy(self.decision)
        decision['deferrals'] = [{'key': 'prerequisite:TASK-258', 'owner': 'Fixture owner',
                                  'date': decision['date'], 'rationale': 'Fixture', 'risk': 'Fixture'}]
        result = assess(self.candidate, self.cases, self.rows, self.records, self.suites,
                        {}, decision, review_digest(self.body), {'TASK-258': 'To Do'})
        self.assertFalse(result['ready'])


if __name__ == '__main__': unittest.main()
