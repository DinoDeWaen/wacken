---
id: TASK-259
title: 'TEST: Cover group decisions and schedule choices with BDD scenarios'
status: Done
assignee:
  - codex
created_date: '2026-10-27 06:54'
updated_date: '2026-12-08 13:46'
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
## Implementation summary

Adds17 JVM examples through published planning/manual-choice APIs for exact preferences, timed alternatives, walking, day cutoff, offline map recovery and independent rating roles.

## Acceptance criteria validation

All 7 acceptance criteria are checked in the canonical Backlog CLI. The original task-specific validation and any limitations are preserved verbatim below. This reconciliation changes note structure only; it checks no additional criterion and records no human acceptance.

## How to test

The approved implementation was fast-forwarded into main from30c1422 to256958b on8December2026. A clean checkout of that merged commit passed domain/application/infrastructure JVM suites, Android JVM debug/release suites, ordinary Cucumber BDD, coverage gates and lintDebug. All23 opt-in real SQL/HTTP BDD examples passed after starting the local Docker engine; the creation gate executed16 HTTP regressions without skips, including Summer Breeze63-band import. Ordinary Android JVM fixture skips remain skips. Groma passed with111components,352owned sources,14flows and92reviewed duplicate groups. Reporting31/31 and harness34/34 controls passed. Reproduce with the README commands and JDK21/installed Android SDK; use disposable SQL fixtures. The clean validation checkout excludes preserved unrelated TASK246 WIP. Prior native evidence remains as recorded below; this audit adds no emulator or human execution.

## TDD / BDD / approval-test evidence

Existing red-to-green and characterization evidence is preserved below. The merge/audit changes no runtime policy and needed no new implementation test. Relevant checks were rerun on merged source256958b. Assertions and exact example inputs remain in the committed tests, including their failure controls; no skipped gate is represented as passing.

## Architecture impact

Architecture-significant change: no for the original task. No product/runtime architecture change; current scheduler policy is characterized unchanged.

The merge/audit itself introduces no new architecture, API, schema or dependency design. ADR impact: none, because integration adds no architectural decision beyond the already-approved implementation; original ADR evidence remains below.

## README impact

README impact: updated with the merged implementation, documenting the implemented domain boundaries, rating roles, relevant BDD commands and evidence limits. This note-format reconciliation requires no additional README change because public behavior/setup are unchanged.

## Business requirements impact

Business requirements impact: updated through the current rating requirements in doc-3 and linked from the README; original task-specific rule impacts remain below. The merge audit changes no business rule and does not restore superseded unconditional-promotion expectations.

## Diagram impact

Diagram impact: none, because this merge audit and note formatting change no architecture semantics. The merged approved Groma model passed its fresh two-scan gate.

## Commits / logical change list

Implementation history and per-task logical changes are preserved below and are now included in main at256958b. The integration fast-forward retained the preceding TASK275 changes. This audit used the Backlog CLI from /Users/dino/Documents/backlog/wacken for all task metadata updates.

## Risks and follow-up

TASK266 remains In Progress with genuine human/report acceptance and exact-artifact device/upgrade requirements open. TASK246 remains an independent nondeferrable release blocker. No shared backend rollout, publication or owner acceptance was performed. Earlier explicit limitations and deferred findings remain in the original evidence ledger below. Current main's reporting dependency audit has3moderate findings and0high/critical; no automatic dependency upgrade or risk acceptance was applied. Original note text is retained for chronology, not as a claim that older artifacts certify the new build.

## Original implementation ledger (preserved verbatim)

Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.

RED: 17 undefined Cucumber examples before glue. Initial characterization then exposed expected GO versus actual OPTIONAL for a single highest-intent3; inspected PerformanceConflictResolver scheduleStatus and retained actual unchanged scheduler behavior. Ruling: characterize max3 as OPTIONAL at the public schedule seam, without changing policy or standalone decision rules — TASK259 explicitly requests current policy — cost if wrong: business policy would need a separate approved change, not hidden inside tests. GREEN: :application:test (183) plus focused :application:qaTest -PqaTags=@planning-bdd (17 examples); ordinary :application:qaTest passes48 examples with26 opt-in/control exclusions. Exact preferences include must-see overriding vetoes,4 with one/two vetoes,3 with/without veto,2 optional and0 absent. Concrete middle-window overlap winner/tie/support, walking5/15/stored9,01:59/02:00 boundary, exact persisted keys, offline map reopen/clear and foreign festival rejection pass. ActiveFestivalRatingRepository projects only actual festival intent; separate accepted opinion reads and real RecordFestivalAfterRatingUseCase edits preserve complete schedule while an intent veto changes it. Existing ManualScheduleChoicesTest negative controls cover stale/forged keys, immutable snapshots and festival scope. Inventory6/6 and diff check pass. Reproducible review: focused command and Cucumber HTML show all exact inputs/results; offline map reconstruction is application evidence only, actual Android persistence remains linked to TASK252 native evidence. Canonical delivery governance: README documents behavior/commands/limits; current requirements doc3 preserves independent roles and accepted ADR0027/0029/0030 plus doc2 remain authoritative. No production policy or architecture diagram/ADR change is required.
<!-- SECTION:NOTES:END -->
