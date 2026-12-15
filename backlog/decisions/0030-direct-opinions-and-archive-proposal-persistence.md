# ADR0030: Direct opinions and archive proposal persistence

## Status

Accepted, 5 December 2026. Owner: “approved for standard” to the concrete remaining implementation design.

## Decision proposed

Implement ADR0027 with additive FlywayV019–V021 and Room12→13 changes. Extend
accepted personal opinions with typed provenance/revision, keep old values/dates,
add immutable operation receipts, reviewable proposals and authoritative source
heads/order. Direct opinions have no invented festival. Retain authenticated
atomic lifecycle/correction transactions, owner-only reads and RPC-only writes.

V019 defines new state without enabling direct writes. V020 replaces/disables all
legacy opinion writers and applies uniform revision increments. V021 activates
the complete v2 capability only after all policy functions are installed. Direct
edits cannot run during a window where old unconditional promotion still exists.

New v2 read/edit/archive/correction/review RPCs retain the existing canonical
text IDs, authenticated actor and once-only planning snapshot behavior. Exact
contracts, operation/revision rules and batch limits are defined in the linked
design. Existing create/save-after RPCs remain compatible. Old archive/correction
entry points reject with update guidance once proposal rules are enabled.

## Alternatives

An unconditional archive overwrite violates independent rating roles. Client-only
review lacks authoritative race/replay protection. A separate service/database
would split lifecycle consistency. Additive server/cache state is the recommended
standard implementation inside the existing app and database.

## Consequences

Pending local edits must survive pull, interruption and exact-operation replay.
Direct provenance requires nullable legacy festival source columns and a typed
new app read model. Older APKs cannot display direct-row provenance safely and
cannot perform archive/correction after the policy switch. This limitation must
be tested and disclosed. Preserve all old data; do not manufacture proposals for
past archives, destroy history, or silently roll back new opinions on downgrade.

## Concrete scope

See [remaining implementation design](../docs/domain-release-remaining-design.md)
for full table/RPC contracts, source correction/order, Room pending operations,
UI/export flows, old-client matrix and required validation. Approval authorizes
implementation and isolated migration tests; shared backend deployment and final
signed-candidate owner acceptance remain separate explicit actions.
