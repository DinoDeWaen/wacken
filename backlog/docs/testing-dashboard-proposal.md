# Testing dashboard and release reports proposal

Status: standard option approved by the owner on 2026-10-28; see ADR0025.
TASK-249; milestone m-6. This is the accepted implementation contract; delivery
status is recorded per task and must not be inferred from this document.

## Recommended delivery

Use Allure Report 3 for HTML execution reports, with a small generated HTML
entry page for Backlog acceptance coverage, missing evidence and candidate links.
Generate each release-candidate test report as a Backlog.md document using the
document CLI. Both views derive automated summaries from one evidence bundle.
Keep manual results and owner acceptance separate from automated evidence.

Start locally with downloadable CI artifacts. No paid account, application menu,
public website, database or continuously running write service is needed.
Use existing Gradle/JUnit, Android, Python and GitHub Actions tools. Add Cucumber
only to test code and Allure only to developer/report-generation tooling.

## Existing evidence inventory

These claims come from repository source inspection, not a new test run.
Existing build outputs have no fresh manifest tying them to the current working
tree and must be labelled historical/unattributed until verified.

| Source | Current output / behavior | Collection work required |
| --- | --- | --- |
| domain/application/infrastructure JVM tests | Gradle JUnit XML under each module's `build/test-results/test/`, HTML under `build/reports/tests/test/` | Capture per invocation, with revision, environment and command exit status. |
| Android JVM tests | `app/build/test-results/testDebugUnitTest/` and `testReleaseUnitTest/` | Preserve variant and environment; distinguish ordinary skipped API fixtures from dedicated real API execution. |
| QA suite | `application/src/qaTest/java/`, Gradle `qaTest` XML/HTML | Three JUnit scenarios: listing/rating, invalid rating and archive start state. These are not executable Cucumber features or comprehensive BDD coverage. |
| Native Android | `scripts/verify-android-smoke.sh` runs Gradle connected tests; XML in `app/build/outputs/androidTest-results/connected/debug/` | Record API23/API36, device, appearance and APK identity; currently CI retains diagnostics only on failure. Retain successful results too. |
| Festival creation API/SQL | `scripts/verify-festival-creation.sh`, SQL console output and real API JVM XML | Keep SQL and JVM stages separate; add structured stage results. The runner already rejects missing/skipped integration cases. |
| Rating/archive/correction API/SQL | `scripts/verify-rating-state.sh`, SQL console output and Python assertions | Add stage-level machine-readable outcomes and sanitized logs; do not invent individual SQL case results from a successful shell exit. |
| ArchUnit | Infrastructure JUnit tests | Import as architecture cases; avoid counting them twice as a separate suite execution. |
| Groma semantic validation | `build/groma-validation.json`, CI artifact `groma-validation` | Import diagnostics as architecture evidence, preserving scan limitations and failure status. |
| JaCoCo | domain/application configure XML and HTML `jacocoTestReport` | CI runs verification but does not explicitly invoke report generation. Generate XML deliberately; distinguish instruction coverage from business-acceptance coverage. |
| Android lint | `app/build/reports/lint-results-debug.xml` and HTML | Record findings and task exit status; lint findings are not business test cases. |
| Runner safety tests | Python unittest suites under `scripts/tests/` | Capture suite result and available case details without assuming pytest/JUnit output exists. |
| Signed upgrade | `scripts/verify-signed-upgrade.sh`: signature/metadata/digest files, instrumentation transcripts and `result.txt` | Preserve baseline/candidate/probe hashes, command outcomes and stage evidence. Current general CI has no signed-upgrade job; absent upgrade evidence remains missing for candidates that require it. |

Inspection references: `.github/workflows/ci.yml`, module `build.gradle` files,
the scripts above and `backlog/docs/release-process.md`. Retaining logs alone is
insufficient for stable case identity and acceptance coverage.

## Tool choices

| Option | Benefits | Gaps / cost | Decision |
| --- | --- | --- | --- |
| Minimal: existing Gradle/Cucumber HTML plus generated index | Few dependencies; already familiar formats | Cross-suite filtering, retries and historical trends need custom implementation | Fallback if Allure compatibility cannot be demonstrated. |
| Standard: Allure Report 3 plus small coverage index and document generator | Reuses HTML test detail, filtering, attachments and history features | Still needs Backlog mappings, missing-suite policy and nonstandard runner adapters | Recommended. |
| Maximum: hosted test management or custom web service/database | Shared editing and central history | Deployment, access controls, credentials and operational maintenance | Unnecessary for the current owner workflow. |

Allure Report generates interactive HTML from framework results; its history
configuration supports a local JSONL history file. Installation is available
through npm. See [overview](https://allurereport.org/docs/),
[installation](https://allurereport.org/docs/v3/install/) and
[history configuration](https://allurereport.org/docs/v3/configure/).
The npm registry reports `allure` 3.22.1 on the inspection date; propose that exact
version with a lockfile, not a floating global installation. Verify its runtime
requirements and real JUnit XML import in a disposable compatibility check after
approval. Keep Allure Report distinct from the separately offered TestOps product.

Cucumber-JVM supports JUnit Platform and local HTML, JSON, message and JUnit
formatters. Reuse the application QA source set and existing JUnit assertions;
keep steps around public application behavior. See
[Java integration](https://cucumber.io/docs/installation/java/) and
[reporting](https://cucumber.io/docs/cucumber/reporting/).
Select and pin compatible Cucumber artifacts against the repository's JUnit
5.11.4 during TASK-257. No Android runtime dependency is proposed.

Do not instrument every existing test with Allure annotations. Try import of
standard results first. Use the supported Allure result format for cases whose
source cannot be imported. Add an adapter only where step detail requires it.
Compatibility failure requires an explicit proposal revision before selecting a
different framework; it must not silently expand the custom dashboard.

## Evidence contract, version 1

Separate catalog definitions from execution evidence. Store portable JSON with
schema version and validate it before rendering either output.

| Record | Required meaning |
| --- | --- |
| Case | Stable owned `caseId`, capability/context, purpose, steps or Gherkin, expected outcome, automation level, source location, active/superseded/manual state. Renames preserve identity through explicit mapping. |
| Acceptance mapping | Task ID, criterion number, criterion text digest and task revision. If criteria change or reorder, flag the mapping for review rather than silently attaching results to a different criterion. Historical/superseded criteria remain distinguishable. |
| Run | Repository, full source SHA, clean/dirty state and patch digest for local work, origin, workflow run ID, command, UTC start/end, environment/tool versions and expected suite manifest. A local dirty run cannot certify a clean release SHA. |
| Attempt | Run ID plus CI attempt/job/matrix identity, suite/case ID and unique invocation. Preserve every retry; use environment-aware history identities so API23 is not mistaken for an API36 retry. |
| Outcome | Passed, failed assertion, error, skipped, blocked, cancelled, running, missing or not-applicable. Keep this richer status in the evidence/index even if the HTML engine uses fewer categories. |
| Assertion/measurement | Available expected/actual values, parameter names, units, denominator, source and redaction/unavailable reason. Successful JUnit tests do not generally expose all assertion operands. |
| Artifact | Safe relative path or trusted CI URL, media type, digest, source run and availability. Expired artifacts remain visible as unavailable, not successful evidence. |
| Candidate | Explicit unique candidate ID/version, source SHA, APK digest and install link, package/versionCode, signer digest, baseline and upgrade requirement, applicable suite manifest and report document ID/path. |
| Manual outcome | Candidate/case, tester, UTC date, device/API/appearance, actual outcome, pass/fail/blocked/pending, optional evidence and linked defects. Default is Not run. |
| Acceptance | Explicit owner, candidate/source/APK identity, decision, time and any named deferrals with rationale. It is never derived from CI success or inactivity. |

Import is idempotent by source/run/attempt/suite identity. A conflicting duplicate
is an error. Empty/malformed reports, absent expected suites and collector failures
fail closed. Failed stages retain available evidence even if later stages never
ran. Not-applicable requires an explicit candidate requirement rule and reason.
Allure counts alone never determine release readiness.

## Browser and storage workflow

1. Runners write fresh per-invocation outputs and a source/environment manifest.
2. Collectors normalize outputs into one versioned bundle and safe attachments.
3. A renderer produces an HTML entry page and Allure execution report from that
   bundle. The entry page includes catalog search, acceptance gaps, unrun/manual
   cases, absent suites and links to source, run details and candidate documents.
4. Use local static serving bound to `127.0.0.1` if the selected Allure output
   needs HTTP. Document the exact command after compatibility validation. CI
   retains a downloadable bundle containing HTML, evidence and safe attachments.
5. Retain available runs in an owner-local archive. Regeneration imports selected
   CI bundles explicitly and recomputes the index/history. It does not claim
   continuous synchronization or access to expired CI artifacts.

Proposed generated layout: `build/testing-dashboard/` with `index.html`,
`execution/`, `evidence/` and `attachments/`. A separate ignored
`.local/testing-evidence/` archive retains runs across clean builds. Keep candidate
identity and summary documents in Git; do not commit bulky generated run data.
These paths and commands are proposed and do not exist as supported entrypoints yet.

Do not add a client application framework to render a small index unless the
compatibility check demonstrates a concrete need. Allure owns detailed execution
views; the custom portion owns only Backlog-specific coverage and readiness.

## Release report and manual review

Designate a candidate explicitly after building its APK. Generate a report through
`backlog doc create` / `backlog doc update`, under docs-relative `testing/releases`.
Never create a real release report from fabricated tests or a placeholder APK.

The report includes candidate identity, install/upgrade instructions, automated
summary with gaps, logs/dashboard links, changed-feature and regression manual
checklists, known risks, linked defects, retests and final owner acceptance.
Automated summary regeneration is restricted to a delimited generated section.
Before updating, preserve all manual sections and reject unexpected edits or
candidate mismatch. One candidate never overwrites another candidate's report.

For the initial simple approach, the owner records manual outcomes in the report
through Backlog documents. A local CLI imports a structured manual table using a
read-before-write content digest, validates it and refreshes the dashboard. Invalid
or conflicting rows remain unresolved; no HTML edit or browser-local state alone
counts as a saved result. An explicit local command creates/reuses a defect with
the Backlog task CLI and writes the returned ID back to the report. The read-only
HTML can show a copyable command; no persistent web API is required.

Defect deduplication uses candidate/case/finding identity and an explicit reference
record, checked against the current Backlog task. Preserve expected/actual values,
steps, environment, evidence and fix/retest links. Cancellation creates no task.
A fix creates a fresh candidate and fresh impacted automation/manual retests;
unaffected evidence requires an explicit justification. Owner acceptance is tied
to the final source and APK digest. Failed/missing automation, required human
cases still untested and unresolved blocking defects prevent readiness.

## Access, retention and safety

Local-only first; GitHub access continues to govern CI artifacts. No public Pages
deployment, paid service or new credential flow is included. Publish only
allowlisted metadata and sanitized fixture evidence. Exclude tokens, credentials,
member data, private filesystem paths and raw environment dumps. Escape all HTML;
reject unsafe URLs, scripts, path traversal and attachments outside the bundle.
Invoke CLIs with argument arrays, never interpolated shell commands from reports.

Start with a bounded last-30-run local history plus pinned candidate evidence;
show the retained date range and any missing/expired links. Never prune a pinned
candidate silently. Configure CI retention explicitly within repository limits;
candidate export must copy required artifacts before they expire. Restored history
is evidence for its original source, not for the current checkout.

## Implementation order and external dependencies

- TASK-249: review this proposal, approve the concrete boundary/tooling choices,
  then record an accepted ADR and align README/testing/release documentation.
- TASK-257: add actual Cucumber execution and catalog mappings, replacing the
  three QA examples only after equivalent coverage is demonstrated. Fail on
  undefined/pending steps, zero selection and assertion failures. The referenced
  audit of 16 historical tasks is not present in the inspected docs; reconstruct
  and record that list explicitly rather than claiming reconciliation.
- TASK-261, TASK-262, TASK-263: collect all current suites, build the coverage entry page,
  reuse Allure for execution detail and add retained history. These can establish
  useful visibility while other milestones are unfinished.
- TASK-258 depends on rating review TASK-255; TASK-259 depends on planning
  TASK-252; TASK-260 depends on band identity TASK-251. Their future behavior must
  remain pending/blocked until those product tasks exist.
- TASK-264 implements reusable candidate report tooling after TASK-263. Product
  prerequisites TASK-256/258/259/260 were moved directly to TASK-266 so the same
  final release checks remain mandatory without blocking generic report tools.
  TASK-265 adds manual result/defect/retest handling. TASK-266 also depends on TASK-250 and an
  actual candidate rehearsal plus explicit human acceptance.

The extraction into m-6 did not remove these dependencies. Do not implement
unrelated rating/domain changes or mark the full milestone Done merely to make
the dashboard green. Candidate generation and owner acceptance remain explicit.

## Validation before implementation tasks can be completed

Use BDD examples and TDD for collector, mapping, report-preservation and readiness
logic. Required negative controls: failed/undefined/zero Cucumber cases; missing,
empty or malformed reports; duplicate/conflicting import; source/APK mismatch;
skipped required suites; unavailable expected/actual values; unsafe attachments;
retries preserving prior failures; edited/reordered acceptance criteria; expired
artifacts; manual-section conflicts; duplicate defects; and missing owner approval.

After approval, first verify Allure generation with representative real JUnit,
native, Cucumber and structured-stage results. Check that normalization preserves
counts/statuses and that reports have no accidental duplicate cases. Open the
HTML in a browser, verify search/source links and candidate navigation, and check
that unavailable data is visibly labelled. Report generation must leave Android
application behavior unchanged. Existing JVM/native/API/architecture/upgrade
gates remain required where relevant; collected evidence cannot substitute for
executing them.

## Architecture approval request

Task: TASK-249 — Choose test evidence, dashboard and release review contracts.

Proposed change: developer-only Allure Report 3, test-only Cucumber/JUnit Platform,
versioned file-based evidence, a small generated HTML coverage index and supported
Backlog document/task CLI integration. Why: meet the owner-selected HTML/dashboard
and release-document approach while reusing existing test tools.

Alternatives: minimal existing reports with a custom index; recommended standard
Allure reuse with small integration glue; maximum hosted service/database.

Impact: no Android business-model or runtime changes; application test source set
gains Cucumber; reporting adapters and local/CI artifact collection are added;
README, testing strategy, release process and a new ADR document the approved
workflow. The proposed evidence flow above is a workflow specification, not a
claim that the current Groma runtime map has these elements.

Approval received: the owner accepted the cases/tests and explicitly selected
Allure and the standard proposal on 2026-10-28. ADR0025 records the decision.
Future changes beyond this approved boundary still require assessment.

## Compatibility evidence, TASK-249

Installed Allure 3.22.1 in a disposable directory with Node22.20.0. It generated
a single-file Awesome HTML report from two real historical Gradle JUnit reports
(11 cases). These inputs establish format compatibility only, not current app
validation. A sampled native report had zero cases and was not counted: future
collectors must reject empty required suites independently of Allure rendering.
An intentional JUnit failure made `quality-gate --max-failures 0` exit1; an absent
results path with `--min-tests-count 1` also exited1. No test instrumentation or
production dependency was installed. Cucumber/native/structured-stage integration
validation belongs to TASK-257/261, not this design task.
