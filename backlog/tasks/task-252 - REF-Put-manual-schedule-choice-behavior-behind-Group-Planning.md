---
id: TASK-252
title: 'REF: Put manual schedule choice behavior behind Group Planning'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 22:03'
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
- [x] #1 Given generated and manually selected alternatives, existing visible choices and clears are characterized before extracting behavior from Android packaging.
- [x] #2 Given a member selects or clears an alternative, a Group Planning application interface owns candidate eligibility/identity and choice semantics while Android owns labels and rendering.
- [x] #3 Persisted conflict/candidate keys and pending offline choices remain compatible; a selected festival cannot read or write another festival choice.
- [x] #4 Given planning intent5 and overall/performance ratings3/2, generated and manually selected scheduling behavior uses only festival planning intent.
- [x] #5 Existing JVM/native regressions pass; approved boundary/port changes have an ADR and updated source ownership.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed approved doc-2/ADR0029 implementation: characterization before extraction; six JVM contract regressions; scoped API/internal state/fixed assembly; Android label delegate and same-festival async/recreation retention; preserved keys/store/pending contracts;3/5/2 planning independence; JVM/BDD/Android unit/lint/native checks; Groma source collaborations/test inventory and reviewed semantic baseline. Validation and manual reproduction are in task notes. No deferred acceptance criteria for this task; broader BDD259 and final release266 remain separate.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved concrete standard implementation on5 December2026 (“approved for standard”). No further architecture/schema permission is needed within the accepted design; shared deployment and final release acceptance remain separate.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

Native validation: existing3-case offline schedule gate initially failed the double-font decision recreation at line751. Investigation traced it to initial festival binding clearing the restored decision key. Fixed by preserving same-festival restored context and clearing only for a real scope change; rerun passed3/3 with0 skips. Source/candidate keys and pending Room writes unchanged. Full JVM/Android unit/lint checks passed before the final same-source rerun; new6 application contracts cover eligible/foreign candidates, scope, keys, stale fallback, defensive snapshots and forged metadata. Filtered application run passed its tests but failed global coverage for the subset; complete suite passed without changing coverage thresholds. CLI doc creation initially failed its shared Git lock under sandbox; rerun with the required permission succeeded. All task/doc/decision workflow updates now use Backlog CLI.

Final validation at product/map commit c36ede6: application170/170, domain66/66, infrastructure33/33; BDD26 executed/5 excluded controls; Android262 passed/16 fixture-dependent skips; lint passed. Native offline schedule3/3 passed with0 skips, including selection, independent ratings, double-font/light-dark and recreation. Pinned Groma gate passed101components319sources13flows84reviewedduplicate groups; two disposable scans created0 components. New similar constructor-validation group was individually reviewed: festival-scoped lock state and member SavedRating validation own distinct invariants; sharing would create cross-context coupling. No pin changes or new exceptions. Existing compiled ownership rules passed unchanged; new code has no repository/foreign-internal dependencies.
Acceptance1–4: existing UI/offline characterizations preceded extraction; published festival-bound API owns candidate eligibility/key/state and resolves selected facts from schedule inputs. Tests pin exact key strings, reject other festivals/foreign candidates and show overall3/intent5/performance2 context while generated/manual rating stays5 and other rating stores are not read by planning. Android retains existing labels/order and same-festival restored dialog. Selection validates before store write and publishes UI state only after successful save.
Architecture impact: accepted ADR0029, CLI decision-1/doc-2; one logical Group Planning responsibility within existing application module. README impact: updated scope/persistence/presentation split. Business requirements impact: none, existing approved scheduling policies and festival-intent input remain unchanged. Diagram impact: API/internal co-owned by new manualschedulechoices responsibility, real presentation and assembly calls added. ADR impact: accepted0029 recorded viaCLI. Schema/wire impact: none.
Manual reproduction: open a cached festival schedule, select an alternative, reopen details, switch light/dark and recreate at200% font; selected act and Unlock generated choice remain. Unlock restores the generated act without changing any rating. Existing native tests execute these actions on emulator-5554/API36. No human release/candidate acceptance claimed. Finalized plan: characterized, red contract, extracted/assembled/presented, diagnosed/fixed native restored-key regression, all relevant JVM/native checks, ownership/test mapping/baseline reconciliation. All Backlog workflow mutations performed throughCLI after the owner correction.
<!-- SECTION:NOTES:END -->
