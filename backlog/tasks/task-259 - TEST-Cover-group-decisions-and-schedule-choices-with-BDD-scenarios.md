---
id: TASK-259
title: 'TEST: Cover group decisions and schedule choices with BDD scenarios'
status: Done
assignee:
  - codex
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 13:18'
labels:
  - bdd
  - scheduling
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-252
modified_files:
  - >-
    application/src/qaTest/java/be/wacken/planner/application/GroupPlanningSteps.java
  - application/src/qaTest/resources/features/group-planning.feature
  - testing/catalog.json
  - testing/test-map.json
  - README.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a group planner, I want executable examples that explain why performances are chosen or excluded. Cover current decision and manual-choice rules through public planning interfaces without altering the agreed policies.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Scenario outlines exercise the current approved must-see, veto, optional and unrated group decision rules with exact member preferences and expected decisions.
- [x] #2 Scenarios cover overlap/conflict alternatives, ties, walking assumptions and festival-day cutoff with concrete performance times and expected selected results.
- [x] #3 Manual select/clear and offline choice recovery preserve the selected festival and existing persisted choice semantics.
- [x] #4 Changing overall band or performance ratings leaves a festival schedule unchanged unless that festival planning intent changes.
- [x] #5 Cases map to business rules/acceptance criteria and run in CI with scenario-level results; unchanged existing policies are characterized rather than redesigned.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Characterize current public GroupPlanning and ManualScheduleChoices in Cucumber on JVM: exact preference decision outlines; concrete timed overlap/tie/walking/day-cutoff results; explicit select/clear with durable map reopen, invalid/stale keys and foreign-festival rejection; independent overall/performance repositories cannot affect schedule, while planning intent can. Controlled repositories store facts only; real decision policy executes unchanged. Add case/criterion/BR mappings, meaningful negative controls, observe failing missing glue then green focused/default reports. No emulator matrix. Update README and record current requirements/diagram/ADR impact ruling and exact commands through CLI.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.

RED: 17 undefined Cucumber examples before glue. Initial characterization then exposed expected GO versus actual OPTIONAL for a single highest-intent3; inspected PerformanceConflictResolver scheduleStatus and retained actual unchanged scheduler behavior. Ruling: characterize max3 as OPTIONAL at the public schedule seam, without changing policy or standalone decision rules — TASK259 explicitly requests current policy — cost if wrong: business policy would need a separate approved change, not hidden inside tests. GREEN: :application:test (183) plus focused :application:qaTest -PqaTags=@planning-bdd (17 examples); ordinary :application:qaTest passes48 examples with26 opt-in/control exclusions. Exact preferences include must-see overriding vetoes,4 with one/two vetoes,3 with/without veto,2 optional and0 absent. Concrete middle-window overlap winner/tie/support, walking5/15/stored9,01:59/02:00 boundary, exact persisted keys, offline map reopen/clear and foreign festival rejection pass. ActiveFestivalRatingRepository projects only actual festival intent; separate accepted opinion reads and real RecordFestivalAfterRatingUseCase edits preserve complete schedule while an intent veto changes it. Existing ManualScheduleChoicesTest negative controls cover stale/forged keys, immutable snapshots and festival scope. Inventory6/6 and diff check pass. Reproducible review: focused command and Cucumber HTML show all exact inputs/results; offline map reconstruction is application evidence only, actual Android persistence remains linked to TASK252 native evidence. Canonical delivery governance: README documents behavior/commands/limits; current requirements doc3 preserves independent roles and accepted ADR0027/0029/0030 plus doc2 remain authoritative. No production policy or architecture diagram/ADR change is required.
<!-- SECTION:NOTES:END -->
