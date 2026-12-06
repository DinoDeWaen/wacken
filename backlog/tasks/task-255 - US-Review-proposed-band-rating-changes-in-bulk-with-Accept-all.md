---
id: TASK-255
title: 'US: Review proposed band rating changes in bulk with Accept all'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 09:47'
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

Android review continuation: publish preferences.api.OpinionReview with explicit per-row Accept/Keep and Accept-all preparation from an immutable reviewed snapshot. Application policy retains complete own eligible selections, rejects foreign/duplicate/ineligible individual choices and partitions Accept all into stable batches of at most200; it never sends on view/recreation. Room port atomically retains batch UUID/request/original proposal context before send, checks live member and competing local drafts, and refuses a new review while retained work needs recovery. Transport validates every result against exact original choices; confirmed receipts persist separately from current snapshots. Explicit processing may send successive captured chunks, halts on uncertainty, and never includes unseen arrivals. Retry uses identical stored requests. Confirmed outcomes stay visible until explicit dismissal; pending direct work prevents competing local publication.

Owner steering6 December: move verification to lower levels and minimize emulator use. Cover review policy, exact request/receipt validation, retained-batch state machine, retry/conflict/account-switch and lifecycle presentation-state logic in JVM tests. Existing Room13 actual-upgrade/native19-case evidence remains available; reserve any additional emulator execution for a single focused persistence/UI smoke when the complete review flow is ready. Do not repeat renderer timing runs or increase their timeout to mask the issue.

Implementation ruling for owner-requested lower-level testing: factor durable review journal policy into a pure Java component over a transactional storage port. Exercise atomic capture, actor checks, immutable attempts/receipts, current-read revision thresholds, pending-direct interleaving and explicit dismissal on JVM; Room maps existing13 tables/queries and supplies real transactions. This changes no approved schema or wire contract, and avoids making policy tests depend on emulator timing. One focused real Room smoke can validate adapter wiring after the full flow is integrated.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

Backend checkpoint: complete staged real gate passed V019 legacy/upgrade and current V020/21 SQL plus HTTP policy. Exact upgrade snapshot preserves values/dates/provenance/opinion revisions. New policy controls pass3/5/4, missing initialization/equal/reset omission, accepted-only once prefill, keep/replay, same-value direct revisions, mixed stale/fresh bulk replay, newest archive source, corrected latest proposal, eligible source-A correction while B pending, older A against equal newer B, unknown legacy source protection, owner denial and injected archive/direct/batch receipt rollback. New null-decision control caught silent Keep; fixed strict decision JSON type and verified red→green. Current HTTP controls pass concurrent direct/duplicate archive/duplicate bulk, revision races, per-member denial, derived-source correction, accept-vs-direct and correction-vs-direct races with immutable retries. Old RPC archive/correction mutations return update guidance. No shared backend deployment; Android/Room integration remains pending and tasks253–255 remain In Progress. New migrations use approved FlywayV019–V021; no SDK/dependency upgrade. Supabase changelog/current function docs checked; local SQL verifies invoker public wrappers, no anonymous mutation grants, owner RLS and no direct table writes.

Lower-level continuation: published OpinionReview preparation test observed missing types/factory, then complete application177/177 passed. It retains explicit Accept/Keep choices, validates whole own snapshot before persistence and partitions201 eligible reviewed rows into200+1 without including ineligible rows or later arrivals. Strict authenticated review client test observed missing class; after implementation the complete Android JVM suite passed293tests/16fixture skips (277passed). New4 transport controls cover own context, exact payload/receipts, malformed/oversized values, partial/duplicate/wrong-decision/wrong-operation replies, explicit Keep and Conflict. No emulator runs added for this work. Recovery coordinator contract is now red for missing type before implementation.

JVM journal and presentation checks now cover atomic multi-chunk capture/rollback, exact request reconstruction, durable confirmed receipts before current refresh, local direct-draft interleaving, stale-current revision thresholds, account-switch denial, eligible reviewed snapshots and explicit retry without unseen arrivals. New delayed ordinary-read regression observed a kept proposal resurrecting after dismissal; journal now uses retained APPLIED/KEPT receipts as permanent identity tombstones when publishing cached proposals. This preserves current server reads and pending work while preventing ordinary pull/replay from reintroducing a decided proposal. Whole lower-level suite is rerunning; only two small Room/UI adapter smokes are reserved, with no broad emulator matrix.

Lower-level checkpoint now passes application177 tests, Android JVM308tests with16existing fixture skips (292passed), complete Android smoke-source compilation and lint. Inventory6/6 passes with reviewed source hashes and no gaps. Bulk-review native verification is limited to2 focused adapter smokes in one invocation: actual Room transaction/encoding wiring and one offline real-view Keep/theme/recreation case. No broad emulator policy matrix is run. Existing source/schema pins and approved migration remain unchanged.

Focused native validation passed2/2 with0skips: real Room13 review adapter retained exact request/source context, rolled back injected receipt failure, protected a competing direct draft, required fresh reconciliation, and kept the resolved immutable receipt; offline real-view smoke explicitly kept an opinion at200% font, verified48dp native choice, switched light/dark and recreated while retaining exactly one operation and accepted3. Policy/retry/conflict/account-switch/tombstone combinations remain JVM tests. Full lower-level checkpoint: application177passed, Android292passed16fixture skips, lint and smoke compilation passed; test inventory6/6 passed. No emulator restart or broad native rerun was performed.
<!-- SECTION:NOTES:END -->
