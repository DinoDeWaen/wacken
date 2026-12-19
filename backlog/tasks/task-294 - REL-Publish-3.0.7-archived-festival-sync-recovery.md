---
id: TASK-294
title: 'REL: Publish 3.0.7 archived festival sync recovery'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-19 16:04'
updated_date: '2026-12-19 20:29'
labels: []
dependencies: []
modified_files:
  - app/build.gradle
  - testing/test-map.json
  - releases/v3.0.7.md
  - README.md
  - backlog/docs/testing/releases/doc-19 - Release-test-report-3.0.7-final.md
  - tools/groma/architecture-baseline.json
  - backlog/docs/testing/releases/doc-20 - Release-test-report-3.0.7-retest.md
priority: high
type: chore
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Prepare and publish the signed GitHub release for TASK-293.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Signed 3.0.7 candidate includes the archived sync fix and passes applicable automated gates.
- [x] #2 Release readiness and explicit owner acceptance are recorded.
- [x] #3 GitHub publishes the verified signed APK and release notes.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Prepare version and release notes.
2. Build signed candidate and run release validation.
3. Record readiness and owner decision.
4. Merge and publish verified artifact.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Release packaging of existing fix.

Signed candidate 3.0.7-final built from a91a9d1, SHA-256 7f27f07813b13aa4f5ef45f9007d07c985a7f5aec5c4090814b0079168919ea5. Signed 3.0.6 upgrade, core JVM, BDD, API, coverage and lint passed. Readiness is blocked pending explicit owner decision. API36 native failed 7 of 135 tests, API23 untested, architecture scanner baseline exceeded, Android JVM suites contain API-delegated skips, manual cases unrecorded. Release report doc-19 records the evidence. No publication performed.

Retest candidate 3.0.7-retest from 86c808d12f7f548bae20cddfd2e10770f647a873, SHA-256 e3e4d45bff5f33742b646d7bd0b174571f9962b29c03654b7191669f06b2bb3b. Reviewed scanner and inventory differences; architecture and 31 tooling tests pass. Both JVM variants pass with isolated database fixtures, native API36 passes on the signed candidate and signed upgrade passes. GitHub CI run 50514580938 passed 135/135 native checks on API23 and API36 at the exact source SHA. API23 CI evidence lacks candidate APK binding; 59 manual cases remain unrecorded. Readiness requires explicit owner decision. Report doc-20 supersedes doc-19.

Owner explicitly approved publication of 3.0.7-retest with the 59 unrecorded human checks and API23 candidate-binding gap deferred. Readiness reports ready=true, zero blockers, 60 recorded deferrals. Signed APK and source are bound in doc-20.

Published https://github.com/DinoDeWaen/wacken/releases/tag/v3.0.7 as an official release. Tag resolves to 86c808d12f7f548bae20cddfd2e10770f647a873. Downloaded app-release.apk and verified SHA-256 e3e4d45bff5f33742b646d7bd0b174571f9962b29c03654b7191669f06b2bb3b. PR #21 merged. Release includes checksums and provenance. Owner-approved deferrals remain recorded in doc-20.
<!-- SECTION:NOTES:END -->
