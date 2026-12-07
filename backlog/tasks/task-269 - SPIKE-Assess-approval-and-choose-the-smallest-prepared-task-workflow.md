---
id: TASK-269
title: 'SPIKE: Assess approval and choose the smallest prepared-task workflow'
status: Done
assignee:
  - '@codex'
created_date: '2026-11-08 16:25'
updated_date: '2026-11-13 06:42'
labels: []
milestone: m-7
dependencies: []
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wacken needs a reliable way to select task context without losing authoritative requirements or reopening settled decisions. Scope this initiative before changing repository instructions or tooling. Read Oura's prepared-task-template.md, engineering-skill-compatibility.md and agent-workflow-pilot-report.md in the sibling repo as references for scoped source manifests, skill routing and measured pilots. Derive all product, testing, and approval rules from Wacken.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Record the Wacken workflow gaps, the Oura mechanics worth adapting, and the Oura domain, stack, and approval assumptions excluded from the design.
- [x] #2 Assess the proposed documentation, skill guidance, and possible validator against current Wacken ADRs and delivery governance. Compare minimal, standard, and maximum options and recommend the smallest viable scope.
- [x] #3 Record the significance decision and rationale before downstream implementation. If any change is architecture-significant, request explicit human approval in the governance format, record the decision and its scope, and keep affected implementation blocked until approval. Carry approved ADR and README obligations into the affected task.
- [x] #4 Define when a pilot finding warrants local automation. Use a manual check as the baseline and reassess approval if automation changes tooling boundaries, adds a dependency, or creates a mandatory gate.
- [x] #5 Record the review evidence and canonical README, business requirements, diagram, and ADR impacts through the Backlog CLI.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Compare the installed skill defaults and Oura references with Wacken governance and accepted ADRs. Select the smallest documentation-only option and record the significance assessment, manual pilot criteria, and impacts in Backlog.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Select minimal scope: route installed skills from AGENTS and keep canonical Wacken policies and the CLI task. Current gaps are duplicate plans and approval prompts, conflicting TDD/refactor timing, and skill review disconnected from Backlog evidence. Oura offers scoped source pointers, a skill/precedence table and manual routing exercises. Leave Oura's health, Deno, owner/provider, approval tiers, and specific stack checks in Oura.
## Acceptance criteria validation
Minimal adds documentation and a manual pilot. Standard adds structured prepared-task metadata and freshness checks. Maximum adds a validator or mandatory automation. Start minimal, with TASK-270 defining a lightweight format and TASK-272 measuring one representative change.
## How to test
Manual comparison of Oura template, compatibility reference and pilot report against Wacken AGENTS, delivery governance, and ADR-0022 (Groma), ADR-0023 (compiled boundaries), ADR-0025 (test/report evidence). No runtime change or automated test applies.
## TDD / BDD / approval-test evidence
Retain existing testing requirements and measure skill routing separately.
## Architecture impact
Documentation-only skill routing leaves runtime, tool boundaries, test strategy, CI and approval policy intact. It is not architecture-significant. Reassess before adding dependencies, changing tool boundaries or adding a required gate.
## README impact
README impact: none, because the assessment changes no setup or implemented workflow.
## Business requirements impact
Business requirements impact: none, because scope and business rules are unaffected.
## Diagram impact
Diagram impact: none, because no architecture or runtime flow changes.
## ADR impact
ADR impact: none, because existing decisions continue to govern.
## Commits / logical change list
Recorded this scope decision in Backlog before downstream edits.
## Risks and follow-up
Use a manual checklist first. Consider a read-only validator only if the pilot demonstrates recurring, mechanically detectable omissions or stale inputs that manual review misses or finds costly. Measure duplicate artifacts, repeat approvals, and missing evidence. TASK-273 remains conditional.
<!-- SECTION:NOTES:END -->
