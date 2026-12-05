# Prepared tasks

Prepare context during story refinement through the Backlog CLI. The description
carries the evidence for one outcome. Add the implementation plan after assignment,
code inspection and start, as required by the development workflow.

## Task description template

```markdown
## Outcome and boundaries
User benefit, observable outcome, scope, non-goals and task dependencies.
Affected code and existing public test seams. Preservation and failure examples.

## Requirements and decisions
Relevant business rules and independent Given/When/Then examples.
Applicable ADRs, status and exact approval evidence with scope and limitations.
Pending decisions, or why the established design covers this increment.

## Source manifest
Prepared date, refiner, Git baseline and current/historical label.
For each governing source, record repository-relative path, exact heading,
SHA-256 of current file bytes and the applicable rule or short excerpt.
Include AGENTS and nested instructions, README, Read Me First plus relevant
business sections, workflow/guardrails, testing/quality, skill routing, review
and governance when applicable, and affected ADRs or normative annexes.
Record a digest per file even when several headings from that file apply.
Identify selected installed skills and versions separately from repository paths.

## Acceptance and verification
Use CLI acceptance criteria for observable outcomes.
Map each example to its expected result, existing test boundary and exact command.
Identify characterization needs and affected adapter, database, device, CI or
release checks. Explain excluded layers. Evidence records what actually ran.

## Documentation and delivery
README, business requirements, diagram and ADR impacts, using delivery-governance
wording. Required rollout/compatibility evidence where applicable.
```

## Freshness and execution

1. Read current AGENTS and the CLI task. Apply Groma's task-file link instructions
   before changes. Inspect affected code and check that the packet covers the
   increment. Read mandatory project guidance using AGENTS' task-based selection.
2. Compare manifest digests with current bytes, including uncommitted edits.
   For example, `shasum -a 256 AGENTS.md backlog/docs/testing-strategy.md`.
   A Git commit alone misses working-tree changes. Confirm referenced headings
   and decisions still exist and that approval covers the proposed change.
3. Use current relevant sections when the packet is fresh and complete.
   Read `Read Me First` and affected business rules. Broader product scope,
   roadmap or cross-capability changes require the wider reading in AGENTS.
4. If a source is missing, stale, ambiguous or conflicts with the task, read its
   current canonical content, inspect the change and repair the description
   through the CLI. Ask for the affected unresolved decision when necessary.
   Matching bytes establish freshness. Scope, semantics and consent require
   review of the actual rules and decision record.
5. Start and assign the task, inspect code and add the CLI plan. Route skills
   through [engineering skill guidance](engineering-skill-compatibility.md).
   Record red/green or characterization evidence as work occurs. Recheck changed
   governing sources before closure and follow the full validation package.

Historical examples explicitly name their observation date and baseline. Keep
their evidence fixed. Prepare current task context from current sources before
using them for new work.

## Wacken walkthrough

For completed TASK-216, a historical example is “Given after-ratings for another
festival and another member, when this member changes the active festival's
after-rating, then only the selected member/festival key changes.” The CLI task records
the 17 October architecture approval through TASK-215 and ADR-0016. Reuse that
decision within its scope. A new persistence strategy or ownership change follows
the architecture approval gate.

Inspect `FestivalAfterRatingIsolationTest` in `application/src/test/java/be/wacken/planner/application/`
and the approved model in `backlog/decisions/0016-band-catalog-and-archive-promoted-personal-ratings.md`.
The focused command is
`./gradlew :application:test --tests '*FestivalAfterRatingIsolationTest'` with the
README's Java 21 setup. This example selects application isolation evidence.
Database, device and release claims retain their own required checks.

TASK-272 records execution and the source snapshot used for its historical example.

## Ownership

Repository maintainers own this template. Task refiners maintain current source
manifests through the CLI. Refresh affected entries when governing sources,
acceptance criteria or approval scope change. Plugin upgrades trigger review of
the affected skill guidance. Delivery requirements remain in
[delivery governance](delivery-governance.md).
