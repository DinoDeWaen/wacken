---
id: TASK-271
title: 'DOC: Resolve conflicts between Wacken guidance and existing engineering skills'
status: Done
assignee:
  - '@codex'
created_date: '2026-11-08 16:25'
updated_date: '2026-11-13 06:43'
labels: []
milestone: m-7
dependencies:
  - TASK-269
documentation:
  - backlog/docs/engineering-skill-compatibility.md
modified_files:
  - backlog/docs/engineering-skill-compatibility.md
  - AGENTS.md
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Contributors need to reuse installed TDD, debugging, review and refinement skills without sacrificing Wacken's delivery gates. Provide one concise compatibility reference linked from the relevant workflow trigger. Use Wacken project guidance and the installed skill versions as evidence. The existing skills stay in use.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Record each selected skill's trigger, required Wacken inputs, and actual conflicting clauses with source and version evidence. State which instruction applies and what the agent should do in each conflict.
- [x] #2 TDD keeps Wacken's red → green → refactor cycle, required behavior and boundary checks, and legacy characterization. Reuse documented approved seams within their scope and seek a decision only for a genuinely unresolved seam or changed approval scope.
- [x] #3 Debugging uses a symptom-reaching failing reproduction and relevant regression evidence. If no valid seam is available, record the limitation and apply Wacken's decision and closure gates.
- [x] #4 Review resolves the baseline and Backlog acceptance criteria from available evidence, retains separate Standards and Spec assessments, and applies Wacken's review checklist and validation package. Refinement gathers available facts first and uses the existing grilling skill for unresolved decisions.
- [x] #5 Walk through one Wacken scenario per skill, including how an applicable prior approval is reused and when a material change reopens it. Record walkthrough results, guidance ownership, and canonical documentation impacts.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Compared installed skill clauses, wrote the compatibility reference and examples, added an AGENTS trigger, and verified documentation links and routing against Wacken gates. No runtime, tooling, or policy changes.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Added a focused AGENTS trigger and a compatibility reference for Superpowers 7.0.1 and mattpocock-skills 1.3.2.
## Acceptance criteria validation
Reviewed ten examples in the reference against the installed clauses and project guidance. Settled work stays in the CLI plan. Existing approved test seams and rating ownership are reused within scope. A material persistence or ownership change reopens the affected decision and follows the architecture approval gate. Legacy CSV refactoring uses passing characterization. Imported-band crash evidence must reach the approval path. PR review retains distinct Standards and Spec assessments.
## How to test
git diff --check passed. A Python documentation check passed for the AGENTS entry link, five guidance links, whitespace, ten scenario routes, and approval wording. Manual walkthroughs reviewed the examples as documentation, with no application execution.
## TDD / BDD / approval-test evidence
Documentation only. Existing red/green/refactor, BDD, characterization and boundary obligations govern future runtime changes.
## Architecture impact
Routing only. Existing boundaries, CI, tools, testing strategy and approval policy continue to apply. No approval required for this documentation change.
## README impact
README impact: none, because the contributor routing is discoverable in AGENTS and product setup, commands and implemented behavior are unaffected.
## Business requirements impact
Business requirements impact: none, because the guidance changes no product rule or scope.
## Diagram impact
Diagram impact: none, because no runtime flow or ownership changes.
## ADR impact
ADR impact: none, because no architecture decision or testing strategy changes.
## Commits / logical change list
Added the compatibility reference, linked it from AGENTS, and recorded the checks. Worktree changes only.
## Risks and follow-up
Recheck affected clauses after plugin upgrades. TASK-272 owns the representative pilot, which is separate from these documentation walkthroughs.
<!-- SECTION:NOTES:END -->
