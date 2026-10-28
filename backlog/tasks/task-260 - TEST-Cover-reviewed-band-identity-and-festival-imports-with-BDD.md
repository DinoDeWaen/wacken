---
id: TASK-260
title: 'TEST: Cover reviewed band identity and festival imports with BDD'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-10-28 19:48'
labels:
  - bdd
  - band-identity
  - imports
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-251
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an admin, I want executable specifications for identity review and reliable imports so data cleanup cannot detach preferences or overwrite metadata. Reuse existing real integration/native coverage, and add business-readable assertions around the approved behavior.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Scenarios prove exact canonical reuse, new bands, explicit alias acceptance, no-match and ambiguous names never silently merge identity or opinions.
- [ ] #2 Reviewed metadata scenarios distinguish verified evidence, explicit acceptance, missing-only updates, existing links and cancelled searches.
- [ ] #3 Festival import scenarios validate known/unknown lineup handling and preserve previous data/ratings on rejected rows or failed persistence.
- [ ] #4 Stable identity survives metadata and festival-name changes; required Summer Breeze real-creation regressions stay linked and executed in their existing gate.
- [ ] #5 Each feature maps to current criteria and exact expected outcomes, with native/API evidence linked where application scenarios alone cannot prove the workflow.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.
<!-- SECTION:NOTES:END -->
