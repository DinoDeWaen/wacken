---
id: TASK-259
title: 'TEST: Cover group decisions and schedule choices with BDD scenarios'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-10-28 19:48'
labels:
  - bdd
  - scheduling
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-252
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a group planner, I want executable examples that explain why performances are chosen or excluded. Cover current decision and manual-choice rules through public planning interfaces without altering the agreed policies.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Scenario outlines exercise the current approved must-see, veto, optional and unrated group decision rules with exact member preferences and expected decisions.
- [ ] #2 Scenarios cover overlap/conflict alternatives, ties, walking assumptions and festival-day cutoff with concrete performance times and expected selected results.
- [ ] #3 Manual select/clear and offline choice recovery preserve the selected festival and existing persisted choice semantics.
- [ ] #4 Changing overall band or performance ratings leaves a festival schedule unchanged unless that festival planning intent changes.
- [ ] #5 Cases map to business rules/acceptance criteria and run in CI with scenario-level results; unchanged existing policies are characterized rather than redesigned.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.
<!-- SECTION:NOTES:END -->
