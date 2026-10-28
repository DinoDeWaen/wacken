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
