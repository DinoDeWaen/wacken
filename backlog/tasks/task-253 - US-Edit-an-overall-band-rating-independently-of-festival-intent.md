---
id: TASK-253
title: 'US: Edit an overall band rating independently of festival intent'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 09:46'
labels:
  - ratings
  - band-preferences
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-248
references:
  - doc-2
  - storedbandopinions
  - doc-3
modified_files:
  - >-
    groma/systems/wacken/containers/android-application/components/storedbandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedopinionediting.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionediting.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinioneditingstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/pendingopinionoperation.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandopinionsnapshot.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinioneditingstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomcanonicalbandreference.md
  - >-
    groma/systems/wacken/containers/android-application/components/roompendingopinionoperation.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomcachedopinionproposal.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinionreviewbatch.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopiniondao.md
  - app/src/main/java/be/wacken/planner/BandOpinionsActivity.java
  - app/src/main/java/be/wacken/planner/OpinionServices.java
  - >-
    groma/systems/wacken/containers/android-application/components/opinionsync.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionsyncstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandopinionsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasebandopinionclient.md
  - README.md
  - testing/test-map.json
  - >-
    groma/systems/wacken/containers/android-application/components/roompersonalbandratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomfestivalafterratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/settingsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/apprepositories.md
  - app/src/main/java/be/wacken/planner/BandDetailActivity.java
  - app/src/test/java/be/wacken/planner/WackenDatabaseFestivalMigrationTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/ArchivedRatingCorrectionCacheAndroidTest.java
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/RoomArchivedRatingCorrectionCache.java
  - app/src/main/java/be/wacken/planner/SettingsActivity.java
  - >-
    app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java
  - app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java
  - app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java
  - app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRating.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java
  - app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java
  - app/src/test/java/be/wacken/planner/ArchivedRatingCorrectionGatewayTest.java
  - app/src/test/java/be/wacken/planner/SupabaseFestivalArchiveGatewayTest.java
  - app/src/test/java/be/wacken/planner/SupabaseRatingStateClientTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java
  - >-
    groma/systems/wacken/containers/android-application/components/banddetailactivity.md
  - app/src/androidTest/java/be/wacken/planner/BandOpinionsAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/persistence/BandOpinionDatabaseTest.java
  - app/src/main/java/be/wacken/planner/OpinionSync.java
  - app/src/main/java/be/wacken/planner/OpinionSyncStore.java
  - app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomCachedOpinionProposal.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomCanonicalBandReference.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionReviewBatch.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomPendingOpinionOperation.java
  - app/src/test/java/be/wacken/planner/OpinionSyncTest.java
  - app/src/test/java/be/wacken/planner/SupabaseBandOpinionClientTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinionSnapshot.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditing.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/PendingOpinionOperation.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java
  - >-
    application/src/test/java/be/wacken/planner/application/OpinionEditingTest.java
  - >-
    groma/systems/wacken/containers/android-application/components/wackendatabase.md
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

Android/Room concrete continuation under approved doc-2: add preferences.api.OpinionEditing/OpinionEditingStore plus BandOpinionSnapshot and PendingOpinionOperation values; StoredOpinionEditing validates own actor/known canonical band and1–5, and delegates one atomic local enqueue to the store. App transport owns immutable RPC request/reply decoding, not opinion rules.
Room12→13: typed nullable source fields/revision/canonicalId on accepted personal cache; canonical_band_references; pending_opinion_operations ordered by autoincrement sequence with unique operation UUID, member/canonicalID/name/value/time, nullable expected revision and predecessor, attempted flag, PENDING/ACKNOWLEDGED/CONFLICT/RESOLVED state, applied revision. Cache proposals and durable attempted batches separately by member. Freeze expected revision/request before first send. Never mutate attempted requests. A successor waits for predecessor confirmation, binds its returned revision atomically, and cannot be cleared by a late old acknowledgement. Unattempted latest edits may coalesce. Confirmed receipt is not a current snapshot: keep acknowledged overlay labelled awaiting refresh until authoritative current revision is at least the applied revision. Pending/conflicting newer work survives every pull.
Capture the exact existing generated Room12 schema as a native upgrade fixture before changing entities. Open a file seeded with accepted/provenance, pending after/planning/history, lineup and lock rows through actual Room12→13 migration/validation; assert preservation. Native queue tests cover pull protection, uncertain replay, successor binding, coalescing, late acknowledgement, transaction failure and account switch. Catalog references cache actual server IDs; legacy unmapped names require refresh, never derive IDs locally.
Wire member-bound controller/client/store into AppRepositories and v2 rating snapshots, archive/correction endpoints after model capability2. Direct sync may retry persisted direct operations; review decisions never auto-send on recreation/network return. Add festival-independent Band opinions and Opinion review screens with accessible1–5/source/Pending/Conflict state, explicit conflict reconciliation, per-row Accept/Keep/Accept all and persisted uncertain batch retry. Existing detail sections link/show independent values. Run native light/dark/large-font/recreation/offline/migration, real API, JVM/BDD/lint and exact-source map/inventory checks. Shared deploy/release acceptance remain separate.

Queue implementation details: OpinionEditing.State exposes accepted, latest pending/acknowledged overlay and a separate blocking conflict so a waiting successor cannot hide its predecessor conflict. RoomOpinionEditingStore implements the published store, dynamically validates current authenticated member on every read/write/send/pull, caches real catalog IDs, and never derives an ID. PendingOpinionOperation holds stable operation UUID, member/canonical ID/name/value/time, expected revision optional, predecessor optional, attempted flag, state and applied revision optional. nextToSend atomically freezes attempted before network; it retries the exact same request and blocks only successors of a pending/conflicting band, not unrelated bands. Acknowledgement binds unattempted successors to the predecessor applied revision atomically and never clears newer work. ACKNOWLEDGED overlays remain labelled awaiting current refresh until a real pull revision>=applied revision; receipt values are never treated as current snapshots. Preserve resolved attempted rows for direct-operation history.
Use current server value conflict resolution only after a fresh read: explicit Keep my rating creates a new UUID/revision-bound action using the latest retained local value; Use server value resolves drafts without deleting the accepted opinion. Logout/account switch hides old review/private cache and never sends its queue; reauthentication restores its work. Attempted review batch requests plus original reviewed row context are durable member-scoped records; no auto resend on launch/connectivity. If a local pending edit appears during a review request, retain the confirmed receipt/context and pending draft rather than publishing a competing local success; reconcile/fetch before dismissing.
Frozen native schema fixture app/src/androidTest/assets/migrations/v12-schema.sql is captured from the actual generated Room12 schema before entity changes. Native tests must open it through Room13 with MIGRATION_12_13 so Room validates every unchanged table/index as well as migrated source/pending data.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Concrete implementation design prepared in backlog/docs/domain-release-remaining-design.md with proposed ADR0029 (manual-choice seam) and ADR0030 (opinion/proposal persistence). Builder review reconciled migration activation safety, unknown legacy source ordering, replay receipts, member-scoped offline recovery and preserved CSV versions. Approval pending; no implementation or shared deployment claimed. The accepted ADR0027 reserved these concrete contracts for approval. Existing task acceptance criteria remain unchanged.

Owner approved standard concrete design on5 December2026. Authoritative approval/specification is Backlog doc-2, recorded using CLI, with decision-1 (ADR0029) and decision-2 (ADR0030). Implement the approved contracts without asking again; no shared deployment or final release acceptance is implied.

TASK253 red/green progress: added OpinionSource domain contracts before implementation (red missing type/direct factory). Typed source now represents DIRECT without any invented festival/event and retains legacy constructor values/dates. Domain/application/Android units initially green after that addition. Added combined-read direct-source regression (red falsely labeled deleted festival), then fixed source-deletion check and Direct opinion label. Added real SQL upgrade/owner-read/capability contract before migration (red missing source_kind). V019 is additive, retains legacy values/dates, defines typed source/revision/immutable receipts and gated setter; no new authenticated mutations granted. Existing approved FlywayV019–V021 naming is used rather than introducing a second Supabase CLI migration system. Shared deployment not performed. Full task remains In Progress until end-to-end editing and complete v2 activation/persistence/native evidence exist.

V019 real upgrade/own-read/disabled-write checks passed. Transaction-only direct mutation fixture passed independence3/5/4, same-value revision increment, immutable replay, stale conflict, changed operation rejection, separate member values, outsider denial and injected receipt failure rollback; fixture activation rolled back and did not deploy. V020 archive contract observed red missing RPC, then red permission denied before V021 grants, proving staged activation guard. New review SQL fixture covers keep/replay, corrected latest proposals, accepted-only once creation prefill, mixed stale/fresh bulk replay, direct protection and eligible source-A correction while newer B remains pending. Implementation remains in progress pending full new-policy gate, HTTP/concurrency/rollback controls and Android/Room integration. Ruling: preserve existing archived correction scope when no opinion exists (do not invent an opinion outside archive/direct edit); eligible corrections still update exact unchanged derived sources and reconcile actually pending newer proposals, never resurrect kept/equal older revisions.

Backend checkpoint: complete staged real gate passed V019 legacy/upgrade and current V020/21 SQL plus HTTP policy. Exact upgrade snapshot preserves values/dates/provenance/opinion revisions. New policy controls pass3/5/4, missing initialization/equal/reset omission, accepted-only once prefill, keep/replay, same-value direct revisions, mixed stale/fresh bulk replay, newest archive source, corrected latest proposal, eligible source-A correction while B pending, older A against equal newer B, unknown legacy source protection, owner denial and injected archive/direct/batch receipt rollback. New null-decision control caught silent Keep; fixed strict decision JSON type and verified red→green. Current HTTP controls pass concurrent direct/duplicate archive/duplicate bulk, revision races, per-member denial, derived-source correction, accept-vs-direct and correction-vs-direct races with immutable retries. Old RPC archive/correction mutations return update guidance. No shared backend deployment; Android/Room integration remains pending and tasks253–255 remain In Progress. New migrations use approved FlywayV019–V021; no SDK/dependency upgrade. Supabase changelog/current function docs checked; local SQL verifies invoker public wrappers, no anonymous mutation grants, owner RLS and no direct table writes.

Checkpoint512fcc5 verified staged backend and typed provenance. Pinned clean-checkout Groma gate passed101components320sources13flows84reviewedduplicates, with zero component creation over two scans, no new duplicate IDs/pins/exceptions; only existing opinion responsibility gains the typed source. JVM/BDD/Android unit/lint checkpoint passed (application171/domain69/infrastructure33, Android262passed16fixture skips, BDD26executed5excluded). Room12 schema fixture captured before entity changes (20 exact generated statements, SHA2563a46fdfaeb123a8e6298f090c08cb9a394d4f7cb24d9956be68070479f017266).
Next TDD: application edit contract failed for missing types/factory, then the new preferences API/store seam passed174 application tests. Native queue/real-upgrade contract separately failed compile for missing Room store, migration and typed columns. Implementing Room13 schema/queue now; do not treat native red or pending integration as completed acceptance. Backlog plans/notes/status are maintained viaCLI.

Room13/API progress:174 application tests pass. Initial native4/4 passed, including an actual file created from the frozen Room12 schema opened/migrated/validated by Room13; accepted provenance, pending planning/after/history, lineup, locks, aliases and legacy rows survived. Queue tests confirm uncertain request reuse, predecessor/successor revision binding, coalescing, late old acknowledgement, receipt-vs-current separation and account-switch protection. Added further controls for stale accepted pulls, canonical-ID collisions, cross-member snapshots, conflict successor isolation and injected acknowledgement/binding rollback. Ruling: no overall deletion is introduced, so an absent/older remote snapshot must not erase a newer accepted cache entry; use monotonic own canonical-ID upserts rather than clearing accepted opinions. Pending and history remain separate. Implementing this failure control before UI/transport integration; acceptance remains incomplete.

6 December continuation: native8/8 passed after a new stale-pull control observed accepted5 incorrectly replaced by older3. Fixed monotonic canonical-ID upserts, preservation of absent accepted rows (overall deletion is outside scope), and rejection of name/ID collisions. Native tests additionally pass conflict isolation/reconciliation, injected predecessor-ack/successor-binding rollback, own snapshot scope and actual Room12→13 validation. New compatibility-bridge native regression observed typed DIRECT incorrectly reconstructed as an empty LEGACY source; bridge now maps typed source/revision and preserves newer cache entries. Authenticated opinion-client tests observed missing class (red), then passed; strengthened malformed-body controls caught a narrowing conversion wrapping oversized ratings into valid3, fixed Math.toIntExact and verified. Current-rating v2 bridge observed red legacy GET, then wired typed v2 reads with read-only legacy fallback when capability RPC is absent. New native/client bridge final reruns in progress; no Android action/UI acceptance is claimed yet.

Room13 checkpoint: all10 real native database tests passed, including frozen Room12 upgrade/schema validation, preserved old work, immutable retries/successor revision binding, member isolation, direct-source compatibility, monotonic accepted snapshots, conflict reconciliation and whole-refresh rollback. Client/sync targeted21 JVM tests passed. Native standalone opinion editor is now under test; it constructs no festival repository and creates no default festival. No task completion or shared deployment claimed.

Native editor evidence:2/2 real emulator tests pass. With all festivals archived, an own overall3→2 edit remains pending offline while festival intent5 and performance4 stay unchanged and no active festival is created. At2x font, light/dark changes and Activity recreation preserve the same operation UUID and exactly one queued action. Refresh/sync remain explicit; recreation sends nothing.

Integration controls observed red then green: global pending summary omitted independent drafts (expected4/actual3), and an in-flight archived correction could publish while a direct draft existed. Fixed global pending accounting and transactional pre-send/post-response target-band guards; combined native7/7 passed. Account-switch recreation regression observed red; saved editor state is now tied to its original member, and native4/4 passed. Detail-to-editor link was tested missing before implementation; full19-test native checkpoint is running. Full suite exposed obsolete source-text version12 assertion: removed that fixed-version change detector, retained honestly named legacy migration declaration guards, and rely on real Room12→13 file/schema validation. Complete verification and source/map reconciliation remain in progress.

Checkpoint4dcf970: application174/domain69/infrastructure33 passed; Android273passed16fixture-dependent skips; BDD26executed5excluded; lint passed; native19/19 combined opinion/editor/real-upgrade/correction-protection tests passed. Clean-checkout Groma gate passed106components336sources13flows85individually reviewedduplicate groups, both scans0created; pins and two existing exceptions unchanged. Five changed groups reviewed: native label construction, unrelated dependency constructors, distinct current-assessment/history mappers, context-specific strict JSON fields and shared authenticated-client constructor delegation. Later2case assembly rerun: account switch passed; global pending case timed out45s during startup, captured main thread in Android HardwareRenderer.nSetStopped/ViewRootImpl.draw, no app network/DB frame. Emulator restart declined, no restart performed. Owner then directed lower-level verification and minimal emulator runs; preserve failed attempt and existing19pass evidence, use JVM checks for continued logic work rather than repeated emulator timing runs.
<!-- SECTION:NOTES:END -->
