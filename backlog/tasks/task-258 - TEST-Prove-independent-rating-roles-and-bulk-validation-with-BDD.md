---
id: TASK-258
title: 'TEST: Prove independent rating roles and bulk validation with BDD'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-08 13:46'
labels:
  - bdd
  - ratings
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-255
references:
  - doc-2
  - doc-3
modified_files:
  - application/src/qaTest/resources/features/rating-model2.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/RatingModel2ApiSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/BackendContractSteps.java
  - backend/flyway/tests/band_opinion_proposals.sql
  - backend/flyway/tests/band_opinions_api.py
  - testing/catalog.json
  - testing/test-map.json
  - README.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a release tester, I want business-readable executable examples for the revised lifecycle so the prior unconditional-promotion behavior cannot return. Reuse the approved runner and existing real database/native gates; do not replace atomicity or ownership checks with mocks alone.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Executable scenarios prove overall3/intent5/performance4 remains independent until an accepted proposal changes overall to4.
- [x] #2 Scenario outlines cover missing opinion auto-initialization, equal values, missing/reset performance, individual accept, keep current and Accept all with exact expected values.
- [x] #3 Scenarios prove new-festival intent copies only accepted opinions once and existing snapshots remain unchanged after direct edits, acceptance or correction.
- [x] #4 Replay, stale review, concurrent edits, member isolation and interrupted archive/bulk actions have deterministic failure/recovery assertions linked to real API/native evidence.
- [x] #5 Each scenario links the relevant Backlog criteria and business rules; reports retain scenario IDs and distinguish application behavior from required SQL/native validation.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Add business-readable scenario outlines for revised rating lifecycle through the existing Cucumber runner. Reuse the real staged PostgreSQL/PostgREST gate: add a rollback-only authoritative observation fixture with named cases for3/5/4, missing initialization, equal/missing/reset omission, Accept/Keep/Accept-all, once-only accepted seeding, direct/correction protection and exact replay/mixed conflicts. Cucumber examples assert actual captured values from named real cases; existing SQL rollback/ownership and HTTP concurrency assertions remain mandatory. Cache each isolated gate invocation only within the current Cucumber JVM so one run provides fresh attributable observations, never a stale prior report. Add public preference/direct/review component scenarios where they exercise Java application behavior, without reimplementing authoritative archive policy in mocks. Link scenario IDs, task criteria and BR078/094/098–100/105a/113–119 in source tags and test inventory. Observe red missing observations/glue, then full lower-level and explicit real-system selection green. Preserve default opt-in system tags and report limits. No new emulator policy matrix; existing focused native evidence stays linked. Reconcile README/current requirements/diagram/ADR impacts and CLI final evidence before Done.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Adds21 revised real-system examples with named fresh PostgreSQL/HTTP observations; preserves the existing staged upgrade, ownership, race, rollback and replay assertions.

## Acceptance criteria validation

All 7 acceptance criteria are checked in the canonical Backlog CLI. The original task-specific validation and any limitations are preserved verbatim below. This reconciliation changes note structure only; it checks no additional criterion and records no human acceptance.

## How to test

The approved implementation was fast-forwarded into main from30c1422 to256958b on8December2026. A clean checkout of that merged commit passed domain/application/infrastructure JVM suites, Android JVM debug/release suites, ordinary Cucumber BDD, coverage gates and lintDebug. All23 opt-in real SQL/HTTP BDD examples passed after starting the local Docker engine; the creation gate executed16 HTTP regressions without skips, including Summer Breeze63-band import. Ordinary Android JVM fixture skips remain skips. Groma passed with111components,352owned sources,14flows and92reviewed duplicate groups. Reporting31/31 and harness34/34 controls passed. Reproduce with the README commands and JDK21/installed Android SDK; use disposable SQL fixtures. The clean validation checkout excludes preserved unrelated TASK246 WIP. Prior native evidence remains as recorded below; this audit adds no emulator or human execution.

## TDD / BDD / approval-test evidence

Existing red-to-green and characterization evidence is preserved below. The merge/audit changes no runtime policy and needed no new implementation test. Relevant checks were rerun on merged source256958b. Assertions and exact example inputs remain in the committed tests, including their failure controls; no skipped gate is represented as passing.

## Architecture impact

Architecture-significant change: no for the original task. No product/runtime architecture change; tests exercise the already-approved contracts.

The merge/audit itself introduces no new architecture, API, schema or dependency design. ADR impact: none, because integration adds no architectural decision beyond the already-approved implementation; original ADR evidence remains below.

## README impact

README impact: updated with the merged implementation, documenting the implemented domain boundaries, rating roles, relevant BDD commands and evidence limits. This note-format reconciliation requires no additional README change because public behavior/setup are unchanged.

## Business requirements impact

Business requirements impact: updated through the current rating requirements in doc-3 and linked from the README; original task-specific rule impacts remain below. The merge audit changes no business rule and does not restore superseded unconditional-promotion expectations.

## Diagram impact

Diagram impact: none, because this merge audit and note formatting change no architecture semantics. The merged approved Groma model passed its fresh two-scan gate.

## Commits / logical change list

Implementation history and per-task logical changes are preserved below and are now included in main at256958b. The integration fast-forward retained the preceding TASK275 changes. This audit used the Backlog CLI from /Users/dino/Documents/backlog/wacken for all task metadata updates.

## Risks and follow-up

TASK266 remains In Progress with genuine human/report acceptance and exact-artifact device/upgrade requirements open. TASK246 remains an independent nondeferrable release blocker. No shared backend rollout, publication or owner acceptance was performed. Earlier explicit limitations and deferred findings remain in the original evidence ledger below. Current main's reporting dependency audit has3moderate findings and0high/critical; no automatic dependency upgrade or risk acceptance was applied. Original note text is retained for chronology, not as a claim that older artifacts certify the new build.

## Original implementation ledger (preserved verbatim)

Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.

Owner testing direction applied: policy/recovery/scenario matrices run at JVM/API levels; no additional emulator run or emulator configuration change. RED: 21 Cucumber examples failed for missing named fresh observations while the underlying SQL/HTTP gate passed. GREEN: :application:test :application:qaTest -PqaTags=@rating-model2 on JDK21 passed (183 application tests, 21 real system examples, 36 excluded). All prior staged upgrade/SQL/HTTP assertions remain mandatory. New missing-performance and distinct-201-item bound controls pass. Named SQL observations read actor-scoped actual state; isolated subtransactions characterize acceptance then restore Keep/stale contexts. No archive policy was recreated in mocks. One gate invocation is cached only within its current Cucumber JVM, never across runs. Inventory 6/6 passes with reviewed source hashes and four stable outline/case IDs linked to current TASK258 criteria/BRs. Existing focused Room/view native evidence remains in TASK253–255; no human acceptance inferred. README updated. Canonical delivery governance: current requirements doc3 and accepted ADR0027/0029/0030/doc2 remain authoritative; this test-only change needs no new domain/diagram/ADR decision. Reproducible manual review: run the documented opt-in command, inspect each Cucumber example and retained gate output; these are automated observations, not a fabricated human session.
<!-- SECTION:NOTES:END -->
