---
id: TASK-255
title: 'US: Review proposed band rating changes in bulk with Accept all'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 21:57'
labels:
  - ratings
  - bulk-review
  - android
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-254
references:
  - doc-2
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want one review list after a festival and an Accept all shortcut so validation is quick. Existing ratings change only after individual or bulk acceptance; newly initialized missing opinions require no review. Preserve member ownership and avoid a series of dialogs.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 After archive, a review list shows each changed band, current overall rating, proposed rating and source festival/performance context; equal or missing/reset changes are absent.
- [ ] #2 A member can accept an individual proposal or keep the current rating, and Accept all applies all currently eligible pending changes without repetitive confirmation dialogs.
- [ ] #3 Keeping a current opinion resolves that proposal without changing the performance assessment; dismissed/resolved entries do not reappear on ordinary sync or archive replay.
- [ ] #4 Given a stale proposal or concurrent edit, bulk action reports the conflict and retains the newer opinion; partial outcomes are explicit and safe retries do not duplicate decisions.
- [ ] #5 Rotation, theme changes, interruption and offline/unavailable writes retain review context without falsely claiming remote success or replaying an action.
- [ ] #6 Normal and large-font dark/light screens expose accessible per-row choices, current/proposed values and Accept all; BDD/native tests cover mixed accept/keep, all, cancel and replay.
- [ ] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.
<!-- SECTION:NOTES:END -->
