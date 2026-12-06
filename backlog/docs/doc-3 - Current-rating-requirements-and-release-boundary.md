---
id: doc-3
title: Current rating requirements and release boundary
type: specification
created_date: '2026-12-06 09:45'
updated_date: '2026-12-06 10:24'
---
# Current rating requirements and release boundary

The owner approved standard implementation on5 December2026 (“approved for standard”), recorded in doc-2 and accepted ADR0027/ADR0030 (CLI decision-2). This addendum is the current business requirement for the rating clauses below. It supersedes the unconditional promotion and implementation-pending wording in the legacy business-requirements.md for these clauses. Historical release descriptions and unrelated requirements, including TASK246, remain unchanged. The legacy plain document has no Backlog document ID; this indexed addendum is maintained through the CLI rather than editing legacy Backlog files outside it.

## Independent questions and accepted state

Overall band opinion answers “how much do I like this band?”; festival intent answers “how much do I want to attend at this festival?”; performance quality answers “how good was this particular performance?”. All are member-owned, with festival context on the latter two. Scheduling uses festival intent only. Existing scale is1–5, with0 meaning unrated only where the existing festival APIs support it. Direct overall deletion/reset is outside this milestone.

| Rule | Current requirement | Example or constraint |
| --- | --- | --- |
| BR-078 | Keep overall opinion, festival intent and performance assessment independent. | Overall3, intent5 and performance4 remain distinct; changing either own opinion or festival value leaves the other roles intact. |
| BR-094 | A member can directly view/set an overall1–5 opinion for a known canonical band without selecting a festival. | DIRECT provenance has its own operation/date and no invented festival/event identity. Other members remain protected. |
| BR-098 | Current performance assessments and historical events retain exact member/festival/canonical-band scope and original dates. | A reset is distinct from absence; editing an archive does not rewrite the original recorded date. |
| BR-099 | Reusable accepted opinion changes only through explicit direct editing, first initialization, explicit proposal acceptance or a qualifying source correction. | An unresolved proposal or latest history edit is never treated as accepted. |
| BR-100 | New festival intent snapshots seed once from current accepted overall opinions. | Missing remains unrated; proposed/pending values never seed; later opinion edits never refresh an existing snapshot. |
| BR-105a | Group-wide archive and opinion-policy effects commit under authoritative authorization before local acknowledgement. | Lifecycle status, initialization/proposals and immutable receipt are atomic. Cache/read failure after remote success retains work and offers recovery. |
| BR-113 | Archive initializes a missing opinion from a confirmed positive final performance assessment; a difference to an existing opinion becomes a proposal. | Overall3/intent5/performance4 archives as accepted3, proposed4, intent5, performance4. Missing overall initializes4 automatically. |
| BR-114 | Equal, missing and reset performance values create no opinion proposal or replacement. | Known opinions are preserved; initialization never manufactures an opinion from missing/zero. |
| BR-115 | Opinion actions remain isolated by member and canonical identity; festival actions retain festival scope. | Real canonical text IDs are cached/verified, never guessed from display names. Name/ID collisions fail safely. |
| BR-116 | Corrections retain immutable audit and update only an exact unchanged qualifying derived opinion source. | Direct/newer opinions are protected. Latest committed archive order determines the authoritative candidate, not client time or correction date. Qualifying older accepted-source correction reconciles an actually pending newer candidate without moving archive order. Unknown legacy provenance stays protected. |
| BR-117 | Non-destructive rollout preserves prior values, dates, source provenance and pending work without retroactive proposals. | Flyway019–021 activates model2 only after all authorities exist and old unconditional writers are disabled. Room12→13 retains existing tables/data and typed provenance without destructive fallback. |
| BR-118 | Explicit individual Accept/Keep and Accept-all operate on the reviewed own eligible snapshot. | At most200 choices per immutable batch; later arrivals are excluded. Mixed Accepted/Kept/Conflict outcomes are explicit, with no repeated confirmation dialogs. |
| BR-119 | Offline/interrupted actions remain durable and member-scoped. | Freeze attempted requests; retain original review and confirmed receipts before fresh reads. Retry uses identical requests; view, refresh, Back, theme and recreation send no decisions. Local direct drafts and current revision thresholds require reconciliation before outcomes close. Decided proposal identities do not reappear after ordinary delayed pulls. |
| BR-120 | Own cached exports preserve established contracts and offer the approved explicit proposal-aware version. | Existing lifecycle schema2 retains its22-column header. TASK256 implements the specified schema3 with distinct roles, typed provenance, pending state, own direct events and proposals; another member’s private history is never exported. |
| BR-121 | Publication requires exact signed-candidate evidence and explicit owner acceptance. | Automated checks are not human rehearsal. Genuine owner/physical checks, defect retests and release acceptance remain TASK266; do not fabricate them or infer approval from implementation approval. |

## Ownership and evidence

Band Catalog owns canonical identity; Band Preferences owns accepted opinions, direct actions and reviewed decision preparation; Festival Experience owns festival facts/lifecycle and performance correction; Group Planning uses festival intent and owns manual choice semantics; Timeline Presentation owns native views; Delivery Governance owns attributable test/release evidence. Existing application module boundaries are enforced incrementally through fixed assembly and published interfaces. Shared lifecycle transactions remain whole.

Implementation is in an isolated branch; this document does not assert shared deployment or release readiness. Each task records its complete verification and limitations through the Backlog CLI. Policy, payload validation, retained state/recovery and presentation decisions are tested on the JVM. Emulator checks are limited to actual Room migration/adapter and small native-view smokes, following owner steering on6 December2026. Existing fixture-dependent skips remain visible. Exact candidate signing, real human rehearsal and final owner release decision are separate.


## Schema3 reporting clarification

Settings exposes own cached Ratings with proposals (v3) separately from the unchanged legacy/lifecycle2 actions. OVERALL_BAND rows contain cached accepted values; PROPOSED_OPINION keeps rating blank and uses proposed_rating/proposal_status, retaining original reviewed context/outcome identity. OPINION_EVENT rows expose direct action time and local sync outcome; unconfirmed/failed actions never become accepted rows. Verified canonical IDs prevent same-name cross-band attribution; unknown/ambiguous IDs stay blank. Original history/correction dates remain independent. Export uses a member-fenced cache transaction and performs no network or festival initialization. Performance captions/accessibility describe quality rather than borrowing festival-intent Veto/Must-see terms. These changes do not alter any stored scale, scheduling input or whole lifecycle transaction.
