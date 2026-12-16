---
id: TASK-286
title: 'REL: Finalize and release the compact CSV import flow'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-14 13:20'
updated_date: '2026-12-16 18:57'
labels:
  - release
  - csv
  - android
dependencies: []
references:
  - localcsvimportreviewdialog
  - reviewfestivalcsvusecase
modified_files:
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - README.md
  - backlog/docs/business-requirements.md
  - backlog/docs/festival-data-csv-schemas.md
  - testing/test-map.json
  - testing/catalog.json
  - app/build.gradle
  - releases/v3.0.4-rc.5.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Finalize the completed TASK-285 CSV upload defect as official signed 3.0.4/code49. Preserve the explicitly approved match-or-separate behavior from codex/task-285-csv-summary and do not overwrite separate unpublished 3.0.1–3.0.3 drafts. Build in an isolated clean checkout, validate the actual Summer Breeze CSV and complete release gates, verify signer/upgrade continuity, prepare a source/APK/report-bound candidate and publish only when the existing readiness and owner gates pass. User requested finalise the defect and release on 2026-12-14.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 The actual reported CSV and repeat import are verified on the final source and the completed CSV defect scope is traceable.
- [ ] #2 Full required JVM, BDD, coverage, lint, real API, native and signed-upgrade evidence is collected without hiding failures or skipped requirements.
- [ ] #3 A clean signed 3.0.4/code49 APK retains the stable certificate, package and minimum SDK, with exact source and SHA-256 recorded.
- [ ] #4 A candidate report and publication-readiness result preserve required human outcomes, defect retests and explicit exact-candidate owner acceptance.
- [ ] #5 README, release notes, requirements, diagram and ADR impact are recorded through the complete validation package.
- [ ] #6 When readiness passes, the official GitHub release is published with signed APK and evidence; downloaded public assets match the verified bytes.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Prepare an isolated candidate from the approved CSV fix, excluding held defect work. 2. Bump version to 3.0.4/code49, build signed APK and run attributable tests. 3. Create an unpublished GitHub draft with source, checksums and honest validation evidence. Official publication and owner acceptance remain separate. Existing architecture unchanged; preserve all held work.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no for release packaging. Unique case-only behavior was approved by owner in TASK-289 and recorded in ADR0019. TASK-246, 282 and 287 are on hold by owner request. Candidate only; no official publication authorized.
<!-- SECTION:NOTES:END -->
