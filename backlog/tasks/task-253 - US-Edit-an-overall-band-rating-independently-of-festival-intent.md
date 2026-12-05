---
id: TASK-253
title: 'US: Edit an overall band rating independently of festival intent'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 21:57'
labels:
  - ratings
  - band-preferences
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-248
references:
  - doc-2
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want to express how much I like a band separately from how hard I want to see it at a particular festival. Make overall preference a first-class member-owned action. Preserve current scale; deleting overall opinion/history is not added implicitly.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given a known band, a member can view and directly set their overall1-5 band rating without requiring a selected festival or an archived performance.
- [ ] #2 Given Slipknot overall3 and festival intent5, editing either value leaves the other unchanged and does not alter any performance assessment.
- [ ] #3 Given another member or festival, a direct opinion edit cannot change their values; source labels distinguish direct edits from performance-derived values.
- [ ] #4 An offline opinion edit is retained locally, remains visibly pending and syncs safely without a remote pull erasing newer work.
- [ ] #5 Creation of a later festival seeds intent once from the current accepted overall opinion; missing opinions remain unrated and later edits never refresh existing snapshots.
- [ ] #6 Any schema/auth/API changes preserve prior values and provenance, receive explicit approval and an ADR, and pass real persistence/upgrade tests.
- [ ] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.
<!-- SECTION:NOTES:END -->
