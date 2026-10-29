# Release 3.1: safe imported-band linking

Status: proposed; architecture approval required before backend implementation.
Task: TASK-246. The native crash correction is implemented separately.

## Confirmed problem

On Android API36, Settings → Link imported bands → Halestorm → Link selected
match throws `NetworkOnMainThreadException`. The native regression reproduced
this with disposable offline data. The call chain is the Activity click handler,
`LinkImportedBandUseCase.link`, `SyncingFestivalLineupRepository` and
`SupabaseMasterDataClient.saveFestivalLineup`.

The existing remote writer first deletes the entire festival lineup, then
resolves each band and posts the replacement rows in separate requests. It
cannot roll back the deletion if a subsequent request fails. Existing direct
write policies also distinguish platform administrators from ordinary members;
a successful HTTP response alone cannot establish a completed relationship.
Changing only the UI thread does not resolve these persistence risks.

## Proposed architectural change

Replace this linking path with one authenticated, transactional, per-band
operation through an application port and Supabase adapter. Preserve the old
general repository contract for its other callers until separately reviewed.

The command contains business data only: operation ID, festival identity,
expected current canonical band identity, uploaded display name and approved
target identity. Application/domain code owns eligibility and conflict meaning;
the database enforces authorization, concurrency and atomic persistence.

The server checks current membership, active festival, the expected unchanged
relationship and an existing target. It changes only the approved relationship,
records durable resolved state/target and returns authoritative acknowledged
state. Replaying the same command returns the same outcome; a changed payload
or stale source is rejected. A rejected or failed transaction changes nothing.

No automatic fuzzy matching, metadata merge, rating/history migration or
pending-operation reassignment is included. Cases that would require merging
references or conflicting lineup entries must return a visible conflict for
review. Do not delete source bands or touch other festivals. If inspection shows
that these constraints cannot preserve the existing business rules, return that
specific conflict for a user decision before extending the contract.

Update Room only after acknowledgement, in one local transaction. Lost
acknowledgements retain the operation ID for retry/reconciliation. Persisted
resolved state names the canonical target in band context and excludes completed
entries from unresolved review. No match and cancellation remain unresolved and
write no identity approval.

## Alternatives considered

1. Minimal: off-thread write and truthful failure feedback. Fixes the crash;
   insufficient to complete TASK-246 or release safely.
2. Standard (recommended): the targeted atomic operation, durable acknowledgement
   and conflict/replay protection above, using existing PostgreSQL, Room and
   application/adapter boundaries.
3. Maximum: global band merge, rating migration and identity-policy redesign.
   Excluded from 3.1 and TASK-246.

## Impact and validation

- Domain/application: explicit link command/outcomes; no caller-supplied rules.
- Ports/adapters: dedicated link boundary replaces destructive full-lineup save
  for this action; no new framework or provider.
- Infrastructure: additive Flyway migration/API and local acknowledged state;
  restricted membership checks, concurrency and request replay protections.
- Tests: executable BDD for approval/no match/conflict; actual local SQL/HTTP
  authorization, rollback/replay/concurrency checks; native Halestorm,
  success/failure, persistent context and exclusion in both appearances.
- README/business requirements: describe acknowledged links and unresolved review.
- Diagrams: update changed collaboration using existing Mermaid conventions.
- ADR: record the accepted command, transaction and acknowledgement decision
  after approval. No production migration or release publication has occurred.

## Approval needed

Approve the standard option before the new port, migration, API or persistence
model is implemented. Repository `delivery-governance.md` requires explicit
approval for changes to ports/adapters, API contracts and transaction boundaries.
