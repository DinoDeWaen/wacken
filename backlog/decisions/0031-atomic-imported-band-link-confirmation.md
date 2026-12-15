# ADR 0031: Atomic imported-band link confirmation

## Status

Accepted, 14 December 2026. Approved for implementation by the release owner.

## Context

The legacy linking path replaced a complete festival lineup through separate
remote requests. A partial failure could leave remote state uncertain, while
the client had no durable server acknowledgement to distinguish success from a
retry. Local state could therefore disagree with the canonical relationship.
The Android approval must also remain retryable after interruption and the
resolved imported spelling must be visible after reopening the app.

## Decision

Use a dedicated application port and immutable per-band command. An authenticated
PostgreSQL function validates group membership, active festival, exact source and
target identities, current lineup state and conflicts. In one transaction it
updates the lineup entry and records an immutable receipt keyed by operation ID.
An identical retry returns the original receipt; a changed payload is rejected.
Direct receipt writes are denied, while group members may read confirmed
relationships.

Room retains the command before the request. It replaces its lineup row and
marks the relationship confirmed in one transaction only after matching server
acknowledgement. A retry reuses the retained operation ID. The confirmed target
and imported spelling are displayed in canonical band detail and omitted from
unresolved linking review.

The operation does not merge metadata, member opinions, personal rating history,
festival ratings or schedule data. If a target already appears in the lineup or
source-scoped festival ratings, after-ratings or schedule performances would
need reassignment, the operation reports a conflict and preserves existing
state for separate review.

## Consequences

Positive:

- The database is the authority for atomicity, authorization, conflicts and
  replay; app retries do not duplicate or change the operation.
- Room reflects only acknowledged server state and retains uncertain requests.
- Existing full-lineup persistence remains available for unrelated workflows.

Trade-offs:

- Backend and mobile versions must deploy compatibly with the new RPC, table and
  Room migration.
- Some explicit matches require a separate data review when festival-specific
  source data would otherwise be reassigned.
- Authenticated members can read confirmed link receipts for their shared group.

## Alternatives considered

- Keep full-lineup delete-and-reinsert: rejected because requests are not atomic
  and partial failures can damage unrelated lineup rows.
- Update the client cache before the server: rejected because failure could
  falsely hide an unresolved entry.
- Automatically merge source ratings, history or metadata: rejected because
  identity approval does not authorize reassignment of those independent facts.

## Links

- Related task: TASK-246
- Related proposal: [`release-3.1-linking-safety-proposal.md`](../docs/release-3.1-linking-safety-proposal.md)
- Business requirement: BR-108
