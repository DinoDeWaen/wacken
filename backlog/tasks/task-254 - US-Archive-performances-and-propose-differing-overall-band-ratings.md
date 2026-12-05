---
id: TASK-254
title: 'US: Archive performances and propose differing overall band ratings'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 21:57'
labels:
  - ratings
  - archive
  - band-preferences
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-253
references:
  - doc-2
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want after-festival experience to suggest an opinion update without equating performance quality with overall taste. Replace unconditional archive promotion with automatic initialization for missing opinions and reviewable differences for existing opinions. No per-band modal confirmation is introduced.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given overall3, intent5 and performance4, archive preserves intent5/performance4 and creates a proposed overall4 while accepted overall remains3.
- [ ] #2 Given no overall opinion and a confirmed positive performance assessment, archive initializes the opinion automatically; equal values create no proposal and missing/reset values preserve the prior opinion.
- [ ] #3 Given pending proposals, a new festival uses accepted opinions only; unaccepted proposed values never seed planning or drive scheduling.
- [ ] #4 Archive and proposal/initialization outcomes are authorized and atomic; uncertain responses replay without duplicating proposals or overwriting later edits.
- [ ] #5 Given a newer opinion or performance revision, stale proposals cannot silently overwrite it; corrections retain audit and yield deterministic current proposals according to the approved policy.
- [ ] #6 Existing data/history/pending work survive non-destructive migration and compatible rollout; authoritative server checks and approved ADR replace unconditional promotion.
- [ ] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.
<!-- SECTION:NOTES:END -->
