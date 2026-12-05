---
id: TASK-252
title: 'REF: Put manual schedule choice behavior behind Group Planning'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 21:59'
labels:
  - ddd
  - scheduling
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-250
references:
  - doc-2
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
# Manual schedule choices implementation plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox syntax for tracking.

**Goal:** Put manual choice identity, eligibility and selection behind Group Planning while preserving calendar presentation and persisted keys.

**Architecture:** Add planning.api.ManualScheduleChoices and planning.internal.ManualScheduleChoiceState, composed through ContextServices. Android ScheduleManualSelections delegates structural decisions and retains labels. Room/Supabase adapters retain their existing festival-bound contracts.

**Tech Stack:** Existing plain Java21, JUnit, ArchUnit and Android views; no dependencies.

**Spec:** backlog/docs/domain-release-remaining-design.md, TASK252; accepted ADR0029.

## Global constraints

- Preserve candidate key band|stage|start|end and sorted conflict keys joined with ||.
- Scope every read and write to the selected festival; keep existing pending payloads.
- Planning intent alone supplies generation; overall and performance opinions are not dependencies.
- Android owns LOCKED CHOICE / GENERATED CHOICE labels and rendering.

## Review focus

- Foreign candidate with identical name but different time/stage must be rejected before persistence.
- A stale persisted choice must fall back to the generated choice.
- Recalculated winner with the same conflict must retain the manual selection.
- Caller mutation of provided or returned lock maps must not alter internal state.
- Reads and writes with a foreign festival must fail without changing any lock.

## Task1: characterize and extract structural choice state

Files: create application/.../planning/api/ManualScheduleChoices.java and planning/internal/ManualScheduleChoiceState.java; modify assembly/ContextServices.java, app/.../ScheduleManualSelections.java and ScheduleActivity.java; create application/src/test/.../ManualScheduleChoicesTest.java; extend existing app ScheduleManualSelectionsTest.

Interfaces: ContextServices.manualChoices(String festivalId, Map<String,String> locks) returns ManualScheduleChoices. select(String festivalId, TimelineSlot slot, ScheduleDecisionCandidate candidate), clear(String festivalId, TimelineSlot slot), view(String festivalId, TimelineSlot slot), locks(String festivalId). view returns View(generated, visible, boolean manual, List<ScheduleDecisionCandidate> alternatives). Static conflictKey/candidateKey stay source compatible through the Android delegate and published API helpers.

- [ ] Run existing ScheduleManualSelectionsTest and SyncingScheduleLockStoreTest as characterization.
- [ ] Add failing JVM contracts: select eligible alternative; clear returns generated; foreign festival read/select/clear reject; foreign candidate key rejects and leaves locks unchanged; stale key falls back; exact persisted key string; defensive map snapshots; changed winner retains existing key. Overall3/performance2 cannot be supplied to this seam; generated intent5 stays5.
- [ ] Run :application:test --tests '*ManualScheduleChoicesTest'; observe missing contract failure.
- [ ] Implement state behind the fixed assembly method. Resolve eligible candidates from slot by key so caller-supplied ratings/status cannot replace generator facts. View contains no new UI status labels.
- [ ] Replace Android state with delegation and preserve labels, order and existing selected-person behavior. Bind ScheduleActivity presenter to selected festival; validate select/clear before the store call.
- [ ] Run JVM application and Android unit checks. Existing characterization must stay green.
- [ ] Extend existing bytecode boundary checks for the new published helpers if needed; no additional repository access allowed.
- [ ] Commit implementation and tests.

## Task2: evidence and ownership

- [ ] Describe scope/compatibility in README and task notes; preserve unchanged business rules/ADR0027 policy.
- [ ] Co-own API/internal files with existing scheduling responsibility using pinned Groma CLI. Add real source collaboration evidence.
- [ ] Review changed test mappings and source hashes.
- [ ] Run application/domain/infrastructure, Android unit/lint and appropriate native scheduling checks; retain skipped/missing evidence honestly.
- [ ] Commit product/map, review baseline delta, run pinned clean-checkout gate and record exact counts. No blind baseline updates.
- [ ] Mark TASK252 Done only once its required validation is complete; ledger results and proceed to approved opinion persistence work.

Authoritative approved specification: doc-2. Execute inline; owner approved standard.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved concrete standard implementation on5 December2026 (“approved for standard”). No further architecture/schema permission is needed within the accepted design; shared deployment and final release acceptance remain separate.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

Native validation: existing3-case offline schedule gate initially failed the double-font decision recreation at line751. Investigation traced it to initial festival binding clearing the restored decision key. Fixed by preserving same-festival restored context and clearing only for a real scope change; rerun passed3/3 with0 skips. Source/candidate keys and pending Room writes unchanged. Full JVM/Android unit/lint checks passed before the final same-source rerun; new6 application contracts cover eligible/foreign candidates, scope, keys, stale fallback, defensive snapshots and forged metadata. Filtered application run passed its tests but failed global coverage for the subset; complete suite passed without changing coverage thresholds. CLI doc creation initially failed its shared Git lock under sandbox; rerun with the required permission succeeded. All task/doc/decision workflow updates now use Backlog CLI.
<!-- SECTION:NOTES:END -->
