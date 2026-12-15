---
id: doc-2
title: Approved remaining domain milestone implementation
type: specification
created_date: '2026-12-05 21:57'
updated_date: '2026-12-06 09:46'
---
# Remaining domain milestone: concrete implementation design

TASK-252–256,258–260,266 · 5 December 2026 · **Standard implementation approved by owner**

## Intent and approach

Finish the accepted standard design in ADR0027 inside the existing Java modules,
Android app, Supabase database and Room cache. Overall taste, festival intent and
performance quality remain independent. No new framework/service or automatic
identity merge is added. TASK250/251 are complete; this document scopes the
remaining concrete boundary, API and additive persistence changes which ADR0027
explicitly reserved for approval.

Approaches considered: retaining unconditional archive promotion cannot satisfy
3/5/4 independence; splitting services/databases adds distributed transactions.
The already selected standard approach uses narrow application capabilities and
existing atomic server/cache transactions. The concrete choices below are the
builder's recommendation, not a claim of prior owner approval.

## TASK252: manual choices in Group Planning

Add `planning.api.ManualScheduleChoices`, implemented in
`planning.internal.ManualScheduleChoiceState`, constructed through
`assembly.ContextServices.manualChoices(festivalId, existingLocks)`. The interface
is bound to one festival and exposes select/clear, visible choice, alternatives
and a defensive lock-map snapshot. Mutating operations receive festivalId and
reject a different scope. A selected candidate must match the generated candidate
or a listed alternative by the existing persisted key. Rejected selection cannot
change a lock. Stale persisted keys fall back to generated selection.

Keep `ScheduleManualSelections` as the Android presenter/delegate. It owns LOCKED
CHOICE / GENERATED CHOICE labels and conversion to display candidates; application
code returns structural selected/generated/alternative facts. Conflict keys stay
sorted candidate keys joined with `||`; candidate keys remain
`band|stage|start|end`. Rating changes do not change these keys. Existing
festival/group-bound Room and Supabase stores, pending clears and writes remain
unchanged. Scheduling continues to consume only festival planning intent. ADR0029
will record this application seam; source ownership and compiled boundary checks
will follow it. No schema/wire change is part of TASK252.

## TASK253–255: opinion and review persistence

Use existing `personal_band_ratings` as the accepted opinion authority, keyed by
member UUID and canonical text band ID. Add source_kind (LEGACY, DIRECT, ARCHIVE),
revision bigint and source_assessment_revision. Preserve existing values, dates
and source snapshots. Existing rows are LEGACY; unambiguous exact-source legacy
rows retain correction eligibility. Direct rows have no festival source; allow
source festival/name/event columns to be null where appropriate rather than
inventing a festival. Direct operation identity is retained separately.

Add append-only `band_opinion_operations` for direct edit and review receipts,
including authenticated owner, operation UUID, immutable request and response.
Add `band_opinion_proposals` with proposal UUID, owner, canonical band ID,
source festival/name/assessment operation, assessment revision, archive order,
expected opinion revision/value, proposed value, status and decision context.
Statuses are PENDING, ACCEPTED, KEPT, SUPERSEDED, CONFLICT. Keep resolved rows;
a partial unique index allows at most one PENDING proposal per owner/band.
Add `band_opinion_source_heads` keyed by owner/band, recording the latest
committed eligible archive source/order independently of accepted opinion source.
This prevents an old correction becoming newer merely because it ran later.

Archive operation rows gain an authoritative increasing order. Backfill existing
archive order deterministically by archived_at and operation UUID solely for
source precedence; do not replay archives or manufacture historical proposals.
New orders come from one database sequence initialized above the maximum
backfilled order; lifecycle serialization is retained. Seed each source head
from the latest provably confirmed positive archived assessment with an archive
receipt, even where its value equals the accepted opinion and no proposal exists.
Never infer confirmation from a recovered requires_review row or latest client
timestamp. Legacy correction eligibility requires an unchanged accepted value,
matching source event/assessment operation and revision, confirmed assessment,
and a provable source-order relationship. Preserve receipt-less or ambiguous
legacy provenance/order certainty as UNKNOWN (source_kind remains LEGACY),
with no invented confirmation/order; conservatively
block historical correction from overwriting that opinion or introducing a
candidate ahead of an unknown head. A new committed positive archive establishes
a known head. Test older A corrections against known newer B whose equal value
created no proposal, and against unknown legacy sources.
The opinion revision increments for every committed edit, including the same
numeric value. Missing opinion has expected revision -1. Assessment revisions
retain V017's existing bigint mechanism. All shared mutation paths take the same
owner/band advisory locks in stable sorted order after existing lifecycle locks;
recheck state under lock. Bulk never takes these locks in client row order.

### Exact new authenticated RPC contracts

All public functions are SECURITY INVOKER wrappers over narrowly granted private
implementations with empty search_path. Actor comes only from auth.uid(); require
membership in the existing group. No caller-supplied owner or service-role key.
RLS SELECT is owner-only for opinions/proposals/receipts; authenticated clients
cannot write these tables directly.

- `read_band_opinions_v2()` returns own canonical IDs, accepted value, revision,
  typed source and original/establishment dates. No fabricated provenance.
- `set_band_opinion_v2(p_operation_id uuid,p_band_id text,p_rating integer,
  p_expected_revision bigint,p_recorded_at timestamptz)` accepts1–5 only. Matching
  replay returns the saved outcome; changed payload for an operation is rejected.
  Revision conflict returns a typed conflict and retains the newer accepted value.
- `archive_festival_v2(p_festival_id text)` retains the existing archive identity
  and response festival fields; adds initialization/proposal counts. The status,
  final assessment validation, opinion effects and receipt commit atomically.
- `list_band_opinion_proposals_v2()` returns the authenticated member's actionable
  rows sorted archive order descending, canonical name and ID, with both values,
  source context and the exact reviewed revisions.
- `decide_band_opinion_proposals_v2(p_operation_id uuid,p_items jsonb)` receives a
  nonempty reviewed list of proposal IDs, expected opinion/assessment revisions
  and ACCEPT/KEEP decisions. Each eligible row has one explicit APPLIED/KEPT/
  CONFLICT result. No unseen proposal is included. Whole-call auth/transport/
  database failure reports no unconfirmed success. One durable batch receipt
  makes exact interrupted retries deterministic; duplicate IDs or malformed
  requests are rejected before effects. Bound batches to200 rows; a larger list
  uses explicit visible chunks with separate receipts/outcomes.
- `review_archived_rating_v2(...)` and `correct_archived_rating_v2(...)` preserve
  V017's existing arguments, audit, original dates and replay semantics while
  returning/reconciling affected opinion/proposal revisions.

Separate additive Flyway migrations: V019 direct opinions/revisions/receipts;
V020 proposals/source order/new archive/correction policy; V021 batch decisions.
Migrations run on copies of current data before any shared deployment. V019
creates state/functions but grants no new mutation capability; V020 replaces or
disables every legacy opinion writer and installs uniform revision increments;
V021 alone grants the complete v2 write capability after all policy functions are
present. No direct edit may be enabled while unconditional V016/V017 writers
remain live. A `rating_model_capabilities_v2()` read reports model version2 only
after that final activation. The new app gates direct edits, archive and review
on this capability and never silently falls back. Run explicit V019-only and
V019→V020→V021 transition tests, including denied direct writes and disabled old
archive/correction paths. There is no destructive data cleanup or canonical ID
replacement.

### Response and receipt semantics

Mutation envelopes contain operation_id, confirmed, status and immutable results.
Direct edit returns APPLIED with applied_revision or CONFLICT with conflict_reason,
expected_revision and observed_opinion (value/revision/source observed while
locked). Batch rows contain proposal_id, decision, APPLIED/KEPT/CONFLICT,
conflict_reason and applied_revision when relevant. Observed values in receipts
are historical response context, never a current snapshot: always refresh v2
reads before publishing a reconciled view. Exact replay returns the original
receipt, including original archive counts, without recomputing effects. A
pre-migration archive receipt returns legacy_receipt=true and null effect counts;
it cannot claim that an initialization/proposal happened during migration.

### Atomic outcome rules (ADR0027 remains authoritative)

Archive overall3/intent5/assessment4 preserves3/5/4 and proposes4. Missing opinion
plus confirmed positive assessment initializes; equal produces no proposal;
missing/reset assessment does not erase an unrelated candidate. A newer positive
archive supersedes the previous candidate, including resolution when equal.
Creation seeds only accepted opinions once; review never refreshes existing intent.

Direct edit changes only own accepted opinion and marks prior proposal stale.
Accept/Keep compare owner, proposal identity/status, source assessment revision
and opinion revision. Keep resolves exactly the displayed proposal. Stale rows
return conflict; another fresh row in the same batch may succeed explicitly.

Correction updates an accepted derived opinion only while its exact source and
revision still qualify, preserving original establishment order. Direct/newer
opinions are protected. Latest-source assessment correction may produce a fresh
proposal; an older source cannot displace a newer one. If an eligible correction
to accepted source A changes the opinion while source B is pending, reconcile B
under the new revision, resolve if equal, otherwise replace its reviewed row
without changing B's archive order. Old displayed revisions conflict.

### Offline Room and application contracts

Room12→13 recreates only personal_band_ratings when needed to allow nullable typed
provenance, copies every old row and adds revision/source fields. Add separate
pending_opinion_operations, cached_opinion_proposals and canonical_band_references
tables. The latter caches real catalog IDs alongside names during catalog sync;
never derive an ID from a name. A direct offline opinion operation retains its
verified canonical ID. Legacy cached bands without a verified reference remain
readable but need one catalog refresh before a direct edit can be submitted.
This additive opinion/catalog cache does not migrate the remaining festival/name
keys inventoried by TASK251. Existing after,
planning, history, lineup and schedule tables/keys remain intact. Migration tests
seed all old tables plus pending operations and verify every old value survives.
No fallbackToDestructiveMigration is added.

Add preferences API capabilities for own opinion read/set and proposal list/decide;
implement rules/results under preferences/internal. Fixed assembly composes
ports; adapters handle authoritative transactions and atomic acknowledgement.
Use an explicit typed OpinionSource rather than fake IDs in PersonalBandRating.
Existing compatible constructors/read adapters remain for derived legacy rows.

A local direct edit is immediately visible as Pending, with operation UUID,
expected revision and value persisted transactionally. Pull must not replace it.
Unattempted edits may coalesce; once an operation has been attempted its request
is immutable and must be reconciled/replayed before a successor sends. A successor
references its predecessor locally and freezes the confirmed expected revision
before its first send. Conflicts remain visible until the member reloads and
explicitly chooses which value to submit. Exact-operation acknowledgement cannot
clear a newer local edit. No silent overwrite or automatic conflict retry.

Review decisions require confirmed remote writes. Preserve reviewed rows,
selection, scroll/filter and attempted batch UUID/request across recreation or
interruption. Do not automatically send on activity creation or connectivity
return. An explicit Retry reuses the immutable attempted batch; editing a batch
requires resolving its uncertain receipt first. Unavailable writes leave context
visible and do not dismiss rows or claim success. A pending local direct edit
blocks accepting a competing proposal for that band until reconciled. Attempted
review batches are durable member-scoped Room records, not only activity state.
Pending operations, proposals, filters and attempted batches all include the
authenticated member key. Logout/account switch never sends another member's
queue or displays their cached review; it retains their queue for explicit
recovery after that member signs in again. Refresh auth before sending a retry.

### Old-client compatibility and rollout

Deploy server compatibility before distributing the new APK, only after explicit
owner authorization. Old create/save-after RPCs remain valid; server creation
reads the current accepted value. Existing history/assessment data stay readable.
Old archive/correction RPCs are replaced with actionable Update the app exceptions
once V020 is enabled, so old clients cannot bypass review or claim promotion.
New app uses v2 endpoints. Until V021 capability activation, new opinion/review features show Update backend
rather than falling back to unconditional archive.

Old GET personal_band_ratings can still read legacy/derived rows. A direct row's
nullable provenance cannot be parsed by an old app; that app keeps its cache on
snapshot failure. This is an explicit compatibility limitation, not a synthesized
festival source. The new app uses read_band_opinions_v2 and typed sources. Test
this failure boundary and include update guidance in distribution notes. Rollback
means disabling new writes and preserving the review-safe authority. It must
never restore V016 unconditional promotion or V017's broader correction path.
Never delete
new accepted values or decision history; downgrade to an APK that cannot display
direct opinions is unsupported after such edits exist.

## Android flow and export decisions

Add a festival-independent Band opinions entry from Settings, backed by cached
catalog search/list/detail. Show own overall1–5, source and Pending/Conflict state;
editing requires no selected festival. Existing band detail shows Overall band
rating, Festival intent and Performance assessment as separate sections.

Add one Opinion review screen reached after archive and from Settings, showing
only own pending differences. Rows show canonical band, current/proposed values,
source festival/assessment and accessible Accept/Keep buttons. Accept all uses the
currently reviewed snapshot; no per-band modal confirmation. A normal Back action
cancels navigation without sending. New arrivals require explicit refresh.
Use existing native controls/themes; test light/dark and large-font scrolling.

TASK256 retains both existing CSV contracts, including lifecycle schema2's exact
22-column header. Add an explicitly labelled Ratings with proposals (v3) export.
Its header is the existing22 columns in their current order followed by
canonical_band_id,source_kind,opinion_revision,assessment_revision,proposal_id,
proposed_rating,proposal_status,sync_status. schema_version is3. Row kinds are
OVERALL_BAND, FESTIVAL_INTENT, PERFORMANCE_ASSESSMENT, PROPOSED_OPINION,
OPINION_EVENT, HISTORY_AFTER and existing CORRECTION_PLANNING/CORRECTION_AFTER.
Current overall rating uses rating; only a proposal row uses proposed_rating and
proposal_status. Direct opinion events include operation/time/source_kind DIRECT
and empty festival fields. Unknown/not-applicable dates, IDs and revisions are
blank, never fake festival/event/date values. Export own cached accepted/pending
opinions, direct events, proposals, assessment history and corrections; recheck
owner for every row. Proposals never appear as accepted. Original timestamps and
correction audit remain intact. Existing format/header tests remain pinned.

## Execution, checks and release boundary

After approval, execute separate reviewable plans: TASK252; TASK253; TASK254;
TASK255/256; BDD258–260; then TASK266. Use red/green controls, small commits and
independent review. Update README/business requirements, accepted ADR0029/0030,
Groma ownership and test inventory against final sources, not proposed structure.

Required checks include3/5/4 independence, metadata identity, first initialization,
newer archive ordering, same-value direct revision, source-aware correction,
concurrent direct/archive/accept races, mixed bulk outcomes, duplicate/replayed
requests, owner denial, injected rollback, Room12→13 preservation and pending
successor safety. Execute real disposable PostgreSQL/RLS/PostgREST, existing
Summer Breeze creation gates, JVM/BDD/compiled boundaries and native UI recovery.
BDD results must be scenario-level with exact rule/criteria mappings and retain
excluded controls and skips honestly. Reconcile the known reporting dependency
audit findings before release readiness; do not apply blind package upgrades.

Finally build one fresh signed candidate, run signed upgrade/native checks and
create its exact source/APK report. Human cases, real defect/retest rehearsal and
explicit owner candidate acceptance remain genuine human actions. This design
approval authorizes implementation, not shared deployment, publishing, fabricated
human tests, a release tag/date/version, or final candidate acceptance.

## Design review record

A fresh builder review identified an unsafe intermediate deployment window;
V019 now defines but cannot activate new mutations, V020 installs authoritative
rules and V021 gates activation. It also requested explicit source-head backfill,
unknown legacy handling, immutable response semantics, durable member-scoped
review batches, account-switch recovery and rollback constraints; those choices
are settled above. Source inspection found lifecycle CSV already uses schema2,
so the additive proposal-aware format is schema3 and preserves both existing
exports. The owner approved these concrete implementation details with “approved for standard” on5 December2026. Implementation and isolated migration tests are authorized; shared deployment and release acceptance remain separate.

Authoritative approval record: owner said “approved for standard” on5 December2026. Recorded through Backlog CLI. The older plain Markdown proposal remains historical context; this indexed specification and task CLI plans are the source of truth.


## Current requirements reconciliation

The indexed [current rating requirements and release boundary](<doc-3 - Current-rating-requirements-and-release-boundary.md>) supersedes the named legacy business-requirement rows for this approved rating policy. It preserves unrelated/historical scope and records lower-level-first verification and the separate signed-candidate/human/owner release boundary. All Backlog changes use the CLI.
