---
id: TASK-252
title: 'REF: Put manual schedule choice behavior behind Group Planning'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 20:26'
labels:
  - ddd
  - scheduling
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-250
priority: medium
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a maintainer, I want schedule choice rules testable without Android views while preserving the current calendar. Scope is manual choice semantics and its seam; changing conflict policies, lock history or group administration is out of scope.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given generated and manually selected alternatives, existing visible choices and clears are characterized before extracting behavior from Android packaging.
- [ ] #2 Given a member selects or clears an alternative, a Group Planning application interface owns candidate eligibility/identity and choice semantics while Android owns labels and rendering.
- [ ] #3 Persisted conflict/candidate keys and pending offline choices remain compatible; a selected festival cannot read or write another festival choice.
- [ ] #4 Given planning intent5 and overall/performance ratings3/2, generated and manually selected scheduling behavior uses only festival planning intent.
- [ ] #5 Existing JVM/native regressions pass; approved boundary/port changes have an ADR and updated source ownership.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.
<!-- SECTION:NOTES:END -->
