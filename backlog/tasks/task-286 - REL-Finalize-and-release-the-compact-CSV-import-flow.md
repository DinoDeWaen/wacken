---
id: TASK-286
title: 'REL: Finalize and release the compact CSV import flow'
status: To Do
assignee: []
created_date: '2026-12-14 13:20'
labels:
  - release
  - csv
  - android
dependencies: []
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
