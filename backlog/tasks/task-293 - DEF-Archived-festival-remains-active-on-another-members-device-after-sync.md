---
id: TASK-293
title: 'DEF: Archived festival remains active on another member''s device after sync'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-19 12:18'
updated_date: '2026-12-19 14:52'
labels: []
dependencies: []
references:
  - syncingratingrepository
  - ratingstatesync
  - apprepositories
modified_files:
  - >-
    app/src/test/java/be/wacken/planner/SyncingFestivalPlanningRatingRepositoryTest.java
  - >-
    app/src/main/java/be/wacken/planner/SyncingFestivalPlanningRatingRepository.java
  - app/src/test/java/be/wacken/planner/RatingStateSyncTest.java
  - app/src/main/java/be/wacken/planner/RatingStateSync.java
  - >-
    app/src/test/java/be/wacken/planner/SyncingPersonalBandRatingHistoryRepositoryTest.java
  - >-
    app/src/main/java/be/wacken/planner/SyncingPersonalBandRatingHistoryRepository.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/test/java/be/wacken/planner/PendingSyncSummaryTest.java
  - app/src/main/java/be/wacken/planner/PendingSyncSummary.java
  - testing/test-map.json
priority: high
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Sofie still sees Wacken Open Air 2026 as active and sync fails after the group archived it and activated Summer Breeze. Production reports archived-rating correction guard failures. Preserve pending ratings and refresh the current festival.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 A member with stale festival data can sync and see the archived festival and newly active festival.
- [ ] #2 Pending ratings are preserved and synchronized through authorized rating paths without bypassing archive audit rules.
- [x] #3 A focused regression test reproduces the failing case and passes after the fix.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Traced archived rating guard and existing correction flow.
2. Reproduced the planning sync failure with a unit test.
3. Retained archived edits, continued active sync, protected pending data during pulls, and added correction guidance.
4. Built the debug APK and ran Android unit tests. Device validation remains pending.
Standard depth; existing boundaries retained.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Archived pending ratings are retained for explicit audited correction. Other ratings continue syncing and the refreshed festival catalog remains available. Server pulls no longer overwrite retained planning or personal edits.

## Acceptance criteria validation
Focused regression initially failed on archived planning uploads. Android unit suite now passes. Device validation of Sofie’s account remains pending.

## How to test
### Automated tests
- ./gradlew :app:testDebugUnitTest :app:assembleDebug passed with JDK 21 and Android SDK.
- Python testing-tool suite: 30 passed, 1 failed due to an existing SignedUpgradeInstrumentation source hash mismatch on origin/main.
### Manual validation
- Sync a device with pending Wacken ratings after another member archives Wacken and activates Summer Breeze. Review retained archived edits using Correct my archived rating.

README impact: none, because existing sync and correction workflows are preserved.
Business requirements impact: none, because archived corrections already require explicit confirmation.
Diagram impact: none, because component boundaries are unchanged.
ADR impact: none, because the existing architecture and audit policy are unchanged.
<!-- SECTION:NOTES:END -->
