---
id: TASK-270
title: 'DOC: Define a prepared-task format and select relevant Wacken context'
status: Done
assignee:
  - '@codex'
created_date: '2026-11-08 16:25'
updated_date: '2026-12-05 06:58'
labels: []
milestone: m-7
dependencies:
  - TASK-269
documentation:
  - backlog/docs/prepared-task-template.md
modified_files:
  - backlog/docs/prepared-task-template.md
  - AGENTS.md
  - backlog/docs/story-writing-guidelines.md
  - README.md
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Give task authors and implementers one small format for finding current evidence for a Backlog increment. Put the format where refinement can discover it through a concise pointer and keep Wacken rules in their canonical homes. Scope this task to the approved documentation workflow.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 A prepared task identifies its outcome, scope and non-goals, observable acceptance examples, relevant requirements and accepted decisions, affected code, and focused verification commands tied to the examples.
- [x] #2 Each governing source records a repository-relative path, relevant section, and freshness evidence that can expose working-tree edits. Record preparation date and baseline, applicable boundaries, exact approval evidence or pending decisions, and README, business requirements, diagram, and ADR impacts.
- [x] #3 Given a fresh packet, an agent selects current relevant sections using Wacken's task-based reading rules, including Read Me First and applicable business rules. Preserve mandatory AGENTS, Backlog, Groma, testing, and review obligations.
- [x] #4 Given a stale, missing, ambiguous, or conflicting source or decision, the workflow directs the agent to current canonical evidence and CLI refinement before relying on the packet. Historical packets carry an explicit historical label. Matching source versions establishes byte freshness only.
- [x] #5 Use the Backlog CLI for task content and keep implementation plans in the existing start phase. Walk through the template against one Wacken acceptance example and record the verification and canonical documentation impacts.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed the template, conditional AGENTS/refinement pointers, README links and historical TASK-216 walkthrough; verified links, selected-key assertions and whitespace. Runtime checks and measurement belong to TASK-272. Documentation-only assessment stands.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Added prepared-task-template.md, linked refinement from AGENTS and story guidance, and linked task/skill guidance from README.
## Acceptance criteria validation
The template covers outcome, scope/non-goals, observable examples, code/seams, exact verification commands, source path/heading/current-byte SHA-256, preparation date and baseline, historical label, decision and approval scope, and four impacts. Fresh/stale/missing/ambiguous/conflicting paths preserve required reading and CLI operations. TASK-216 walkthrough uses the actual cross-member/festival isolation test and accepted ADR0016.
## How to test
### Automated tests
Local Markdown links exist and git diff --check passed.
### Manual validation
Compared the example to FestivalAfterRatingIsolationTest and ADR0016. The example establishes selected-key isolation; wider established/planning preservation, database and device claims require their own checks. TASK-272 will execute focused tests and measure the routes.
## TDD / BDD / approval-test evidence
Documentation checks and scenario walkthrough. No new runtime behavior.
## Architecture impact
Architecture-significant change: no. Documentation implements TASK-269 minimal scope using the current workflow and approvals. No new mandatory gate.
Approval received: user requested continuation and skill agents. Existing architecture approvals retain exact scopes.
ADR impact: none, because source-selection guidance changes no runtime or testing strategy.
## README impact
README impact: updated contributor links to task preparation and skill routing.
## Business requirements impact
Business requirements impact: none, because task preparation changes no product rule or capability.
## Diagram impact
Diagram impact: none, because runtime boundaries and relationships are unaffected.
## Commits / logical change list
Prepared-task template, conditional entry pointer, story refinement pointer and README links.
## Risks and follow-up
Hashes establish current bytes only. TASK-272 owns executed pilot evidence. Historical task acceptance criteria and history were preserved.
<!-- SECTION:NOTES:END -->
