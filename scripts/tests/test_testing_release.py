"""Release report CLI with real isolated Backlog docs and fake SDK boundaries."""
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
import uuid

ROOT = Path(__file__).resolve().parents[2]
CLI = ROOT / 'scripts/testing.py'


class ReleaseReportTest(unittest.TestCase):
    def test_large_backlog_document_reads_retain_the_complete_tail(self):
        sys.path.insert(0,str(ROOT/'scripts'))
        from testing_release import backlog, document_body
        with tempfile.TemporaryDirectory() as tmp:
            project=Path(tmp)
            subprocess.run(['backlog','init','Large report fixture','--defaults','--no-git','--integration-mode','none'],cwd=project,capture_output=True,check=True)
            backlog(project,'doc','create','Large report','--plain')
            content=('Real CLI transport fixture row.\n'*3200)+'FINAL_REPORT_SENTINEL\n'
            backlog(project,'doc','update','doc-1','--content',content)
            for _ in range(8):
                self.assertEqual(content.rstrip('\n'),document_body(project,'doc-1').rstrip('\n'))

    def test_candidate_document_preserves_manual_notes_and_rejects_changed_apk(self):
        with tempfile.TemporaryDirectory() as tmp:
            project = Path(tmp)
            init = subprocess.run(['backlog', 'init', 'Report fixture', '--defaults', '--no-git',
                                   '--integration-mode', 'none'],
                                  cwd=project, capture_output=True, text=True)
            self.assertEqual(0, init.returncode, init.stderr)
            archive = project / 'evidence'; archive.mkdir()
            sdk = project / 'sdk'; sdk.mkdir()
            for name, content in {
                'apksigner': '#!/bin/sh\necho "Signer #1 certificate SHA-256 digest: '+('a'*64)+'"\n',
                'aapt': '#!/bin/sh\ncase "$3" in *baseline*) code=1;; *) code=2;; esac\necho "package: name=\'be.wacken.planner\' versionCode=\'$code\' versionName=\'fixture\'"\necho "sdkVersion:\'23\'"\n'
            }.items():
                path = sdk / name; path.write_text(content); path.chmod(0o755)
            apk = project / 'candidate.apk'; apk.write_bytes(b'explicit test fixture, not an APK')
            baseline = project / 'baseline.apk'; baseline.write_bytes(b'baseline fixture')
            record_id = str(uuid.uuid4())
            sha = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
            record = {'schemaVersion': 1, 'recordId': record_id, 'suite': 'candidate-build',
                      'startedAt': '2026-10-28T12:00:00+00:00', 'endedAt': '2026-10-28T12:00:01+00:00',
                      'origin': 'local', 'environment': 'Explicit SDK test double', 'runId': 'fixture', 'attempt': '1', 'durationMs': 1000,
                      'source': {'sha': sha, 'branch': 'fixture', 'dirty': False, 'dirtyDigest': None},
                      'status': 'passed', 'cases': [{'caseId': 'build', 'status': 'passed'}],
                      'reports': [{'name': apk.name, 'sha256': hashlib.sha256(apk.read_bytes()).hexdigest()}]}
            (archive / (record_id + '.json')).write_text(json.dumps(record))
            command = [sys.executable, str(CLI), '--archive', str(archive), 'candidate', '--id', 'fixture-rc',
                       '--apk', str(apk), '--baseline', str(baseline), '--build-record', record_id,
                       '--install-url', 'http://127.0.0.1:8765/releases/fixture-rc.apk',
                       '--backlog-root', str(project), '--sdk-tools', str(sdk)]
            result = subprocess.run(command, cwd=ROOT, text=True, capture_output=True, timeout=90)
            self.assertEqual(0, result.returncode, result.stdout + result.stderr)
            doc = next((project / 'backlog/docs/testing/releases').glob('*.md'))
            body = subprocess.check_output(['backlog', 'doc', 'view', 'doc-1', '--plain'], cwd=project, text=True)
            self.assertIn('Not run', body)
            self.assertIn('Missing', body)
            updated = body.split('\n---\n', 1)[1].lstrip('\n') + '\nOwner note: preserve this exactly.\n'
            subprocess.run(['backlog', 'doc', 'update', 'doc-1', '--content', updated], cwd=project, check=True, capture_output=True)
            rerun = subprocess.run(command, cwd=ROOT, text=True, capture_output=True, timeout=90)
            self.assertEqual(0, rerun.returncode, rerun.stdout + rerun.stderr)
            self.assertIn('Owner note: preserve this exactly.', doc.read_text())
            self.assertEqual(1, len(list(doc.parent.glob('*.md'))))
            manual = [sys.executable, str(CLI), '--archive', str(archive), 'manual', '--candidate', 'fixture-rc',
                      '--case', 'manual-startup', '--result', 'fail', '--tester', 'Fixture tester',
                      '--date', '2026-10-28T12:30:00+00:00', '--environment', 'Fixture API23 dark',
                      '--actual', 'Fixture launch failed', '--backlog-root', str(project)]
            recorded = subprocess.run(manual, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, recorded.returncode, recorded.stdout + recorded.stderr)
            self.assertIn('Fixture launch failed', doc.read_text())
            defect = [sys.executable, str(CLI), 'defect', '--candidate', 'fixture-rc', '--case', 'manual-startup',
                      '--severity', 'high', '--blocking', '--backlog-root', str(project)]
            dry = subprocess.run(defect+['--dry-run'], cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, dry.returncode, dry.stderr)
            self.assertEqual(0, len(list((project / 'backlog/tasks').glob('*.md'))))
            stale = subprocess.run(defect+['--expected-hash', '0'*64], cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, stale.returncode)
            self.assertEqual(0, len(list((project / 'backlog/tasks').glob('*.md'))))
            created = subprocess.run(defect, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, created.returncode, created.stdout + created.stderr)
            repeated = subprocess.run(defect, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, repeated.returncode, repeated.stderr)
            self.assertEqual(1, len(list((project / 'backlog/tasks').glob('*.md'))))
            self.assertIn('TASK-1', doc.read_text())
            refreshed = subprocess.run(command, cwd=ROOT, capture_output=True, text=True, timeout=90)
            self.assertEqual(0, refreshed.returncode, refreshed.stderr)
            registry = json.loads((project / '.local/testing-releases/fixture-rc.json').read_text())
            self.assertEqual(1, len(registry['defects']))
            self.assertEqual(1, len(registry['manualHistory']))
            passed = subprocess.run([('pass' if x == 'fail' else x) for x in manual], cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, passed.returncode, 'A failed candidate cannot be marked retested in-place')
            fixed_apk = project / 'fixed.apk'; fixed_apk.write_bytes(b'explicit fresh fixture artifact')
            fixed_id = str(uuid.uuid4())
            fixed_record = dict(record, recordId=fixed_id, reports=[{'name': fixed_apk.name,
                                'sha256': hashlib.sha256(fixed_apk.read_bytes()).hexdigest()}])
            (archive / (fixed_id+'.json')).write_text(json.dumps(fixed_record))
            fixed_command = [('fixture-rc-fixed' if x == 'fixture-rc' else str(fixed_apk) if x == str(apk)
                              else fixed_id if x == record_id else x) for x in command]
            fixed = subprocess.run(fixed_command, cwd=ROOT, capture_output=True, text=True, timeout=90)
            self.assertEqual(0, fixed.returncode, fixed.stdout + fixed.stderr)
            retest = [('fixture-rc-fixed' if x == 'fixture-rc' else 'pass' if x == 'fail'
                       else 'Fixture launch succeeded' if x == 'Fixture launch failed' else x) for x in manual]
            retested = subprocess.run(retest+['--retest-of', 'fixture-rc/manual-startup'],
                                     cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, retested.returncode, retested.stdout + retested.stderr)
            self.assertIn('| manual-startup | fail |', doc.read_text())
            fixed_body = subprocess.check_output(['backlog', 'doc', 'view', 'doc-2', '--plain'], cwd=project, text=True)
            self.assertIn('| manual-startup | pass |', fixed_body)
            self.assertIn('fixture-rc/manual-startup', fixed_body)
            task = subprocess.check_output(['backlog', 'task', '1', '--json'], cwd=project, text=True)
            self.assertEqual('To Do', json.loads(task)['task']['status'])
            self.assertIn('Human retest on fixture-rc-fixed', task)
            gate = [sys.executable, str(CLI), '--archive', str(archive), 'readiness', '--candidate',
                    'fixture-rc-fixed', '--gate-task', '1', '--backlog-root', str(project)]
            incomplete = subprocess.run(gate, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(1, incomplete.returncode, incomplete.stderr)
            self.assertFalse(json.loads(incomplete.stdout)['ready'])
            # All remaining inputs below are explicit synthetic fixture executions/decisions.
            fixed_state = json.loads((project / '.local/testing-releases/fixture-rc-fixed.json').read_text())
            for case in fixed_state['cases']:
                if case['id'] == 'manual-startup': continue
                one = list(retest); one[one.index('manual-startup')] = case['id']
                result = subprocess.run(one, cwd=ROOT, capture_output=True, text=True)
                self.assertEqual(0, result.returncode, result.stderr)
            subprocess.run(['backlog', 'task', 'edit', '1', '-s', 'Done'], cwd=project, capture_output=True, check=True)
            for suite in json.loads((ROOT / 'testing/suites.json').read_text())['suites']:
                entry = dict(fixed_record, recordId=str(uuid.uuid4()), suite=suite['id'],
                             candidateApkSha256=hashlib.sha256(fixed_apk.read_bytes()).hexdigest())
                (archive / (entry['recordId']+'.json')).write_text(json.dumps(entry))
            pending_owner = subprocess.run(gate, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(['owner-acceptance'], [p['key'] for p in json.loads(pending_owner.stdout)['blocking']])
            decision = {'owner': 'Explicit fixture owner', 'date': '2026-10-28T14:00:00Z', 'accepted': True,
                        'sourceSha': sha, 'apkSha256': hashlib.sha256(fixed_apk.read_bytes()).hexdigest(),
                        'reportDigest': json.loads(pending_owner.stdout)['reportDigest'], 'deferrals': []}
            decision_file = project / 'fixture-decision.json'; decision_file.write_text(json.dumps(decision))
            review = list(gate); review[review.index('readiness')] = 'review'
            reviewed = subprocess.run(review+['--decision', str(decision_file)], cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, reviewed.returncode, reviewed.stderr)
            ready = subprocess.run(gate, cwd=ROOT, capture_output=True, text=True)
            self.assertEqual(0, ready.returncode, ready.stderr)
            self.assertTrue(json.loads(ready.stdout)['ready'])
            edited = subprocess.check_output(['backlog', 'doc', 'view', 'doc-2', '--plain'], cwd=project, text=True).split('\n---\n', 1)[1].lstrip('\n')
            subprocess.run(['backlog', 'doc', 'update', 'doc-2', '--content', edited+'\nChanged fixture outcome.\n'], cwd=project, check=True, capture_output=True)
            self.assertEqual(1, subprocess.run(gate, cwd=ROOT, capture_output=True).returncode)
            (sdk / 'apksigner').write_text('#!/bin/sh\nexit 1\n')
            failed_signer = subprocess.run(command, cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, failed_signer.returncode)
            self.assertIn('signing verification failed', failed_signer.stderr)
            (sdk / 'apksigner').write_text('#!/bin/sh\necho "Signer #1 certificate SHA-256 digest: '+('a'*64)+'"\n')
            record['source']['dirty'] = True; record['source']['dirtyDigest'] = 'fixture'
            (archive / (record_id + '.json')).write_text(json.dumps(record))
            dirty = subprocess.run(command, cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, dirty.returncode)
            self.assertIn('clean-source', dirty.stderr)
            record['source']['dirty'] = False; record['source']['dirtyDigest'] = None
            (archive / (record_id + '.json')).write_text(json.dumps(record))
            apk.write_bytes(b'changed fixture')
            self.assertNotEqual(0, subprocess.run(command, cwd=ROOT, capture_output=True).returncode)
            record['reports'][0]['sha256'] = hashlib.sha256(apk.read_bytes()).hexdigest()
            (archive / (record_id + '.json')).write_text(json.dumps(record))
            changed = subprocess.run(command, cwd=ROOT, capture_output=True, text=True)
            self.assertNotEqual(0, changed.returncode)
            self.assertIn('immutable', changed.stderr)


if __name__ == '__main__':
    unittest.main()
