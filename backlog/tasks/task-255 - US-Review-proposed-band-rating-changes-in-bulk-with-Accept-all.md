---
id: TASK-255
title: 'US: Review proposed band rating changes in bulk with Accept all'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-08 13:46'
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
  - doc-3
modified_files:
  - >-
    application/src/test/java/be/wacken/planner/application/OpinionReviewTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionProposal.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReview.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewBatch.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewStore.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionReview.java
  - >-
    application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java
  - app/src/test/java/be/wacken/planner/SupabaseOpinionReviewClientTest.java
  - app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java
  - app/src/test/java/be/wacken/planner/OpinionReviewSyncTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewSync.java
  - app/src/test/java/be/wacken/planner/OpinionReviewPersistenceTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewPersistence.java
  - app/src/test/java/be/wacken/planner/OpinionReviewJournalTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewJournal.java
  - app/src/androidTest/java/be/wacken/planner/OpinionReviewRoomAndroidTest.java
  - app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java
  - app/src/test/java/be/wacken/planner/OpinionReviewPresentationTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewPresentation.java
  - >-
    app/src/androidTest/java/be/wacken/planner/OpinionReviewAndroidSmokeTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewActivity.java
  - app/src/main/java/be/wacken/planner/OpinionServices.java
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/be/wacken/planner/SettingsActivity.java
  - app/src/main/java/be/wacken/planner/BandOpinionsActivity.java
  - testing/test-map.json
  - README.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedbandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionproposal.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreview.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewbatch.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedopinionreview.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewpresentation.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewjournal.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewpersistence.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinionreviewstorage.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewsync.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabaseopinionreviewclient.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinioneditingstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasebandopinionclient.md
  - groma/actors/festival-attendee.md
  - groma/flows/review-own-archive-proposals.md
  - >-
    groma/systems/wacken/containers/android-application/components/settingsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandopinionsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/mainactivity.md
  - backlog/docs/doc-2 - Approved-remaining-domain-milestone-implementation.md
  - backlog/docs/doc-3 - Current-rating-requirements-and-release-boundary.md
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/MainActivity.java
  - >-
    application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java
  - groma/flows/archive-and-establish-personal-opinions.md
  - groma/flows/correct-own-archived-assessment.md
  - >-
    groma/systems/wacken/containers/android-application/components/festivalarchivegateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasearchivedratingcorrectiongateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want one review list after a festival and an Accept all shortcut so validation is quick. Existing ratings change only after individual or bulk acceptance; newly initialized missing opinions require no review. Preserve member ownership and avoid a series of dialogs.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 After archive, a review list shows each changed band, current overall rating, proposed rating and source festival/performance context; equal or missing/reset changes are absent.
- [x] #2 A member can accept an individual proposal or keep the current rating, and Accept all applies all currently eligible pending changes without repetitive confirmation dialogs.
- [x] #3 Keeping a current opinion resolves that proposal without changing the performance assessment; dismissed/resolved entries do not reappear on ordinary sync or archive replay.
- [x] #4 Given a stale proposal or concurrent edit, bulk action reports the conflict and retains the newer opinion; partial outcomes are explicit and safe retries do not duplicate decisions.
- [x] #5 Rotation, theme changes, interruption and offline/unavailable writes retain review context without falsely claiming remote success or replaying an action.
- [x] #6 Normal and large-font dark/light screens expose accessible per-row choices, current/proposed values and Accept all; JVM/API tests cover mixed accept/keep, all, cancel and replay; native verification is limited to focused Room/view smokes.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed approved doc-2 implementation and verification. application reviewed snapshot contract; strict wire decoder; JVM journal/codec/sync/presentation state and red/green delayed-Keep control; thin Room/native screen; two focused native adapter smokes; current requirements/source map/inventory/baseline reconciliation. Broader business BDD258 and real candidate/owner acceptance266 remain separate.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Adds explicit Accept, Keep and reviewed-snapshot Accept-all with immutable chunk receipts, per-row conflict outcomes, scoped recovery and read-only refresh.

## Acceptance criteria validation

All 8 acceptance criteria are checked in the canonical Backlog CLI. The original task-specific validation and any limitations are preserved verbatim below. This reconciliation changes note structure only; it checks no additional criterion and records no human acceptance.

## How to test

The approved implementation was fast-forwarded into main from30c1422 to256958b on8December2026. A clean checkout of that merged commit passed domain/application/infrastructure JVM suites, Android JVM debug/release suites, ordinary Cucumber BDD, coverage gates and lintDebug. All23 opt-in real SQL/HTTP BDD examples passed after starting the local Docker engine; the creation gate executed16 HTTP regressions without skips, including Summer Breeze63-band import. Ordinary Android JVM fixture skips remain skips. Groma passed with111components,352owned sources,14flows and92reviewed duplicate groups. Reporting31/31 and harness34/34 controls passed. Reproduce with the README commands and JDK21/installed Android SDK; use disposable SQL fixtures. The clean validation checkout excludes preserved unrelated TASK246 WIP. Prior native evidence remains as recorded below; this audit adds no emulator or human execution.

## TDD / BDD / approval-test evidence

Existing red-to-green and characterization evidence is preserved below. The merge/audit changes no runtime policy and needed no new implementation test. Relevant checks were rerun on merged source256958b. Assertions and exact example inputs remain in the committed tests, including their failure controls; no skipped gate is represented as passing.

## Architecture impact

Architecture-significant change: yes for the original task. Accepted ADR0030 and the explicit bulk-decision contracts in doc-2.
Approval received: owner approved the standard design in this chat; doc-2 records the concrete approved scope. No new design was introduced by this merge audit.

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

Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

Backend checkpoint: complete staged real gate passed V019 legacy/upgrade and current V020/21 SQL plus HTTP policy. Exact upgrade snapshot preserves values/dates/provenance/opinion revisions. New policy controls pass3/5/4, missing initialization/equal/reset omission, accepted-only once prefill, keep/replay, same-value direct revisions, mixed stale/fresh bulk replay, newest archive source, corrected latest proposal, eligible source-A correction while B pending, older A against equal newer B, unknown legacy source protection, owner denial and injected archive/direct/batch receipt rollback. New null-decision control caught silent Keep; fixed strict decision JSON type and verified red→green. Current HTTP controls pass concurrent direct/duplicate archive/duplicate bulk, revision races, per-member denial, derived-source correction, accept-vs-direct and correction-vs-direct races with immutable retries. Old RPC archive/correction mutations return update guidance. No shared backend deployment; Android/Room integration remains pending and tasks253–255 remain In Progress. New migrations use approved FlywayV019–V021; no SDK/dependency upgrade. Supabase changelog/current function docs checked; local SQL verifies invoker public wrappers, no anonymous mutation grants, owner RLS and no direct table writes.

Lower-level continuation: published OpinionReview preparation test observed missing types/factory, then complete application177/177 passed. It retains explicit Accept/Keep choices, validates whole own snapshot before persistence and partitions201 eligible reviewed rows into200+1 without including ineligible rows or later arrivals. Strict authenticated review client test observed missing class; after implementation the complete Android JVM suite passed293tests/16fixture skips (277passed). New4 transport controls cover own context, exact payload/receipts, malformed/oversized values, partial/duplicate/wrong-decision/wrong-operation replies, explicit Keep and Conflict. No emulator runs added for this work. Recovery coordinator contract is now red for missing type before implementation.

JVM journal and presentation checks now cover atomic multi-chunk capture/rollback, exact request reconstruction, durable confirmed receipts before current refresh, local direct-draft interleaving, stale-current revision thresholds, account-switch denial, eligible reviewed snapshots and explicit retry without unseen arrivals. New delayed ordinary-read regression observed a kept proposal resurrecting after dismissal; journal now uses retained APPLIED/KEPT receipts as permanent identity tombstones when publishing cached proposals. This preserves current server reads and pending work while preventing ordinary pull/replay from reintroducing a decided proposal. Whole lower-level suite is rerunning; only two small Room/UI adapter smokes are reserved, with no broad emulator matrix.

Lower-level checkpoint now passes application177 tests, Android JVM308tests with16existing fixture skips (292passed), complete Android smoke-source compilation and lint. Inventory6/6 passes with reviewed source hashes and no gaps. Bulk-review native verification is limited to2 focused adapter smokes in one invocation: actual Room transaction/encoding wiring and one offline real-view Keep/theme/recreation case. No broad emulator policy matrix is run. Existing source/schema pins and approved migration remain unchanged.

Focused native validation passed2/2 with0skips: real Room13 review adapter retained exact request/source context, rolled back injected receipt failure, protected a competing direct draft, required fresh reconciliation, and kept the resolved immutable receipt; offline real-view smoke explicitly kept an opinion at200% font, verified48dp native choice, switched light/dark and recreated while retaining exactly one operation and accepted3. Policy/retry/conflict/account-switch/tombstone combinations remain JVM tests. Full lower-level checkpoint: application177passed, Android292passed16fixture skips, lint and smoke compilation passed; test inventory6/6 passed. No emulator restart or broad native rerun was performed.

Architecture review at product/map commitcd0e093: four new responsibilities (review presentation, pure durable journal with codec/Room adapter, explicit synchronization, authenticated review transport); published review values/use case co-owned by Band Preferences. New review flow and current archive/correction semantics are authored via Groma CLI. Nine changed duplicate identities individually reviewed: native labels, lifecycle wrappers, worker wrappers, column/button primitives, distinct direct/review snapshot sequences, numeric decoding guards, client binding and distinct service constructors. None duplicates rating policy; shared auth/theme remain centralized. Pins and two existing exceptions unchanged; semantic gate rerunning against individually reviewed93-group baseline. README/current requirementsdoc-3 and accepted approvaldoc-2 reconciled throughCLI. Business requirement impact: replace specified unconditional-promotion clauses with approved independent roles, initialize/propose/review and provenance/retry protection; unrelated/historical scope preserved. Diagram impact: source ownership/collaborations and14flows current. ADR impact: accepted ADR0030/decision-2/doc-2 implemented; no new schema/wire decision beyond approved design. Scope remains isolated implementation, not shared deployment or release acceptance.

Owner steering6 December2026: “move testing to lower levels and keep emulator tests to a minimum”. Acceptance6 verification wording is reconciled throughCLI: product accessibility and all behavior cases are unchanged; mixed/Accept-all/cancel/replay checks use JVM/API, with only focused Room/view native smokes. This replaces the earlier BDD/native-matrix wording rather than claiming unrun device combinations. Broader BDD258 remains a separate dependent task.

Final product/map checkpointcd0e093: application177/177, domain69/69, infrastructure33/33; Android JVM292passed16existing fixture-dependent skips; BDD26executed5excluded; lint passed. Review-only native2/2 focused Room/UI smokes passed0skips, supplementing earlier19/19 opinion/editor/real-upgrade/correction-protection tests. The earlier one renderer startup timeout remains recorded and was not hidden or rerun into a broad matrix. Inventory6/6 and diff whitespace checks pass. Clean-checkout pinned Groma gate passes110components348owned sources14flows93individually reviewedduplicate groups, both scans0created; pins and two existing exceptions unchanged. Backend staged SQL/HTTP/concurrency/rollback policy gate previously passed at512fcc5; backend SQL has not changed since. No shared deployment, human candidate execution or release acceptance claimed.

Acceptance1–6: one own virtualized list keeps actual accepted, local draft, proposed/performance and source context distinct. Explicit Accept/Keep/Accept-all capture eligible reviewed rows before send, partition at200 and exclude unseen arrivals. Every complete own receipt is validated by exact operation/row/order/decision/revision; partial/conflicting outcomes remain explicit. Confirmed chunks are skipped on retry, receipts persist before fresh reads, direct drafts and current revision thresholds defer dismissal, and durable accepted/kept tombstones prevent delayed-pull resurrection. Constructor, refresh, Back, theme and recreation send no decisions. Native200-percent/light-dark/recreation and48dp smoke passed; policy combinations use JVM/API as the owner directed.
Architecture impact: accepted ADR0030 fixed public review preparation plus pure transactional journal, thin Room adapter, explicit sync and strict transport. README impact: workflow, exact retry, no automatic resend and lower-level-first checks documented. Business requirements impact: CLI doc-3 current independent roles/review/release boundary. Diagram impact:4new responsibilities, public values co-owned by preferences and new own-review flow, all curated throughCLI. ADR impact: accepted0030/decision-2 implemented; lower-level journal factoring changes no schema/wire decision. Schema/wire impact: approved Room13 JSON context/receipts and model2 maximum200.
Manual reproduction (not a human result): on an isolated model2 fixture, open Review overall opinions, accept/keep individual differences, then Accept all reviewed; inspect per-row outcomes including stale conflict. Interrupt connectivity and explicitly Retry retained review; original UUID/payload/context remain. Refresh/Back/theme/recreation send no decisions. Reconcile a competing direct draft, refresh actual current state, then explicitly close outcomes; unseen proposals become available for the next review.
Finalized plan: application reviewed snapshot contract; strict wire decoder; JVM journal/codec/sync/presentation state and red/green delayed-Keep control; thin Room/native screen; two focused native adapter smokes; current requirements/source map/inventory/baseline reconciliation. Broader business BDD258 and real candidate/owner acceptance266 remain separate.
<!-- SECTION:NOTES:END -->
