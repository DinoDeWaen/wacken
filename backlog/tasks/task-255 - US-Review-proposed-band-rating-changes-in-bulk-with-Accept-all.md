---
id: TASK-255
title: 'US: Review proposed band rating changes in bulk with Accept all'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 22:39'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Approved doc-2/ADR0030. Persist explicit reviewed per-row decisions and immutable batch receipts; maximum200 reviewed rows per call, stable identity/order and exact retry payload. Validate entire request before any effect; lock target opinion keys in sorted order. Eligible rows may succeed while stale rows return explicit conflict; authentication/transaction failure confirms no partial success. New direct/archival/correction RPCs activate together only after V020 has disabled old unconditional writers. Add real SQL/HTTP tests for mixed accept/keep, all, duplicate/bad input, unseen arrivals, cross-member denial, interrupted exact retry, stale opinion/assessment revisions, source correction and injected whole-call rollback. Then integrate member-scoped durable Room batch context and accessible single review screen with per-row Accept/Keep/Accept all, explicit retry (no automatic resend), recreation/theme/offline retention. Complete native/BDD evidence and CLI delivery record before Done.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

Backend checkpoint: complete staged real gate passed V019 legacy/upgrade and current V020/21 SQL plus HTTP policy. Exact upgrade snapshot preserves values/dates/provenance/opinion revisions. New policy controls pass3/5/4, missing initialization/equal/reset omission, accepted-only once prefill, keep/replay, same-value direct revisions, mixed stale/fresh bulk replay, newest archive source, corrected latest proposal, eligible source-A correction while B pending, older A against equal newer B, unknown legacy source protection, owner denial and injected archive/direct/batch receipt rollback. New null-decision control caught silent Keep; fixed strict decision JSON type and verified red→green. Current HTTP controls pass concurrent direct/duplicate archive/duplicate bulk, revision races, per-member denial, derived-source correction, accept-vs-direct and correction-vs-direct races with immutable retries. Old RPC archive/correction mutations return update guidance. No shared backend deployment; Android/Room integration remains pending and tasks253–255 remain In Progress. New migrations use approved FlywayV019–V021; no SDK/dependency upgrade. Supabase changelog/current function docs checked; local SQL verifies invoker public wrappers, no anonymous mutation grants, owner RLS and no direct table writes.
<!-- SECTION:NOTES:END -->
