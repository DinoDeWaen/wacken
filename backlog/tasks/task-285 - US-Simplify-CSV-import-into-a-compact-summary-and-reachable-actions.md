---
id: TASK-285
title: 'US: Simplify CSV import into a compact summary and reachable actions'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-14 11:57'
updated_date: '2026-12-14 13:12'
labels:
  - android
  - csv
  - ux
dependencies: []
references:
  - localcsvimportreviewdialog
  - importcsvactivity
  - reviewfestivalcsvusecase
  - reviewfestivalbandsusecase
modified_files:
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java
  - app/src/main/java/be/wacken/planner/ImportCsvActivity.java
  - README.md
  - backlog/docs/business-requirements.md
  - testing/test-map.json
  - scripts/tests/test_backlog_harness.py
  - scripts/backlog_harness.py
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
  - AGENTS.md
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - backlog/docs/festival-data-csv-schemas.md
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - backlog/docs/backlog-harness.md
  - backlog/decisions/0028-backlog-agent-lifecycle-harness.md
  - testing/catalog.json
  - backlog/docs/groma-csv-review-2026-12-14.md
  - tools/groma/architecture-baseline.json
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a festival planner I want CSV upload to show added, removed and needs-linking counts with detail buttons, so I can resolve issues and import without nested scrollbars or hidden confirmation buttons. Requested actions: Import all, Import confirmed additions and deletions, Cancel. Keep canonical identity rules, ratings, rollback and local/shared boundaries intact. Linking extension must respect TASK-282 approval gate.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given selected CSV files, the review shows compact count buttons that open details and support explicit review choices.
- [x] #2 Given a small screen or long CSV, import and cancel actions remain reachable and detail lists use a single vertical scroll region.
- [x] #3 Import all and confirmed-only actions preserve validation and never silently resolve ambiguous band identities; cancel saves nothing.
- [x] #4 Automated regression and native validation cover summary, details, retained choices and action reachability.
- [x] #5 README and business requirements describe the revised review flow and architecture impact is recorded.
- [x] #6 The harness supports an audited, narrowly scoped recovery for approved CLI updates missed by client hooks, preserves pending source edits, and provides deterministic CLI checkpoints without claiming hook activation.
- [x] #7 Local CSV identity resolution requires explicit match-or-separate choices, preserves canonical data, and is documented in an ADR under the approved scope.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reproduced the missing-hook deadlock and added failing public CLI regressions. Implemented exact active-task fingerprint reconciliation and deterministic Backlog CLI checkpoints, preserving pending source edits and observed-event honesty.
2. Added native regressions before UI changes and replaced nested scrolling with count buttons, filtered detail list and owned fixed actions. Verified 360x540dp bounds in both appearances.
3. Reused application-owned suggestions and published catalog snapshots before final local diff. Required explicit match-or-separate, retained original CSV/choices, resolved companion IDs, revalidated catalog/alias freshness and preserved existing rollback/opinion rules.
4. Added match/separate BDD examples and regressions for canonical metadata, uploaded labels, duplicate selected spellings, invalid/stale input and no-op completion. Kept existing characterization tests.
5. Updated AGENTS.md, README, BR-034, CSV schema, workflow diagram, ADR0019/0028 and reviewed test mappings. Inspected exact scanner differences and recorded scoped evidence before baseline acceptance.
6. Passed full isolated JVM/BDD/lint/debug/release build gates, 10 API36 native tests, 37 harness tests, 31 reporting/inventory tests, 8 final inventory tests and 27 Groma gate fixtures plus the pinned semantic scan. Existing opt-in skips and environment limits are documented.
7. Committed task-owned work separately from unrelated existing changes; no merge or publication.
Architecture approval: owner explicitly approved the focused workflow and harness repair on 2026-12-14. Standard treatment; no new dependencies, backend/schema or rating policies.
Deviations: isolated checkout required because an unrelated unfinished untracked test blocks original-checkout compilation. Native panel clipping required an owned footer. Full verification found an unauthorized legacy catalog dependency, corrected to the published API, and a scanner inference limitation, simplified to a typed loop. Exact scoped scanner evidence was reviewed; compiler warning limits were preserved.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

CSV upload now opens a compact added/removed/to-link summary. Count buttons open one filtered detail list, while upload/review actions remain fixed. Import all, Import confirmed and Cancel are explicit. Matching reuses existing application suggestions and cached aliases through the published BandCatalog.Snapshots API. Every nonexact suggestion requires a match-or-separate choice before either import action. Choices recalculate band and companion performance references; changing a choice clears row confirmations. An unchanged resolved import completes without writes. Issues remain readable in their own detail list.

The approved harness repair provides exact active-task SHA-256 reconciliation with an audit note and pending-source preservation. task-edit executes the actual Backlog CLI and checkpoints only paths recorded in live modifiedFiles. No hook events were fabricated, baseline reset or client activation claimed. AGENTS.md now contains the requested independent model/reasoning selection and per-activity reporting requirements; the pre-existing Groma block was preserved outside the commits.

## Acceptance criteria validation

AC1: count buttons and explicit link choices are exercised by real native controls and public application tests.
AC2: 100-row review, no nested ScrollView, fixed upload footer and complete action bounds at 360x540dp in both appearances pass.
AC3: unresolved suggestions block every apply, explicit separate is preserved, confirmed subsets and bulk apply use existing validation, invalid/stale data saves nothing, and cancellation preserves Room/TSV/opinions.
AC4: JVM regressions, two executable match/separate Cucumber examples, native rotation/choices/bounds/persistence tests and tooling regressions pass. Test mapping hashes were reviewed at their existing levels.
AC5: README, BR-034, CSV schema and workflow diagram describe the final behavior.
AC6: 37 public harness CLI/hook regressions pass, including stale fingerprints, unrelated task changes, missing modified-file checkpoints and premature Done. Real check/doctor now pass with observedEvents empty and activationVerified false.
AC7: application/native tests cover explicit canonical choices, aliases, no-match, companion IDs, canonical metadata, uploaded labels and no-op imports. ADR0019 records approved local workflow changes; ADR0028 records audited manual recovery.

## How to test

### Automated tests

Verified task-owned sources in /private/tmp/wacken-csv-285, isolated from the unrelated unfinished AtomicBandLinkingUseCaseTest.java in the original dirty checkout.
Command: ./gradlew -Dorg.gradle.java.home=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home test qaTest :app:lintDebug assembleDebug assembleRelease
Result: success; domain 69, application 192, infrastructure 33 tests, no failures. Both coverage gates and ArchUnit pass. App debug/release each report 325 tests with 16 existing opt-in API tests skipped. Cucumber reports 95 cases with 26 existing opt-in/API/runner-control cases skipped; both new local CSV examples execute. No skipped definitions or filters were added by this change.
The final added canonical-label assertion was followed by another successful complete application suite and coverage run.
Command: sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.LocalCsvImportReviewAndroidTest
Result: 10/10 actual API36 native tests pass. The later equivalent display-name loop cleanup is covered by the final JVM/BDD/lint/build checks and dedicated uploaded-label assertion.
Command: python3 scripts/tests/test_backlog_harness.py
Result: 37/37 pass.
Command: python3 -m unittest discover -s scripts/tests -p test_testing*.py
Result: 31/31 pass after supplying the existing pinned reporting dependencies in the isolated checkout. Final source mapping verification: test_testing_inventory.py, 8/8 pass.
Pinned Bun1.4.3: 27/27 Groma gate positive/negative fixtures pass.
Pinned semantic gate: errors empty, 111 components, 353 owned sources, 14 flows, 92 reviewed duplicate groups; both scans create zero components and retain repeatability.
git diff --check passes.
Fresh debug and release APKs were built. Release artifact is app-release-unsigned.apk; no signed-release, upgrade or publication claim.

### Manual validation

Automated native checks interact with the real summary, spinner, row choices and actions against Room/TSV fixtures. Human outdoor usability and physical-device acceptance were not performed.
Owner steps: select bands.csv, inspect counts, open to-link, choose a candidate or Keep separate for every suggestion, inspect finalized additions/removals, select individual confirmations or Import all, verify saved lineup, then repeat with Cancel and malformed input. Invalid rows must disable bulk import; failed combined validation must expose issue details and preserve existing data.

## TDD / BDD / approval-test evidence

Red before production: Import all originally reloaded instead of importing; summary control was absent; upload actions were inside the ScrollView; native button bounds exposed platform panel clipping. Link native regression failed before adding to-link controls. Unchanged completion regression failed before enabling a no-op bulk completion.
The existing Summer Breeze fixture regression and new public review/resolve/apply tests protect uppercase identity reuse, exact changed IDs, aliases, separate choices, duplicate selected spellings, companion references and stale snapshots. Existing cancellation, rejected rows, metadata, opinion and rollback characterization was retained.
Public harness regressions failed for missing reconcile/task-edit operations, then passed with the repair. BDD examples exercise explicit match and separate through real application policy and controlled repository ports.
Verification found and repaired an independent malformed-band/valid-stage regression and direct legacy catalog access; no architecture exemption was added.

## Architecture impact

Architecture-significant change: yes.
Approval received: owner explicitly approved existing matching, required match-or-separate before import, harness repair and finishing this workflow on 2026-12-14.
Application review owns identity orchestration and uses published catalog snapshots; existing matcher retains suggestion policy. Android provides decisions, existing TSV/Room transaction and rating protection remain. No schema, backend API, dependency, remote import service or new domain policy.
ADR impact: updated ADR0019 for explicit local CSV identity choices and ADR0028 for audited missing-hook recovery.
Scanner evidence was proposed outside the repository and inspected before acceptance. Exact review in backlog/docs/groma-csv-review-2026-12-14.md preserves architecture, pins and exceptions, replaces only the changed constructor-wiring duplicate identity, retains all compiler warning counts, and records three existing informational counter deltas. Coverage minima increased; no blanket exception or lint suppression.
Map semantics and layout are unchanged; no Groma-owned file was edited.

## README impact

README impact: updated summary/details/actions, explicit identity decisions, no-op completion, error details and manual harness path.

## Business requirements impact

Business requirements impact: updated BR-034 and CSV schema documentation for explicit local matching and file-reference IDs.

## Diagram impact

Diagram impact: updated README Mermaid workflow with explicit match-or-separate before final diff. Authored Groma map semantics are unchanged.

## Commits / logical change list

1943eac: audited harness reconciliation, deterministic CLI checkpoints and model/reasoning instructions.
1d44181: compact CSV review and explicit identity choices, native/application/BDD tests and docs.
21cfdb3: equivalent typed display-name resolution.
fa65c78: canonical uploaded-label assertion and exact scanner evidence review.
Final task evidence is committed separately. Branch: codex/task-285-csv-summary. No merge or publication performed.

## Risks and follow-up

Local imports retain their existing cache-only semantics; later shared sync can refresh master data. Existing explicit group-wide festival creation remains separate. New aliases are not saved by local import.
The original checkout still contains unrelated untracked AtomicBandLinkingUseCaseTest.java with missing ImportedBandLinkGateway and incompatible FestivalLineupEntry constructors, which blocks its normal application test compilation. It was preserved; complete task verification used a checkout containing all task-owned changes and no unrelated WIP test.
API23 execution, opt-in real SQL/HTTP suites, signed upgrade and human acceptance are not claimed. Full default suites retain the documented opt-in skips.
Client hooks remain unobserved. Explicit harness validation works, but automatic interception still requires real client support and trust. Reconciliation records owner-reviewed provenance rather than proving historical CLI-only updates.
Model reporting: this session identifies as GPT-6; exact variant, reasoning setting and actual token consumption are not exposed. The available model list included GPT-5.6 and GPT-6 variants, but no active-session switching control was available. No model switching or token usage was simulated.
<!-- SECTION:NOTES:END -->
