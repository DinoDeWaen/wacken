---
id: TASK-286
title: 'REL: Finalize and release the compact CSV import flow'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-14 13:20'
updated_date: '2026-12-16 07:48'
labels:
  - release
  - csv
  - android
dependencies: []
references:
  - reviewfestivalcsvusecase
modified_files:
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
  - app/build.gradle
  - releases/v3.0.4.md
  - README.md
  - testing/test-map.json
  - >-
    backlog/docs/testing/releases/doc-11 -
    Release-test-report-v3.0.4-task286-rc1.md
  - >-
    backlog/docs/testing/releases/doc-12 -
    Release-test-report-v3.0.4-task286-rc2.md
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - testing/catalog.json
  - tools/groma/architecture-baseline.json
  - backlog/docs/groma-csv-review-2026-12-14.md
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - >-
    backlog/docs/testing/releases/doc-14 -
    Release-test-report-v3.0.4-task286-rc3.md
  - >-
    backlog/docs/testing/releases/doc-15 -
    Release-test-report-v3.0.4-task286-rc4.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Finalize the completed TASK-285 CSV upload defect as official signed 3.0.4/code49. Preserve the explicitly approved match-or-separate behavior from codex/task-285-csv-summary and do not overwrite separate unpublished 3.0.1–3.0.3 drafts. Build in an isolated clean checkout, validate the actual Summer Breeze CSV and complete release gates, verify signer/upgrade continuity, prepare a source/APK/report-bound candidate and publish only when the existing readiness and owner gates pass. User requested finalise the defect and release on 2026-12-14.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The actual reported CSV and repeat import are verified on the final source and the completed CSV defect scope is traceable.
- [x] #2 Full required JVM, BDD, coverage, lint, real API, native and signed-upgrade evidence is collected without hiding failures or skipped requirements.
- [x] #3 A clean signed 3.0.4/code49 APK retains the stable certificate, package and minimum SDK, with exact source and SHA-256 recorded.
- [x] #4 A candidate report and publication-readiness result preserve required human outcomes, defect retests and explicit exact-candidate owner acceptance.
- [x] #5 README, release notes, requirements, diagram and ADR impact are recorded through the complete validation package.
- [ ] #6 When readiness passes, the official GitHub release is published with signed APK and evidence; downloaded public assets match the verified bytes.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed: isolated release branch; actual CSV/repeat characterization;3.0.4/code49 metadata and clean source90b1ec6; full local/CI evidence collected preserving failures; stable signer verified; signed APK built; same-signer45-to49 upgrade passed; candidate doc-11/readiness generated; signed draft and evidence uploaded/download verified. Deviations: CI/native and signed CSV test-cleanup failures prevent publication; required human/owner evidence and nondeferrable TASK246 remain open. No tag/merge/publication. Next: approve TASK246 proposal, resolve gates and retest a fresh bound candidate, perform actual human checks and exact-owner review, then publish only on readiness exit0. Architecture packaging impact none; no ADR change.

2026-12-16 draft refresh: build and bind signed rc4 from merged source; import source CI evidence; update the existing GitHub draft with versioned assets; download and verify checksums. Completed. Official publication remains gated on exact signed native/upgrade checks, human results and owner acceptance.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

TASK285 CSV defect is Done. Prepared signed 3.0.4/code49 candidate v3.0.4-task286-rc1 in an isolated worktree; official publication remains blocked. Draft: https://github.com/DinoDeWaen/wacken/releases/tag/untagged-52a619861d14bfd84649. Previous drafts and original workspace WIP were preserved.

Exact APK source: 90b1ec6da819f221cd0ab843171625fa29f81883. APK SHA256: 8abd32e090ae770d8b0034b3675019fc04451a3c132573e453e78e96a4df6e71. Stable signer SHA256: ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Package be.wacken.planner, minSdk23, version3.0.4/code49; verified v1/v2 signatures. Downloaded draft APK matched the digest. No public tag created.

## Acceptance criteria validation

AC1: Actual91-row Summer Breeze characterization passes:29 additions, Regarde Les Hommes Tomber alone removed, no false Abbie change, unchanged repeat after explicit choices.
AC2: Required evidence collected with all failed/skipped/missing outcomes visible; passing publication gates are not claimed.
AC3: Clean signed build record74921c05-6fad-451b-b351-effa2229d67a binds exact source and APK.
AC4: Backlog doc-11 and readiness preserve human Not run and owner Not accepted; readiness exit1, ready=false,57 blocking entries. Report digest763ce5f56d8b962a32446a79206baa714759de42a2f06d95f193bc4291898c93.
AC5: Release notes/README and impact notes updated.
AC6: Not complete: no official publication while mandatory gates fail.

## How to test

### Automated tests

Domain69, application193 and infrastructure33 passed. Default component BDD, coverage, lint, semantic Groma, runner safety, inventory and harness passed. Fixture-enabled real API JVM debug/release and creation/rating API passed. Ordinary and later CI JVM records retain opt-in skips; readiness selects the later skipped outcomes rather than concealing them.

Local full native API36 and CI API23/API36 each126 passed/two failed: returningAndRotationKeepSelectedFestivalScrollAndRejectArchivedPlanningEdits; detailAndOfflineExportSeparateEstablishedPlanningAndAfterWithCanonicalLinks. CSV debug-native10 passed within those runs.

CI https://github.com/DinoDeWaen/wacken/actions/runs/49300884579 failed the Cucumber failure-propagation control: unmapped case-export-v3-missing and case-export-v3-decisions. Imported11 CI records. Exact signed-APK CSV instrumentation failed10 cleanup cases with desugared Files.walk NoSuchMethodError; do not infer acceptance from debug tests. Earlier external-fixture absent-package and not-yet-booted attempts are also retained, not erased.

Signed upgrade record b66ae6a6-aee3-4e8f-9247-188820a4522a passed on separate fresh emulator userdata: published3.0/code45 to code49, matching stable signer; old-version negative control and retained auth, metadata, history, pending work and provenance verified. No production data/backend modified.

Draft assets: signed APK, candidate-report.html, readiness.json, release-validation.json, SHA256SUMS, automation-evidence.zip, upgrade-evidence.zip, current-index.json, groma-validation.json.

### Manual validation

Artifact metadata/signature, downloaded digest and draft/no-tag status inspected. Human checklist remains Not run. No owner decision inferred from the general release request. Client hooks are not proven active: doctor observedEvents empty, activationVerified=false; manual CLI checkpoints used.

## TDD / BDD / approval-test evidence

TASK285 retains its red/green UI/domain/BDD evidence. Release added the actual full-CSV/repeat characterization through the existing application pattern and ran all193 tests; metadata-only packaging does not add behavior. Failures above remain unresolved.

## Architecture impact

Architecture-significant change: no for this packaging task. No key rotation, new dependency, schema, API or distribution channel. Approval received: existing explicit CSV matching approval and request to finalize/release. ADR impact: none, because packaging uses the existing signed GitHub APK and candidate-report contracts.

## README impact

README impact: updated the3.0.4 signed draft/release-note link and truthful blocked publication status.

## Business requirements impact

Business requirements impact: none, because this task packages TASK285 behavior already reconciled with the business source; no new product scope or matching policy is introduced.

## Diagram impact

Diagram impact: none, because packaging and release evidence change no architectural relationships.

## Commits / logical change list

TASK285 completed on b82f464; release task467281e. Signed artifact source90b1ec6 includes full CSV characterization,3.0.4/code49 metadata and release notes. Subsequent commits contain report/validation documentation only; artifact source remains90b1ec6.

## Risks and follow-up

TASK286 stays In Progress. Mandatory release-process readiness must exit0 before tag/publication. Required full native exact-APK evidence, CI failures, human results and owner acceptance remain unresolved. TASK266 also requires unfinished nondeferrable TASK246 atomic linking persistence. Its standard per-band transaction/application-port/API/Room acknowledgement design is proposed in backlog/docs/release-3.1-linking-safety-proposal.md and explicitly requires human architecture approval before implementation. This release task does not waive or silently implement that scope.

## Model selection and consumption

Actual active model family GPT-6; exact variant/runtime reasoning setting and token usage were unavailable. No model switching or sub-agent execution occurred; no token figures fabricated. Activity reports state these limits.

Final report identity: v3.0.4-task286-rc2, doc-12. GitHub changed its untagged URL when release notes were updated; rc2 preserves the prior report while correcting the immutable download URL, with identical source/APK/build. Final draft: https://github.com/DinoDeWaen/wacken/releases/tag/untagged-3d65234235c69ad7d28c. rc1/doc-11 is retained as historical evidence and its earlier URL is superseded. No further draft-note edits planned; uploads preserve this URL.

Rebase/integration validation (2026-12-15): rebased codex/release-3.0.4-csv onto current main. Resolved overlapping 3.0.3/3.0.4 API and UI conflicts; retained automatic unique case-only reuse and added regression coverage. Fixed stale compact-dialog call and QA identity steps exposed by clean build. Validation passed: JAVA_HOME=$( /usr/libexec/java_home -v 21 ) ./gradlew clean test; ./gradlew qaTest; ./gradlew :app:lintDebug. CI still required before merge. This is branch integration only; TASK-286 readiness is still false and no official tag/publication is authorized by this merge request.

Follow-up after hosted CI: fixed the catalog execution count for the two-row explicit-identity outline and refreshed the reviewed native-test/feature source hashes. Local test_testing_inventory and test_bdd_runner now pass. CI Groma baseline still needs review for the code-level diagnostic increase and one new duplicate identity; API23/API36 hosted emulator jobs ended in adb device-offline errors and need a rerun.

Rebase curation: the Groma-generated candidate was reviewed with two repeatable clean scans. Architecture semantics, pins, and exceptions are unchanged; the constructor duplicate disposition and exact scanner/coverage deltas are recorded in backlog/docs/groma-csv-review-2026-12-14.md. README/business-requirements/diagram/ADR impact: none because this is evidence-baseline reconciliation with no product scope or architecture relationship change.

Hosted native rerun exposed stale androidTest API references not reached by JVM/QA Gradle tasks. Updated the Room-backed CSV review test to use FestivalBandCatalog.Snapshot, unresolvedLinks and the compact LINK/category UI; updated its reviewed source hash. Local :app:compileDebugAndroidTestJavaWithJavac passes. Awaiting a fresh hosted CI run.

## Draft refresh, 2026-12-16

Updated the existing [3.0.4 GitHub draft](https://github.com/DinoDeWaen/wacken/releases/tag/untagged-311f62120c3b669aa845) at the user's request. It remains a draft; no official release or tag was published.

Candidate v3.0.4-task286-rc4: source 013f0cbcb207ad190a85e01a83eae404c46f9e76, APK SHA-256 d1e69d875bab6a69a40726e4fef35a2c5fe9ef7d12a51b9b14d763d5578ca689, stable signer ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Signed clean build record 00b2d839-d73b-4014-8608-d1e238dd0638; baseline official 3.0.3/code48. Source CI run 49650398765 passed; imported source evidence includes debug native results, not signed-APK native validation.

Backlog doc-15 and versioned draft assets contain the report, evidence, checksums and readiness. Downloaded all rc4 assets and verified SHA256SUMS. Readiness exits 1: 59 human cases, 5 automation gates (Android JVM debug/release skipped; signed native API23/API36 and upgrade missing), and owner acceptance remain open. Prior rc2 assets are historical. rc3 was an internal report with a local URL; rc4 binds the actual draft asset URL.

README and release notes now point to the refreshed draft and report. Business requirements impact: none, because this refresh changes release evidence only. Diagram impact: none, because no architecture relationship changed. ADR impact: none, because signing and distribution use the existing design. TASK-286 remains In Progress; AC6 is unchecked.
<!-- SECTION:NOTES:END -->
