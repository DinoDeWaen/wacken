---
id: TASK-253
title: 'US: Edit an overall band rating independently of festival intent'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 22:01'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Approved doc-2/decision-2 (ADR0030). Implement the additive opinion/proposal policy as one staged rollout, keeping V019 new mutations disabled until V020 authoritative writers and V021 capability activation exist.
1. Write real SQL/API failure controls and metadata/provenance domain tests. Add typed OpinionSource and accepted opinion revision while preserving legacy constructors/read compatibility.
2. Add FlywayV019 nullable direct provenance, opinion revisions and immutable operation receipts. Preserve every legacy value/date. V019-only direct writes denied; no unconditional-writer activation window.
3. Implement V020 source heads/order and atomic initialize/propose/correction rules (TASK254), V021 explicit batch decisions and capability activation (TASK255) before enabling direct edit. Validate intermediate upgrade states and replay/owner denial/rollback using disposable PostgreSQL/PostgREST.
4. Add Room12→13 canonical references, pending-opinion queue, proposal/batch caches and non-destructive migration evidence. Immutable attempted requests and predecessor/successor acknowledgement; pull cannot erase pending newer edits.
5. Publish narrow preferences API for own opinion/read/set with fixed assembly; authenticated transport and Room adapters. Add festival-independent native Band opinions entry, edit/source/Pending/Conflict state and detail links.
6. Verify3/5/4 independence, account switch, offline pending/conflict, exact operation replay, once-only accepted-opinion creation seed, current format preservation and native migration/recreation. Record source/map/test inventory and exact evidence through CLI.
Do not mark TASK253 Done until direct editing works end to end under the complete v2 capability. No shared backend deploy or release approval is implied.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.
<!-- SECTION:NOTES:END -->
