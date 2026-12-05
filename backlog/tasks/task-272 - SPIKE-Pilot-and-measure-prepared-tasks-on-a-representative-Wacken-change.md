---
id: TASK-272
title: 'SPIKE: Pilot and measure prepared tasks on a representative Wacken change'
status: Done
assignee:
  - '@codex'
created_date: '2026-11-08 16:25'
updated_date: '2026-12-05 09:47'
labels: []
milestone: m-7
dependencies:
  - TASK-270
  - TASK-271
documentation:
  - backlog/docs/agent-workflow-pilot-report.md
modified_files:
  - backlog/docs/agent-workflow-pilot/fixtures.json
  - backlog/docs/agent-workflow-pilot/run.py
  - backlog/docs/agent-workflow-pilot/results.json
  - backlog/docs/agent-workflow-pilot-report.md
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Prove the workflow is usable before considering automation. Use at least one representative Wacken Backlog task and preserve its original acceptance criteria and history. Deliver reusable examples and evidence that another contributor can reproduce.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Provide a usable example grounded in a named Wacken task, with actual source paths and sections, independently checkable acceptance examples, and focused commands verified against current repo entry points. Label snapshots of completed work historical and preserve them as evidence.
- [x] #2 Exercise repeatable fresh, stale, missing, and conflicting scenarios. Record fixtures or example inputs, expected and actual outcomes, and commands or manual checks. Include a conflict with matching source versions so the pilot demonstrates that content integrity cannot settle scope or approval.
- [x] #3 Measure the current Wacken reading route and prepared route for the same task and stages using explicit read sets and reproducible counts. Include packet and selected skill loads or report them separately, label proxies, disclose excluded code, tool output, chat/system overhead and discovery reads where applicable, and distinguish fresh use from repair work.
- [x] #4 Record whether objective checks save enough effort or avoid enough errors to justify a read-only validator, with a documented manual path either way.
- [x] #5 Publish verification evidence, limitations and canonical documentation impacts via the CLI. Identify who owns the template, skill guidance and examples, and when to refresh each.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed historical fixture, five-case/probe experiment, equal-mandatory-readset measurements and retained results/report. Recorded working-tree compilation failure and successful committed-source 163-test application run. Recommends manual path; no runtime changes, architectural decision or mandatory gate. Measurements are declared text proxies only.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Published a historical TASK-216 prepared example, fixed five-case experiment, retained JSON observations and report. Original TASK-216 criteria/history remain intact.
## Acceptance criteria validation
Fixtures name actual source paths/headings/hashes, exact scoped-rating expectations and test entrypoints. Fresh/stale/missing/historical cases matched expected technical results; matching-byte conflict was manually rejected against ADR0016. Three invalid-field/heading/manifest probes passed. Both readsets retain the same mandatory sections and separately include packet/template and selected skills.
## How to test
### Automated tests
python3 backlog/docs/agent-workflow-pilot/run.py passed. git diff --check passed.
Current working-tree :application:test --rerun-tasks failed at compileTestJava with four errors in the pre-existing untracked AtomicBandLinkingUseCaseTest (missing gateway and constructor). No test result claimed for that tree.
A disposable git archive of 4a4862f88188b413164396ade4bac299cfe499da passed :application:test --rerun-tasks --no-daemon --max-workers=2 with Java21 and Android SDK configured, including the coverage gate. JUnit XML: 163 tests, 33 suites, zero failures/errors/skips; five in FestivalAfterRatingIsolationTest.
### Manual validation
ADR0016 reviewed for conflict rejection, approval scope and historical status. Matching hashes do not authorize semantic scope changes.
## TDD / BDD / approval-test evidence
Historical regression execution and experiment controls only. No new runtime behavior or retroactive TDD claim.
## Architecture impact
Architecture-significant change: no. Fixed experiment introduces no required development gate, runtime dependency or tooling boundary.
Approval received: user requested continuation; accepted rating architecture reused within its historical scope.
ADR impact: none, because no architectural decision changes.
## README impact
README impact: none, because optional evidence adds no required setup or command; task/template navigation is already linked.
## Business requirements impact
Business requirements impact: none, because the pilot changes no product rule.
## Diagram impact
Diagram impact: none, because boundaries and responsibilities are unaffected.
## Commits / logical change list
Historical fixture, fixed experiment, retained observations, measurement and application verification report.
## Risks and follow-up
Declared text-load proxies are 184015 ordinary vs 196015 prepared characters including equal selected skills, about 6.5% extra. Actual agent tokens, discovery, code/tool/chat overhead and latency excluded explicitly. No proven savings or general error-rate estimate. Recommend manual path for TASK-273. Maintainers own template/runner/routing, refiners own current manifests; preserve historical observations and refresh affected current sources after changes.

Independent final Standards and Spec role reviews found no actionable issues. Both reran the fixed experiment. Current manifest correctly becomes STALE after agent-guidance edits; retained snapshot and counts remain historical.
<!-- SECTION:NOTES:END -->
