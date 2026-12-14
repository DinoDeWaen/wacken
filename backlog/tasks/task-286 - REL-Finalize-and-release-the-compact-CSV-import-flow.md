---
id: TASK-286
title: 'REL: Finalize and release the compact CSV import flow'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-14 13:20'
updated_date: '2026-12-14 13:30'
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
1. Use isolated codex/release-3.0.4-csv at the committed TASK-285 source; preserve older unpublished draft branches and original WIP. Verify the actual91-row CSV and repeat import against canonical data. 2. Bump version to3.0.4/code49, add release notes and README link, review inventory version hash, and commit a clean release source. 3. Collect exact-source JVM/BDD/coverage/lint, real creation/rating API and native evidence; retain all failures and required human gaps. 4. Verify the existing stable key without rotating it, build a signed candidate securely, compare package/version/signer with published3.0 and run isolated signed upgrade. 5. Generate candidate/report/readiness evidence, prepare the requested GitHub release artifacts, and publish only after source/APK/report-bound owner acceptance and readiness pass. 6. Verify downloaded assets, finalize evidence and task criteria; leave blockers explicit if publication gates remain unmet. Existing release channel and approved CSV identity workflow only; no new architecture/dependency/schema. Risks: historical native failures, existing TASK246 gate prerequisite, required human/exact-artifact acceptance and inactive client hooks.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Packaging the already approved TASK285 workflow through the existing signed GitHub APK channel; no key rotation, new deployment mechanism or matching-policy change. User requested finalise the defect and release on2026-12-14. Current latest published v3.0/code45; unpublished drafts3.0.1–3.0.3 reserve46–48. Select3.0.4/code49 without overwriting them. The 3.0.3 draft contains a separate automatic case-only policy; this release preserves the newer explicit match-or-separate approval and TASK285 source. Work continues in this isolated worktree with its own bound task context.

Full reported91-row Summer Breeze characterization passes on this exact explicit-review implementation:29 additions, only Regarde Les Hommes Tomber removed, no false Abbie changes and no changes after repeat resolution. Version metadata changed only46/3.0.1 to49/3.0.4; minimum SDK, signing and runner contracts unchanged. Reviewed application test and build-descriptor mapping hashes updated. Publication gate TASK266 still has nondeferrable TASK246 and actual owner/manual/exact-artifact requirements; these are not waived by a general release instruction.
<!-- SECTION:NOTES:END -->
