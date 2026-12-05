---
id: TASK-273
title: 'CHORE: Add a read-only prepared-task check if the pilot justifies it'
status: Done
assignee:
  - '@codex'
created_date: '2026-11-08 16:25'
updated_date: '2026-12-05 09:11'
labels: []
milestone: m-7
dependencies:
  - TASK-272
documentation:
  - backlog/docs/agent-workflow-pilot-report.md
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Use the pilot decision to determine whether a small local validator is worthwhile. Limit automation to objective packet checks. If the pilot favors manual verification, record that decision and the reproducible manual check as this task's outcome.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Link the pilot evidence and record the automation decision before coding. Recheck architecture significance and obtain explicit human approval before any significant tooling or workflow change.
- [x] #2 If justified, provide a local read-only check that reports missing required manifest data, missing sources, and changes against current repository bytes, including uncommitted edits. Diagnostics distinguish fresh, stale, missing, and historical examples and explain how to resolve each.
- [x] #3 The check reads only expected local inputs. It performs zero task, source, or architecture edits, and its success output describes only objective checks. Scope, semantic conflicts, and authorization are reviewed against current sources and decision records.
- [x] #4 If implemented, record red and green test evidence for fresh, stale, missing, historical, and malformed inputs, the outcome for a representative Wacken packet, and the manual resolution of a matching-source semantic conflict.
- [x] #5 Document the exact check or manual verification steps, maintainer and update trigger. Record canonical documentation impacts and actual validation results in Backlog.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Reviewed TASK-272 and selected the manual path. Recorded exact hash/heading/approval checks, five-case/probe evidence, maintainer and refresh triggers. Conditional validator implementation and red/green criteria are inapplicable to this outcome. No tooling change or new architecture decision.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Selected the manual verification outcome permitted by this task, based on TASK-272. The single pilot adds about 6.5% declared reading overhead and provides no measured repeated errors or saved effort to justify a generic validator.
## Acceptance criteria validation
AC1: decision recorded from the pilot before proposing tooling. No tooling boundary, dependency or mandatory gate changes.
AC2 and AC4: conditional implementation branches do not activate under the manual decision.
AC3: the manual check reads local sources; task corrections use the existing Backlog CLI. Any result states current-byte freshness separately from semantic scope and consent.
AC5: steps, maintainer and update triggers follow below and in the linked pilot report/template.
## How to test
### Automated tests
Reused the executed TASK-272 fixed experiment and field/heading/deleted-entry controls. No production validator implementation or new test suite.
### Manual validation
1. Read current AGENTS and backlog task <id> --plain.
2. Resolve each manifest path and exact heading. Run shasum -a 256 on the named current local source files, including uncommitted bytes.
3. Compare digests; for missing/stale/ambiguous entries read canonical sections, inspect changes and repair task context through backlog task edit.
4. Read Read Me First plus affected business rules and inspect accepted ADR status, exact approval evidence and scope. Matching bytes alone do not approve conflicting content.
5. Keep historical observations labelled historical. Reuse approval only within its actual scope.
6. Assign, inspect and add the CLI plan, then run applicable behavior/boundary checks and close with the full delivery-governance package.
The report's five routing cases and three negative probes make this path reproducible. Source conflicts need human/agent meaning review.
## TDD / BDD / approval-test evidence
Manual workflow decision with existing experiment evidence. No new behavior implemented.
## Architecture impact
Architecture-significant change: no. No validator, required gate or dependency added.
Approval received: continuation authorized by user. Reassess significance if a future proposal changes tools, dependencies or gates.
ADR impact: none, because existing workflow/architecture decisions remain authoritative.
## README impact
README impact: none, because the documented manual path uses already linked task guidance and existing commands.
## Business requirements impact
Business requirements impact: none, because no product scope or business behavior changes.
## Diagram impact
Diagram impact: none, because no runtime/ownership changes.
## Commits / logical change list
Backlog records the manual outcome and reproducible verification steps.
## Risks and follow-up
Repository maintainers own template/routing, task refiners own current manifests. Refresh when source bytes/headings, task scope, approval scope or plugin versions change. Consider a read-only validator only if repeated real-task observations show worthwhile objective omissions/freshness failures. Preserve pilot snapshots as historical evidence.
<!-- SECTION:NOTES:END -->
