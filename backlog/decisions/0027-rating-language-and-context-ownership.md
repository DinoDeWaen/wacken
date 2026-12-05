# ADR 0027: Independent overall opinions and explicit domain ownership

## Status

**Accepted on 5 December 2026.** The owner replied **“standard”** to the
TASK-248 decision package and its explicit approval request. This accepts the
standard logical ownership, latest-source proposal ordering, per-row Accept all
outcomes and retained unchanged-source correction exception described below.
It approves the design direction; concrete downstream package, API and
persistence changes still need their task-specific approval before coding.

## Context

ADR0016 isolates band opinions, festival planning and after-ratings, but archive
currently promotes every confirmed positive assessment over an existing opinion.
The domain/release-quality milestone instead requires overall taste to remain
accepted until the member chooses a suggested change. It also permits explicit
own opinion editing without a festival. Logical ownership must become clear
without introducing separately deployed services or breaking atomic lifecycle
operations.

## Decision

Adopt the **standard** option in the
[decision package](../docs/domain-rating-ownership-proposal.md), including its
examples, contracts, ordering/correction rules and compatibility constraints.

- Band Catalog owns shared canonical identity and metadata; Band Preferences
  owns accepted member opinions and review eligibility; Festival Experience
  owns lifecycle, intent and assessment facts; Group Planning owns generated
  decisions and manual choices; Group Access remains a thin membership capability.
- Keep existing domain/application modules and inward dependency direction.
  Introduce enforceable ownership incrementally through narrow public contracts.
  Domain policies are not selected or constructed by UI, adapters or callers.
- On archive, initialize missing opinions from final confirmed positive
  assessments. Equal or missing/reset assessments create no proposal. Different
  existing opinions remain unchanged until individual or bulk acceptance.
- Direct1–5 own opinion editing has direct provenance and protects pending
  local edits. New-festival intent copies accepted opinions once, never proposals.
- Use one actionable proposal per member/band, authoritative latest-source
  ordering, revision-checked accept/keep and explicit per-row bulk outcomes.
- Preserve audited source-aware corrections only while that assessment is still
  the unchanged derived opinion source. Direct/newer opinions are protected.
- Preserve coordinated server transactions and atomic cache acknowledgement;
  use additive migrations, explicit legacy provenance and replay-safe decisions.
  Do not reinterpret old archives or manufacture proposals from historical events.

## Supersession scope and implementation status

Replace only ADR0016's unconditional overwrite-on-archive and normal read-only
opinion restriction. Extend ADR0017 for proposal reconciliation and direct-source
protection; retain its audit, source eligibility, original dates and revision
checks. All other ADR0016 identity, isolation, creation and migration safeguards
remain. ADR0011's latest-event semantics remain superseded. This supersedes only
the conflicting design direction: deployed behavior remains ADR0016/0017 until
the corresponding compatible implementation and rollout are complete.

## Alternatives considered

1. Minimal: retain flat packages and add behavior, with documented ownership.
   Less movement, but does not support strong context access checks.
2. Standard: logical contexts inside existing modules with coordinated
   transactions. Accepted for enforceable ownership and bounded delivery.
3. Maximum: separate services/databases. Adds distributed lifecycle complexity
   without a present product requirement.

## Consequences

The standard option needs package-access checks, additive direct/proposal
persistence and compatible authenticated commands. It preserves current runtime
boundaries and avoids distributed transactions. Latest-source supersession,
per-row bulk conflicts and correction exceptions were accepted as design policy;
they require real persistence/device tests in the relevant implementation tasks.

This planning record authorizes no migration, deployment or release. Each
downstream task still presents its concrete architecture-significant changes
before coding. TASK-248 approval is not release acceptance.

## Links

- TASK-248; TASK-250–260; TASK-266.
- [ADR0016](0016-band-catalog-and-archive-promoted-personal-ratings.md).
- [ADR0017](0017-audited-archived-rating-corrections.md).
- [Delivery governance](../docs/delivery-governance.md).
