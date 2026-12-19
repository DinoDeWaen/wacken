---
id: TASK-294
title: 'REL: Publish 3.0.7 archived festival sync recovery'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-19 16:04'
updated_date: '2026-12-19 16:10'
labels: []
dependencies: []
modified_files:
  - app/build.gradle
  - testing/test-map.json
  - releases/v3.0.7.md
  - README.md
priority: high
type: chore
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Prepare and publish the signed GitHub release for TASK-293.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Signed 3.0.7 candidate includes the archived sync fix and passes applicable automated gates.
- [ ] #2 Release readiness and explicit owner acceptance are recorded.
- [ ] #3 GitHub publishes the verified signed APK and release notes.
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
<!-- SECTION:NOTES:END -->
