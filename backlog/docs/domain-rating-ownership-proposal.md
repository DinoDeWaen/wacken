# Rating language and domain ownership proposal

TASK-248 · 5 December 2026 · **Standard design accepted by the owner**.

This is the decision package for milestone “Domain clarity, rating review and
release quality”. The owner replied **“standard”** to the explicit decision
request, accepting this design and its recommended ordering, bulk outcomes and
source-correction policy. It describes future behavior. ADR0016/0017 and the
current README lifecycle remain authoritative for deployed behavior until
compatible implementation and rollout. Concrete downstream architecture changes
still require their task-specific approval before coding.

## Purpose and constraints

Overall taste, intent to attend and performance quality answer different
questions. Slipknot overall **3**, festival intent **5**, performance assessment
**4** must coexist. An archive can suggest overall4 without changing accepted3.
The requested review offers individual Accept, Keep current and Accept all in
one list; it does not require a succession of band confirmation dialogs.

Retain one Android app, plain Java domain/application, Supabase authority and
Room cache. Retain the single friend group, canonical identity, current scales,
offline pending-work protection, audited corrections and once-only creation.
No new framework, service, database, general rule engine, canonical merge,
opinion deletion, or unrestricted archive editing is proposed.

## Alternatives and recommendation

| Option | Approach | Trade-off |
| --- | --- | --- |
| Minimal | Add review behavior to existing flat packages and transactions, documenting ownership only. | Smallest diff, but cross-context repository access stays easy and ownership is hard to enforce. |
| Standard — recommended | Introduce logical ownership and narrow published interfaces incrementally inside existing JVM modules; retain coordinated local/server transactions. | Some package moves and additive persistence work, but enforceable dependencies without distributed consistency. |
| Maximum | Separate deployable services/databases for the five responsibilities. | Adds distributed archive/creation coordination and operational cost without a product need; not recommended. |

The owner selected the standard recommendation on 5 December 2026. Physical
package layouts and exact wire signatures belong to each implementation task's
reviewable plan and approval; this decision does not authorize arbitrary moves.

## Language

| Term | Meaning and scope | Existing wording |
| --- | --- | --- |
| Overall band rating | One member's accepted opinion of one canonical band, independent of festivals;1–5 or missing. | Personal current / established band rating |
| Festival intent | One member's desire to see a canonical band at one festival;1–5,0 unrated. Sole rating input to group planning. | Festival planning rating |
| Performance assessment | One member's assessment of that band at one festival;1–5, missing/reset means no assessment. | Festival after-rating / real rating |
| Proposed opinion change | A reviewable suggestion with current opinion/revision and source assessment/revision; not an accepted rating. | New concept |
| Accepted opinion | Current overall value established by direct edit, automatic first initialization, explicit proposal acceptance or retained legacy provenance. | Not the latest history event |
| Keep current | Resolves a particular proposal without editing the opinion or assessment. | Not a rating reset |

Performance assessment retains today's member/festival/canonical-band key; this
proposal does not introduce separate ratings for repeated sets at one festival.
Historical events, current values, proposal decisions and correction audit remain
distinct. Original event time, archive order, opinion revision and correction time
must not be conflated.

## Accepted context map (implementation pending)

Logical responsibilities inside the existing application/domain, **not deployed
containers**. The C4 component view illustrates contracts, not current packages.

```mermaid
C4Component
    title Accepted logical ownership inside the existing application
    Boundary(core, "Existing application/domain", "Logical ownership") {
        Component(catalog, "Band Catalog", "Logical context", "Canonical identity, metadata and confirmed aliases")
        Component(preferences, "Band Preferences", "Logical context", "Accepted member opinions, proposals and review decisions")
        Component(experience, "Festival Experience", "Logical context", "Lifecycle, lineup, intent, assessments and correction audit")
        Component(planning, "Group Planning", "Logical context", "Generated schedule decisions and manual choices")
        Component(access, "Group Access", "Thin capability", "Authenticated actor and current group membership")
    }
    Rel(experience, catalog, "Canonical lookup")
    Rel(experience, preferences, "Opinion snapshots / facts")
    Rel(planning, experience, "Planning inputs")
    Rel(experience, access, "Membership")
    Rel(preferences, access, "Own opinion / review")
    Rel(planning, access, "Shared choice access")
    UpdateRelStyle(experience, catalog, $offsetX="-50", $offsetY="-25")
    UpdateRelStyle(experience, preferences, $offsetX="40", $offsetY="-5")
    UpdateRelStyle(planning, experience, $offsetX="0", $offsetY="35")
    UpdateRelStyle(preferences, access, $offsetX="100", $offsetY="-140")
    UpdateRelStyle(planning, access, $offsetX="80", $offsetY="5")
```

| Owner | Published capability / business data | Protected internals |
| --- | --- | --- |
| Band Catalog | Resolve exact canonical references; review explicit links; read shared metadata. | Alias/link invariants and metadata repositories. Never owns member opinions. |
| Band Preferences | Read accepted opinions; set own overall1–5; evaluate archive/correction facts; list and decide own proposals. | Initialization, eligibility, supersession, provenance and opinion revisions. |
| Festival Experience | Create/archive festival; edit intent/assessment; reviewed correction; expose scoped intent/performance facts. | Lifecycle/lineup consistency, assessment revisions and correction audit. |
| Group Planning | Generate schedule; select/reset authorized shared manual choices; expose generated evidence separately. | Conflict, veto, lunch, walking and lock rules. Does not write ratings. |
| Group Access | Resolve authenticated actor and membership for the existing group. | Auth integration; no multi-group or new invitation model. |

Contracts carry identifiers, values, revisions, factual source context and stable
operation identities. Callers do not choose a promotion policy or supply rule
objects. Band Preferences owns the opinion decision; application orchestration
coordinates it with Festival Experience. Adapters enforce authenticated atomic
effects and map wire/cache data; UI renders outcomes. Cross-context consumers use
published contracts, never another context's repositories or internal classes.

Creation and archive span logical owners but retain one authorized server
transaction and atomic Room acknowledgement. Splitting ownership does not split
their consistency boundary. Archive status, final assessment validation,
initializations/proposals and replay receipt either commit together or fail.
Corrections similarly commit assessment, audit and eligible opinion/proposal
effects together. No asynchronous event bus or eventual partial archive is added.

## Accepted lifecycle and independent examples

All examples are per member and canonical band; another member's values never
change. Positive means a confirmed1–5 assessment, not an unreconciled legacy row.

| Given | When | Then |
| --- | --- | --- |
| Slipknot overall3, intent5, assessment4 | Archive | Intent5 and assessment4 stay; overall3 stays; propose4. |
| No overall; assessment4 | Archive commits | Initialize accepted4 immediately, without review; retain source. Not when the active assessment was entered. |
| Overall4; assessment4 | Archive | Keep4, no proposal. |
| Overall3 or missing; assessment missing/reset0 | Archive | Preserve overall3 or missing; no proposal, no planning-derived fallback. |
| Overall3, proposed4 | Create next festival before review | Snapshot intent3 once. Accepting4 later cannot refresh that existing intent. |
| Overall3, proposed4 | Accept | Accepted4 with source provenance; assessment stays4 and prior intent stays5. |
| Overall3, proposed4 | Keep current | Accepted3; proposal resolved; assessment4 retained; ordinary sync/replay does not recreate it. |
| Overall3, intent5, assessment4 | Directly edit overall to2 without a selected festival | Accepted local2 visibly pending until confirmed; intent5/assessment4 unchanged; source is direct edit, not a fictional festival. |
| Overall3, intent5 | Edit intent to4 | Overall3 unchanged. Group Planning consumes intent4, never overall3 or proposed values. |

Direct edits support the existing offline local-first pattern. Retain a stable
operation and expected remote revision plus the local pending value. Pull cannot
erase it. A conflicting remote change is surfaced for reconciliation rather than
silently lost. Archive cannot claim to include unseen other-device offline work.

## Accepted ordering, review and correction rules

The owner accepted the following policies with the standard option on
5 December 2026. Use authoritative transaction order/revisions, not client clocks.

1. Keep at most one eligible pending proposal per member/canonical band. A later
   committed archive with a positive assessment supersedes an older pending
   candidate, including resolving it without review if the later value equals
   the accepted opinion. Missing/reset assessments create no new candidate and
   do not erase an unrelated pending proposal. Retain decision/supersession facts.
2. Example: overall3, archive A suggests4; archive B suggests5. Only B5 is
   actionable. A retry or late correction cannot return A ahead of B. Sort the
   review list by authoritative archive order (newest first), then canonical
   name and stable band identity. Display source festival and assessment context.
3. Acceptance compares the reviewed opinion and assessment revisions, proposal
   identity/status and member ownership. Direct edit3→2 invalidates pending4;
   accepting that old row returns a conflict and leaves2. Even a direct edit to
   the same numeric value records a new opinion revision and direct provenance.
4. Accept all targets the eligible proposals shown in the reviewed snapshot;
   it never silently includes arrivals after review. One authenticated batch
   returns an explicit result per row. Eligible rows may succeed while stale
   rows report conflict. Stable operation/row receipts make interrupted retry
   confirm prior outcomes without applying accepted rows twice. Authentication
   or transaction failure publishes no unconfirmed success. Keep current follows
   the same revision/replay checks and resolves only its displayed proposal.
5. Correcting a pending proposal's own assessment4→5 supersedes its revision
   and proposes5 against the current accepted opinion. If now equal, resolve
   without review. Old row acceptance fails. A corrected older source cannot
   displace a later archive candidate or accepted source. A previously kept
   revision stays resolved; a genuinely corrected latest source revision may
   create a fresh proposal with its new context.
6. Preserve ADR0017's source-aware correction exception: if the opinion is still
   derived from that exact festival/assessment source and has not been directly
   edited or replaced, a confirmed correction updates it and its audit atomically,
   preserving establishment order. Example: A initialized/accepted4, A corrected
   to5 → overall5. If B later established2, or a direct edit established2, an A
   correction cannot change2 or create an older-source proposal. Planning
   corrections never update opinions or existing snapshots.
   If B is still pending when an eligible A source correction changes the accepted
   opinion, reconcile B against that new opinion revision in the same transaction:
   resolve if equal, otherwise replace B's reviewed revision without changing its
   source order. The old displayed B row is stale and must be reloaded.
7. Correction of the latest archived assessment after a direct opinion edit may
   offer a new proposal against the new accepted revision, but never silently
   overwrite that direct opinion. A pending local opinion edit also blocks local
   publication of a competing acknowledgement until reconciled.

Retain archived correction scales (planning0–5, assessment1–5). Assessment clearing
in active festivals remains supported; deleting archived assessment/history or an
overall opinion is not implicitly introduced. Review state survives rotation,
theme changes, interruption and unavailable writes without replaying decisions.

## Compatibility and precise ADR changes

| Existing decision | Retained | Accepted replacement after implementation and rollout |
| --- | --- | --- |
| ADR0016 canonical identity and independent roles | Shared catalog, member ownership, once-only accepted-opinion prefill, final current assessment, atomic lifecycle, provenance and pending-work safeguards. | Unconditional overwrite on archive becomes initialize-if-missing / propose-if-different. Read-only established opinion gains explicit own direct editing. |
| ADR0017 corrections | Explicit own review, immutable audit, stale revision rejection, source-aware correction, original dates and safe replay. | Add proposal revision reconciliation and direct-source protection; no broad removal of eligible source correction. |
| ADR0011 legacy latest-event semantics | Original/unknown dates and historical records remain. | Remains superseded by ADR0016; do not revive latest-event prefill. |
| ADR0014/0018/0019/0026 creation/import/linking | Atomic once-only creation; reviewed canonical references; no automatic rating/history merge. | No replacement. |

Use additive Flyway/Room changes and explicit direct/derived/legacy source kinds;
today's `PersonalBandRating` requires festival/event provenance and cannot simply
be reused for a direct edit with invented source IDs. Preserve accepted legacy
values and dates as found. Do not replay old archives to manufacture proposals or
undo historical promotions. Ambiguous provenance stays explicit.

Server compatibility must precede the APK. Old archive/correction entry points
must delegate to the new authoritative rules or reject with actionable update
guidance; they cannot bypass review. Preserve existing published contracts where
safe. Exact migrations/RPCs, old-client matrix and conflict recovery are approval
items on TASK-253/254/255, not implementation granted by this proposal.

## Evidence and delivery sequence

Observed baseline: `f206584264a99f395bc0faee610b99f66df9fc69`, dirty working copy
on `codex/release-3.1`. Existing unrelated work is outside this task.

Current source anchors: `PersonalBandRating` requires a positive value and source;
`ArchiveActiveFestivalUseCase` delegates the whole transaction to
`FestivalArchiveGateway`; `ArchivedRatingCorrectionUseCase` enforces own archived
scope and correction scale; `GroupDecisionPolicy` operates on supplied planning
projections. FlywayV016/V017 implement current archive/correction authority.
These are observations, not evidence that the proposed model already runs.

| Task | Boundary and required evidence |
| --- | --- |
| 248 | Standard decision accepted on 5 December 2026; glossary, ADR0027 and document validation. |
| 250→251/252 | Characterize existing outputs before ownership moves; positive/negative ArchUnit fixtures, canonical reference and manual-choice behavior; Groma CLI map updates and semantic gate. |
| 253 | Red/green own direct-opinion edit, offline pending/conflict and independent3/5/4 examples; real authenticated persistence and additive upgrade evidence. |
| 254→255 | Red/green archive truth table, latest-source/correction ordering, multi-member isolation, stale accept/keep/bulk, replay and transaction rollback; real SQL/RLS/HTTP plus Room/native recovery checks. |
| 256,258–260 | Contextual export and executable BDD through published use cases; identity/import and group-choice contracts, with meaningful failure controls. |
| 266 | Fresh signed candidate, exact-source suite evidence, defect retests and explicit human acceptance. No planning approval implies release acceptance. |

Implementation BDD must assert independent expected values from the examples,
including negative controls for planning-driven promotion, stale overwrite,
cross-member writes and status-only partial archive. No product tests are added
by this documentation task; downstream tests must prove the implemented behavior.

## Architecture approval record

Task: TASK-248 — Define rating language and bounded-context ownership.

**Proposed architectural change:** adopt the standard logical ownership and
contracts above; replace unconditional promotion with automatic first
initialization and explicit review; add direct own opinion editing.

**Why it is needed:** performance quality must not silently overwrite overall
taste, and ownership must preserve independent intent and scheduling inputs.

**Alternatives considered:** minimal documentation/flat-package changes;
recommended standard logical contexts in the existing application; maximum
distributed services (disproportionate). Trade-offs appear above.

**Impact:** domain owns eligibility/provenance/order; application coordinates
transactions; ports expose narrow business actions; Supabase/Room need additive
compatible persistence work; tests need characterization, BDD/TDD, SQL/RLS,
native and upgrade evidence. README/business requirements will distinguish
delivered and future behavior; this proposed component map changes no curated
runtime map. ADR0027 records the accepted standard decision and its exact scope.

**Approval received:** on 5 December 2026 the owner answered **“standard”** to
the request to approve or amend this recommendation, including latest-source
proposal ordering, per-row Accept all outcomes and the retained source-correction
exception. Approval covers this design direction only. Package moves and
persistence/API implementation still require concrete task-specific approval
before coding under delivery governance. It is not owner acceptance of a release.
