# ADR0029: Manual schedule choices behind Group Planning

## Status

Proposed, 5 December 2026. Implementation approval pending.

## Decision proposed

Use planning.api.ManualScheduleChoices, planning.internal.ManualScheduleChoiceState
and assembly.ContextServices for candidate eligibility, identity and selection/
clear semantics, scoped to one festival. Android retains status labels/rendering.
Preserve existing conflict/candidate key strings, lock stores and pending choices.
No scheduling policy, database or wire change. Characterize current visible
results first, then test invalid candidates and cross-festival rejection.

## Alternatives

Keeping Android ownership leaves business rules outside the tested application
boundary. Moving all calendar rendering into the application would mix presentation
with choices. The small structural application seam follows the accepted standard
context design and retains compatible UI delegates.

## Consequences

Read and mutation contracts become explicit. Source ownership and bytecode checks
must include the seam; Android must never import planning internals.

## Concrete scope

See [remaining implementation design](../docs/domain-release-remaining-design.md),
TASK252 section. Approval of this ADR is implementation approval only, not release
or shared deployment approval.
