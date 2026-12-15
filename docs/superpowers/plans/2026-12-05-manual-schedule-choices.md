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
