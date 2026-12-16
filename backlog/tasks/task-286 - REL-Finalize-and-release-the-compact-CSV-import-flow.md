---
id: TASK-286
title: 'REL: Finalize and release the compact CSV import flow'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-14 13:20'
updated_date: '2026-12-16 20:58'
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
  - >-
    backlog/docs/testing/releases/doc-16 -
    Release-test-report-csv-3.0.4-rc5-e964865.md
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
- [x] #3 A clean signed 3.0.4/code49 APK retains the stable certificate, package and minimum SDK, with exact source and SHA-256 recorded.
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

RC5 draft created at https://github.com/DinoDeWaen/wacken/releases/tag/untagged-ae27ca6300c834635e11
Source e964865ce3be9839346e6ca1bc06c0c93184a457, APK SHA256 121c7946e7683c2c63d83f0589ee35c7c8be259222844071ab0d41f25e5315fb. Stable signer ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f; package be.wacken.planner, version 3.0.4/code49, minSdk23.
Clean signed build, domain, application, BDD, infrastructure, lint and inventory passed. Android JVM evidence includes environment-gated skips. Exact APK native, signed upgrade, real API and owner acceptance remain pending. All five downloaded draft assets verified against SHA256SUMS. Existing v3.0.4 draft preserved. No official publication or acceptance claimed.
README impact: updated CSV review guidance. Business requirements impact: updated BR-034. Diagram impact: updated README local import flow. ADR impact: updated ADR0019 for owner-approved unique case-only reuse. TASK-246, TASK-282 and TASK-287 remain on hold.
<!-- SECTION:NOTES:END -->
