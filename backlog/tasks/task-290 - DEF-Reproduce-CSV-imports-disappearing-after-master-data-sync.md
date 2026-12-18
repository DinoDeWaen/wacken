---
id: TASK-290
title: 'DEF: Reproduce CSV imports disappearing after master data sync'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18 08:45'
updated_date: '2026-12-18 08:50'
labels: []
dependencies: []
references:
  - syncedbandrepository
modified_files:
  - >-
    infrastructure/src/test/java/be/wacken/planner/infrastructure/CsvImportMasterSyncRegressionTest.java
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Add a focused failing regression for locally imported bands disappearing when the normal master data source refreshes the cache. Tests only.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 A focused regression fails because an imported band disappears after master data sync.
- [x] #2 Record the failing command and observed result without changing production code.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reproduce the cache refresh loss using real synced and file-backed repositories. 2. Run the focused test and record the expected failure. 3. Leave production code unchanged.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Tests only, using existing repository contracts.

Added a JVM regression using the real CSV use case, file-backed import source and shared cache with a separate master source. Focused Gradle test fails at the post-sync visibility assertion as expected. Full ./gradlew test ran with Android SDK configured and failed only on this regression (infrastructure: 34 tests, 1 failure). No production code changed. The test models the Android wiring with in-memory master/cache; it does not instantiate Android AppRepositories. README impact: none, because only a regression test was added.
<!-- SECTION:NOTES:END -->
