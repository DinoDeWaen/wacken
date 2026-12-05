# ADR 0028: Incremental application context boundaries

## Status

Accepted on 5 December 2026. The owner replied **standard** to the concrete
TASK-250 plan, following accepted ADR0027. This approval precedes production
moves and is limited to the packages, contracts and checks below.

## Decision

Within the existing application module, introduce catalog, preferences, festival
and planning responsibilities, each with api and internal packages. Composition
belongs to assembly.ContextServices. Public contracts cover catalog imports and
canonical snapshots, accepted own opinions, festival lifecycle/corrections and
planning input facts, and schedule generation.

Move representative existing implementations behind those contracts, retaining
thin existing constructor/method delegates for source compatibility. Keep shared
immutable result values and existing domain policies in place for this increment.
Inventory remaining flat-package seams rather than claiming a complete migration.
Shared member-star projection stays single-owned behind a read-only contract.

Compiled ArchUnit checks prohibit foreign internal and repository dependencies
from the owned contexts. Only explicit assembly composes implementations. Reuse
existing pinned ArchUnit/JUnit dependencies, complete main-output imports and
positive/negative fixtures. Preserve inward JVM layer rules.

Archive, creation and correction keep their existing whole-transaction gateways.
This task changes no rating outcome, schema, wire API, deployment or service.
In particular unconditional archive promotion remains until TASK254 replaces it
under its separately approved compatible persistence plan.

## Alternatives

- Documentation/annotations alone: insufficient enforceable context boundaries.
- Incremental application contexts: accepted, with characterization before moves.
- Moving every domain class or splitting services/databases: unnecessary scope.

## Consequences

Some compatibility delegates remain; their inventory must be explicit. New
context code uses published APIs instead of foreign repositories. Android wiring,
BDD, bytecode checks and curated Groma source ownership must follow real code.
Current runtime behavior and immutable result contracts remain compatible.

## Links

- TASK250 concrete CLI plan and approval evidence.
- [ADR0027](0027-rating-language-and-context-ownership.md).
- [Delivery governance](../docs/delivery-governance.md).
