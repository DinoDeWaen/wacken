---
id: TASK-254
title: 'US: Archive performances and propose differing overall band ratings'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 09:53'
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
  - doc-3
modified_files:
  - app/src/main/java/be/wacken/planner/MainActivity.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java
  - >-
    app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java
  - app/src/main/java/be/wacken/planner/RoomArchivedRatingCorrectionCache.java
  - README.md
  - groma/flows/archive-and-establish-personal-opinions.md
  - >-
    application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java
  - >-
    groma/systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/festivalarchivegateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasearchivedratingcorrectiongateway.md
  - groma/flows/correct-own-archived-assessment.md
  - backlog/docs/doc-3 - Current-rating-requirements-and-release-boundary.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want after-festival experience to suggest an opinion update without equating performance quality with overall taste. Replace unconditional archive promotion with automatic initialization for missing opinions and reviewable differences for existing opinions. No per-band modal confirmation is introduced.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given overall3, intent5 and performance4, archive preserves intent5/performance4 and creates a proposed overall4 while accepted overall remains3.
- [x] #2 Given no overall opinion and a confirmed positive performance assessment, archive initializes the opinion automatically; equal values create no proposal and missing/reset values preserve the prior opinion.
- [x] #3 Given pending proposals, a new festival uses accepted opinions only; unaccepted proposed values never seed planning or drive scheduling.
- [x] #4 Archive and proposal/initialization outcomes are authorized and atomic; uncertain responses replay without duplicating proposals or overwriting later edits.
- [x] #5 Given a newer opinion or performance revision, stale proposals cannot silently overwrite it; corrections retain audit and yield deterministic current proposals according to the approved policy.
- [x] #6 Existing data/history/pending work survive non-destructive migration and compatible rollout; authoritative server checks and approved ADR replace unconditional promotion.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed approved doc-2 implementation and verification. real policy failure controls, staged installation, deterministic source heads/proposals/corrections, authenticated v2 app integration, durable own caches/review handoff and source/requirements/map/test reconciliation. New direct/review APIs and backend policy are complete; broader BDD258 and release266 remain separate.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

V019 real upgrade/own-read/disabled-write checks passed. Transaction-only direct mutation fixture passed independence3/5/4, same-value revision increment, immutable replay, stale conflict, changed operation rejection, separate member values, outsider denial and injected receipt failure rollback; fixture activation rolled back and did not deploy. V020 archive contract observed red missing RPC, then red permission denied before V021 grants, proving staged activation guard. New review SQL fixture covers keep/replay, corrected latest proposals, accepted-only once creation prefill, mixed stale/fresh bulk replay, direct protection and eligible source-A correction while newer B remains pending. Implementation remains in progress pending full new-policy gate, HTTP/concurrency/rollback controls and Android/Room integration. Ruling: preserve existing archived correction scope when no opinion exists (do not invent an opinion outside archive/direct edit); eligible corrections still update exact unchanged derived sources and reconcile actually pending newer proposals, never resurrect kept/equal older revisions.

Backend checkpoint: complete staged real gate passed V019 legacy/upgrade and current V020/21 SQL plus HTTP policy. Exact upgrade snapshot preserves values/dates/provenance/opinion revisions. New policy controls pass3/5/4, missing initialization/equal/reset omission, accepted-only once prefill, keep/replay, same-value direct revisions, mixed stale/fresh bulk replay, newest archive source, corrected latest proposal, eligible source-A correction while B pending, older A against equal newer B, unknown legacy source protection, owner denial and injected archive/direct/batch receipt rollback. New null-decision control caught silent Keep; fixed strict decision JSON type and verified red→green. Current HTTP controls pass concurrent direct/duplicate archive/duplicate bulk, revision races, per-member denial, derived-source correction, accept-vs-direct and correction-vs-direct races with immutable retries. Old RPC archive/correction mutations return update guidance. No shared backend deployment; Android/Room integration remains pending and tasks253–255 remain In Progress. New migrations use approved FlywayV019–V021; no SDK/dependency upgrade. Supabase changelog/current function docs checked; local SQL verifies invoker public wrappers, no anonymous mutation grants, owner RLS and no direct table writes.

Android integration now uses model2 archive/correction mutations with a strict capability guard and no legacy write fallback. Main archive wording reflects initialize-missing/propose-differences, then opens the own review list after confirmed archive. A post-commit read refreshes own proposals/current opinions; if that read is unavailable, the confirmed archive result remains valid and review explicitly labels cached state with Refresh recovery. Ordinary rating sync reads proposals and retained review state without sending review decisions. Durable direct/review work remains separate from accepted opinions and contributes to pending accounting. Lower-level transport/journal/presentation tests cover policy; owner requested minimal emulator checks.

Final product/map checkpointcd0e093: application177/177, domain69/69, infrastructure33/33; Android JVM292passed16existing fixture-dependent skips; BDD26executed5excluded; lint passed. Review-only native2/2 focused Room/UI smokes passed0skips, supplementing earlier19/19 opinion/editor/real-upgrade/correction-protection tests. The earlier one renderer startup timeout remains recorded and was not hidden or rerun into a broad matrix. Inventory6/6 and diff whitespace checks pass. Clean-checkout pinned Groma gate passes110components348owned sources14flows93individually reviewedduplicate groups, both scans0created; pins and two existing exceptions unchanged. Backend staged SQL/HTTP/concurrency/rollback policy gate previously passed at512fcc5; backend SQL has not changed since. No shared deployment, human candidate execution or release acceptance claimed.

Acceptance1–6: real staged server controls prove3/5/4→accepted3/proposed4, missing initialization, equal/reset/missing omission, accepted-only once creation prefill, immutable archive replay and atomic rollback/authorization. Newest committed archive order and exact assessment/opinion revisions protect direct/newer/unknown legacy sources; qualifying source corrections retain audit/original dates and reconcile pending newer candidates deterministically. Android uses guarded v2 writers, preserves local direct work and offers the review list after confirmed archive. Post-commit read failure leaves the confirmed archive intact with explicit cached Refresh recovery.
Architecture impact: ADR0030/doc-2 complete model2 lifecycle authority within the existing whole transaction. README impact: initialize/propose/review and old-writer update guidance documented. Business requirements impact: CLI doc-3 replaces named unconditional-promotion clauses. Diagram impact: archive/correction flow semantics and real review collaborators current viaGromaCLI. ADR impact: accepted0030/decision-2 implemented. Schema/wire impact: approved019–021 rollout; old unconditional archive/correction mutations reject update guidance.
Manual reproduction (not a human result): in the isolated model2 fixture, archive overall3/intent5/performance4 and inspect accepted3/proposed4 with source festival; missing overall initializes, equal/reset produce no proposal. Retry archive and correct source assessments; inspect deterministic candidate and unchanged original dates/audit. No live shared festival was archived for testing.
Finalized plan: real policy failure controls, staged installation, deterministic source heads/proposals/corrections, authenticated v2 app integration, durable own caches/review handoff and source/requirements/map/test reconciliation. New direct/review APIs and backend policy are complete; broader BDD258 and release266 remain separate.
<!-- SECTION:NOTES:END -->
