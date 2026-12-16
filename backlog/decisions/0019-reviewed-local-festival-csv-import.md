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
  names. Legacy TSV/Room retain names and band/start keys, not CSV IDs; changing
  such an identity is an explicit remove/add pair. Never infer fuzzy identity.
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
decisions. No broad merge engine or new import backend is introduced.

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

## Approved amendment: compact identity review (2026-12-14)

TASK-285 extends local imports under explicit owner approval to reuse
`ReviewFestivalBandsUseCase` before final diffing. Exact names still reuse
canonical records automatically. Nonexact names with suggestions, including
cached aliases, require an explicit match or keep-separate choice. Names without
suggestions remain ordinary additions. Suggestions never supply automatic merges.

The immutable local review retains the original files, catalog/alias snapshot and
choices. Unresolved suggestions suppress provisional band additions/removals and
block both import actions. Resolution recalculates bands and companion performance
references. Only identical rows with distinct, explicitly matched source spellings
coalesce; ordinary duplicates or conflicting values remain invalid. New lineup
links retain uploaded display names; existing links retain their prior labels.
Before a nonempty save, catalog/alias freshness and the existing baseline are
rechecked inside the existing local transaction. An empty apply writes nothing.

The local adapter maps cached alias targets onto the canonical names used as
identities by the existing local stores. No server UUID is required in a CSV,
and no alias write, schema, remote import contract or rating policy is introduced.
Group-wide creation remains separate. Ratings/history and nonempty canonical
metadata retain their existing protections.

Android starts with count buttons and one filtered detail list. Fixed actions
explicitly accept all valid changes, apply individually confirmed changes, or
cancel. Rotation retains staged choices; revising a link clears row confirmations.
Rejected alternatives: silently folding case/aliases risks incorrect identity;
layout-only leaves the reported duplicate-import defect; a generalized hosted
import service adds unnecessary scope. This amendment supersedes the earlier
exact-only local reference resolution restriction, within the approved scope.

## Approved amendment: unique case-only local matches (2026-12-16)

The owner approved reusing a unique canonical name differing only in letter case
in local CSV review. Resolve it before computing lineup changes and companion
references. Preserve the canonical name, metadata, existing lineup labels and
ratings. Multiple case-insensitive candidates and other suggested spellings still
require an explicit match-or-separate choice. Group creation and persistence
contracts remain unchanged. Import actions explain unresolved choices and invalid
rows, and empty reviews perform no writes.

## Related work

- TASK169; final release214; integrated lifecycle220.
- [Accepted remaining proposal](../docs/release-2.34-remaining-architecture-proposal.md)
- [Canonical band architecture](0016-band-catalog-and-archive-promoted-personal-ratings.md)
