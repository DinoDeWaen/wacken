# Testing evidence and HTML dashboard

ADR0025 selects Allure Report3 and Backlog release documents. The evidence CLI
and HTML catalog/coverage entrypoint plus Allure execution/history views are
implemented. No public service
or production database is needed.

## Collect a fresh run

Use JDK21 (`JAVA_HOME` on PATH) and the existing local dependencies for each gate.
The collector executes its command, records source/dirty-content identity before
execution, rejects source changes during execution and requires fresh reports.
Use `--rerun-tasks` for Gradle tasks whose report files might otherwise be cached.

```sh
python3 scripts/testing.py run --suite domain --format junit --report 'domain/build/test-results/test/*.xml' -- ./gradlew :domain:test --rerun-tasks
python3 scripts/testing.py run --suite bdd --format cucumber --report application/build/reports/cucumber/cucumber.json -- ./gradlew :application:qaTest
python3 scripts/testing.py run --suite api-creation --format stage -- scripts/verify-festival-creation.sh
python3 scripts/testing.py run --suite api-rating --format stage -- bash scripts/verify-rating-state.sh
python3 scripts/testing.py run --suite native-api23 --environment 'Android API23 emulator' --format junit --report 'app/build/outputs/androidTest-results/connected/debug/*.xml' -- sh scripts/verify-android-smoke.sh emulator-5554 all
python3 scripts/testing.py run --suite upgrade --format stage -- sh scripts/verify-signed-upgrade.sh emulator-5554 /path/baseline.apk /path/candidate.apk /path/probe.apk /path/new-report-directory --current-baseline
```

Keep the existing isolated-emulator and disposable-database safeguards. Commands
inherit existing environment configuration; the collector stores no environment
dump or raw argument list. Command digests aid attribution, not reproducibility;
use these documented commands and source files to reproduce a gate.

Formats: `junit`, `cucumber`, `coverage` (JaCoCo XML), `lint` (Android lint XML),
`groma` (semantic JSON), `stage` (command exit code). Stage results explicitly
state that individual assertions are unavailable. Successful JUnit assertions
usually do not emit operands; values remain unavailable. Coverage keeps covered
and total counts with units, separately from acceptance coverage.

`testing/suites.json` defines the expected suite list. Every attempt gets a unique
record and redacted log. Required empty/missing/malformed/stale reports produce
an error record and nonzero CLI exit. Failed assertions cannot be hidden by a
successful command exit. Skips remain skipped; `--skip-policy 'reason'` permits
collection of already-approved environment-gated skips without relabelling them
as passes. The general JVM fixture cases must still execute in the real API gate.

## Retain and import

Generate and view the catalog/coverage page:

```sh
npm ci --prefix tools/testing --ignore-scripts
python3 scripts/testing.py dashboard --allure
python3 -m http.server 8765 --bind 127.0.0.1 --directory build/testing-dashboard
```

Open `http://127.0.0.1:8765`. Generation snapshots all tasks through Backlog CLI
reads; `--tasks build/testing-dashboard/tasks.json` reuses an explicitly older
snapshot for a quick refresh. Search and capability/case-state/automation filters
work locally. Expand acceptance coverage or the historical audit for detail.
Changed/missing literal criterion text invalidates its mapping. Source links open
safe text copies inside the generated bundle, not private repository files served
by a general-purpose web root. No candidate report is invented when none exists.

Local runs use ignored `.local/testing-evidence/`; GitHub Actions runs use
`build/testing-evidence/`. Override with `--archive` before the subcommand.
CI uploads per-job archives on success or failure. A job that never started or
never produced a report remains missing. There is no scheduled historical fetch.

```sh
python3 scripts/testing.py --archive /path/imported-evidence import /path/downloaded/record-uuid.json
python3 scripts/testing.py index --output build/testing-evidence-index.json
python3 scripts/tests/test_testing_evidence.py
```

Import the record alongside its same-directory log; repeated identical imports
are idempotent, while conflicting records/digests or unsafe log paths are rejected.
Keep generated indexes outside the archive. All runs retain their original source,
origin and attempts. A dirty local run cannot certify a clean candidate. Source
changes make older runs visibly stale; missing current evidence is not green.
The index always says it cannot establish owner acceptance on its own.

Logs are bounded and redact token/password/secret/API-key/JWT forms and local
home paths. Use disposable fixtures; do not deliberately emit personal/member
data or secrets in test names/messages. Raw database dumps and environment dumps
are not report artifacts. Artifact hashes preserve input identity; absent or
expired original files must not be represented as downloadable attachments.

The catalog records3 initial executable cases and16 historical partial/gap rows.
Their mapping is not comprehensive coverage of all current Backlog criteria.
TASK-262 must show unmapped criteria alongside these explicit mappings.

## Allure execution and history

Open Allure from Automation or an individual retained attempt. Run history
supports candidate/source/branch/suite/environment search, outcome and UTC date
filters. The current execution report selects the latest current-source attempt
per suite; earlier failures remain in history. Detailed run pages use a last30
generation window with per-suite/environment history. Regeneration rebuilds
available samples without duplicates; all retained attempts remain indexed.
Case durations are measured; Allure start timestamps are anchored to command
start because individual case start offsets are unavailable.

Download CI artifact `testing-dashboard`, unzip and serve it locally. To refresh
local evidence, download per-job `testing-evidence-*` artifacts and run
`python3 scripts/testing.py import-dir /path/downloaded-evidence`, then regenerate.
Absent/expired artifacts and manual acceptance are never inferred.

## Reporting dependency controls

Allure3.22.1 is locked under `tools/testing`; Node22 was verified. DOMPurify's
Node dependency is overridden to patched3.4.17; npm audit reports zero known
dependency advisories at validation time. The override does not rewrite Allure's
prebuilt browser assets, which embed3.4.16. Known
[template-mode](https://github.com/advisories/GHSA-cg2g-xh64-v4q7) and
[in-place-hook](https://github.com/advisories/GHSA-mrv2-3pqr-j5jr) advisory
conditions are not used by this integration. Raw HTML/DOM attachments, sanitizer
hooks or public hosting require reassessment and a verified upstream asset fix.

The adapter escapes report text and permits text/plain log attachments only.
Generated reports strip Allure's default remote analytics scripts and add a
local-only Content Security Policy. Audit is not evidence that bundled browser
code was upgraded; retain this limitation until upstream replaces those assets.

## Candidate test documents

Every explicitly designated candidate uses a unique ID and a verified signed APK.
Prepare the normal signing environment securely using the existing release guide;
build from a clean checkout. The collector must record the fresh APK digest:

```sh
python3 scripts/testing.py run --suite candidate-build --format stage --report app/build/outputs/apk/release/app-release.apk -- ./gradlew :app:clean :app:assembleRelease
python3 scripts/testing.py candidate --id OWNER_SELECTED_CANDIDATE --apk app/build/outputs/apk/release/app-release.apk --baseline /path/previous-signed.apk --build-record RECORDED_UUID --install-url http://127.0.0.1:8765/releases/OWNER_SELECTED_CANDIDATE.apk
python3 scripts/testing.py dashboard --allure
```

These are placeholders, not a designated release/version. `candidate` verifies
apksigner/aapt metadata, same package/signer, higher versionCode and API23 support.
It requires a passed clean-source build record with the exact APK digest. SDK
build-tools36.0.0 are discovered from existing configuration or `--sdk-tools`.
The catalog/suite definitions come from the recorded source revision.

The command creates a native Backlog document under `testing/releases` using CLI
operations, keeps an ignored local candidate registry/APK and links a read-only
document export plus APK from the HTML dashboard. A rebuild/fix needs a new ID.
Repeating an unchanged candidate refreshes only its generated automation section;
human sections remain intact. Edits detected during regeneration cause a refusal.
Do not edit a document concurrently with regeneration: the document CLI has no
atomic compare-and-swap for independent browser edits. Local tool mutations are
serialized with a process-held POSIX lock and interrupted initialization is retained.

Reports contain exact source/APK/signer/baseline, missing/skipped evidence and a
safe manual checklist for catalog features plus startup/offline/upgrade. Human
rows begin Not run, and owner acceptance begins Not accepted. No unsigned APK,
dirty-source run or source-mismatched result certifies a candidate. The
Backlog document `doc-1` is a format template only, not a real release report.

## Human outcomes, defects and retests

Record an actual test against its candidate report with an explicit CLI action:

```sh
python3 scripts/testing.py manual --candidate CANDIDATE_ID --case manual-startup --result fail --tester 'Tester name' --date '2026-10-28T12:30:00Z' --environment 'API23 device, dark appearance' --actual 'Observed failure' --evidence 'Local screenshot or evidence reference'
python3 scripts/testing.py defect --candidate CANDIDATE_ID --case manual-startup --severity high --blocking --dry-run
python3 scripts/testing.py defect --candidate CANDIDATE_ID --case manual-startup --severity high --blocking
```

These examples are placeholders. Results can be pending, pass, fail or blocked.
The command records tester, UTC date, environment, actual outcome and optional
evidence in the human table and appends outcome history. Automated evidence is
unchanged. `--expected-hash` can reject an action based on a stale document body.
Do not edit the report concurrently with CLI actions.

Dry run previews a defect without creating a task or changing the report.
Explicit creation uses Backlog task operations, includes reproduction/expected
and actual behavior, source/APK/report links and severity/blocking disposition,
and reuses the same finding on retry. No external messages or browser write API
are involved. Use `--non-blocking` for an explicitly nonblocking finding.

A fix requires a fresh candidate ID and changed APK. Run the impacted tests on
that artifact, then record the human retest on its report:

```sh
python3 scripts/testing.py manual --candidate FRESH_CANDIDATE_ID --case manual-startup --result pass --tester 'Tester name' --date '2026-10-28T13:30:00Z' --environment 'API23 device, dark appearance' --actual 'Observed expected launch' --retest-of CANDIDATE_ID/manual-startup
```

The original failure stays visible, the new outcome links its original defect,
and the defect receives retest evidence. Neither a retest command nor green CI
automatically closes a defect or records owner acceptance. Review the evidence
and update the task explicitly through Backlog. Refresh the dashboard afterward.
