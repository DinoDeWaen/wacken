# ADR 0019: Reviewed local festival CSV changes

## Status

Accepted, 2026-10-17, under the user's approved standard remaining2.34 proposal
and governing canonical-band/personal-rating architecture in ADR0016 (TASK215).

## Context

The legacy Android import validated a complete CSV set and immediately replaced
local master-data snapshots. Members could not accept individual rows. Replacing
the global catalog also risked hiding unrelated canonical bands and an imported
lineup did not consistently update the active festival's lineup entries.

## Decision

- Review in a framework-free application use case using existing repository ports.
  Stage additions, changes, removals, original/effective values and validity.
  The application creates the immutable review; the UI supplies accepted row IDs.
- Default every proposed change to unchecked. An unselected companion file keeps
  its baseline. A selected header-only file proposes explicit removals.
  Structural/malformed/duplicate rows cannot be accepted and cannot imply removals.
- Resolve CSV reference IDs through supplied companion files or exact persisted
  names. Legacy TSV/Room retain names and band/start keys, not CSV IDs. CSV IDs
  need not be internal canonical IDs. Resolve explicitly chosen canonical names
  before diffing band rows and companion performance references. Never infer fuzzy
  identity; a genuine separate-band or changed performance-start identity remains
  an explicit remove/add pair.
- Revalidate references and performance overlaps against the accepted combined
  dataset. Reject stale master-data reviews before writes, inside the transaction.
  Cancellation writes nothing.
- Retain the complete canonical catalog. A removed band row removes only the
  active lineup link. New rows may add a band or fill missing metadata; existing
  nonempty canonical metadata and music links stay authoritative.
- Preserve uploaded display names for existing lineup links, other festivals'
  performances/lineups, all personal/planning/after/history/audit/source data and
  pending work. Import has no rating repository and cannot promote an opinion.
- Apply through the existing TSV backup/restore and Room transaction, including
  the active lineup. No schema, service, credential, remote import API or dependency.
- Keep local semantics explicit: later normal shared-source sync may refresh cache.
  Group-wide festival creation remains the separately reviewed atomic RPC.
- Parse and save on workers. Retain staged review, decisions and in-flight work
  across rotation without retaining an Activity or putting full CSV contents into
  Android saved-state Binder transactions. After process recreation without the
  retained state, reselect files and review again; no old approvals are replayed.

## Existing constraints

The legacy food model stores names only. Optional food near-stage references are
validated during review but do not introduce new food-location persistence.
This workflow does not make TSV/Room atomic across process termination/power loss;
it retains the existing coordinated rollback guarantee for reported write failures.

## Consequences

Members can apply a valid subset while keeping rejected changes and opinions.
Dependent choices can fail combined validation, requiring another selection.
Local imports do not establish new planning snapshots or alter rating provenance.
Natural persisted identities make rename/start-time changes explicit remove/add
decisions after identity review. No broad merge engine or new import backend is introduced.

## TASK-282 extension — 12 December 2026

The reported Summer Breeze file uppercases existing names while keeping their
CSV IDs. Exact-name diffing proposed replacing canonical lineup entries, leaving
their opinions/metadata attached to the original names. A regression reproduced
this before implementation. After the explicit identity-review proposal and the
investigation checkpoint, the owner requested “please fix this”; this extension
implements that proposal without changing ADR0018 matching rules.

- Reuse `ReviewFestivalBandsUseCase` proposals within local review. Exact names
  and unique case-insensitive canonical names match automatically; other candidate names and cached confirmed aliases
  require explicit existing-band or separate-band choices. Ambiguous choices have
  no default. Truly new rows still require ordinary unchecked addition acceptance.
- Stage pending identity proposals in an immutable review and block accepted
  writes until resolved. Unresolved rows cannot imply lineup removals. Check the
  original catalog/alias/master-data snapshot before resolving and again inside
  apply. Reject missing, forged or stale selections.
- Use existing name-keyed local identities for these local choices. Alias cache
  canonical names supply suggestions; neither synthetic local review references
  nor file-local CSV IDs alter shared canonical identity contracts. No alias is
  created/reassigned by local import and no authenticated remote fetch is required.
- Translate companion band references through the selected identity before
  combined validation. Distinct explicitly resolved spellings with identical
  effective metadata yield one lineup entry; duplicate raw rows or conflicting
  effective metadata remain invalid. Existing uploaded labels remain unchanged.
- Retain staged choices across rotation, clear them on reload, and offer Done
  without writes for an unchanged effective dataset. Process loss still requires
  reselection. No schema, new service/dependency, opinion policy or shared creation
  transaction change is introduced.

Tests include the actual 91-row CSV, an explicit 29-addition/one-removal outcome
against the checked-in prior lineup, repeated imports, case/spacing/alias choices,
ambiguity, stale/forged choices, canonical performance references and native
no-write/cancel/rollback preservation. Group-wide creation retains its separate
reviewed API and real PostgreSQL/PostgREST gate.

## TASK-283 case-only amendment — 12 December 2026

The owner requested automatic case-insensitive linking and skipping of bands
already present, avoiding about60 individual choices in the Summer Breeze update.
This supersedes TASK-282 manual confirmation for case-only differences only.
The same framework-free review selects a unique case-insensitive canonical name,
and local preview translates that selection before calculating band and companion
performance changes. Existing lineup entries with no genuine changes produce no
choices, changes or writes. Existing canonical names, metadata and uploaded labels
remain intact. Exact spelling takes precedence; ambiguous case collisions,
internal-spacing differences, other spelling changes and aliases retain review.
No fuzzy automatic merge, new persistence/port/schema/API, shared write, or alias
write is introduced. Matching is independent of the device locale.

## Alternatives considered

- Immediate snapshot replacement: cannot satisfy explicit row review/preservation.
- New hosted import/diff service or persistent staging schema: unnecessary scope.
- Automatically accepting removals/matching similar names: unsafe assumptions.

## Validation

Application tests exercise new/change/remove, invalid columns/dates/numbers/IDs,
duplicate identities, rejected dependencies, overlap, metadata protection and stale
review. Native tests use actual screen/dialog, real Room and TSV transaction,
including final-write rollback, all opinion/pending rows and rotation retention.
Full JVM/QA/lint, native API23/API36, creation/API baseline and signed build remain
required gates.

## Links

- TASK169; final release214; integrated lifecycle220.
- [Accepted remaining proposal](../docs/release-2.34-remaining-architecture-proposal.md)
- [Canonical band architecture](0016-band-catalog-and-archive-promoted-personal-ratings.md)
