---
id: TASK-258
title: 'TEST: Prove independent rating roles and bulk validation with BDD'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-10-28 19:48'
labels:
  - bdd
  - ratings
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-255
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a release tester, I want business-readable executable examples for the revised lifecycle so the prior unconditional-promotion behavior cannot return. Reuse the approved runner and existing real database/native gates; do not replace atomicity or ownership checks with mocks alone.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Executable scenarios prove overall3/intent5/performance4 remains independent until an accepted proposal changes overall to4.
- [ ] #2 Scenario outlines cover missing opinion auto-initialization, equal values, missing/reset performance, individual accept, keep current and Accept all with exact expected values.
- [ ] #3 Scenarios prove new-festival intent copies only accepted opinions once and existing snapshots remain unchanged after direct edits, acceptance or correction.
- [ ] #4 Replay, stale review, concurrent edits, member isolation and interrupted archive/bulk actions have deterministic failure/recovery assertions linked to real API/native evidence.
- [ ] #5 Each scenario links the relevant Backlog criteria and business rules; reports retain scenario IDs and distinguish application behavior from required SQL/native validation.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.
<!-- SECTION:NOTES:END -->
