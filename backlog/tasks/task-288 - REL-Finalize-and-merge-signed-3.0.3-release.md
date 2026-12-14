---
id: TASK-288
title: 'REL: Finalize and merge signed 3.0.3 release'
status: To Do
assignee:
  - '@codex'
created_date: '2026-12-14 16:15'
updated_date: '2026-12-14 16:18'
labels:
  - release
  - android
dependencies: []
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want the signed 3.0.3 release fully validated and merged to main so that the completed case-insensitive CSV import fix reaches the supported release branch. Scope: diagnose and fix existing CI failures on codex/release-3.0.3-draft; rerun complete CI; complete candidate-bound automated and manual evidence, defect retests and owner acceptance; re-evaluate readiness; then merge through a green pull request. Preserve the existing 3.0.3 APK identity unless code changes require a fresh exact-source candidate. Do not waive skipped or failed gates, fabricate physical-device outcomes, or publish/tag until readiness passes. User explicitly authorized merge on 2026-12-14; this supersedes TASK-284's earlier no-merge scope, but not the release validation gates.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 The Cucumber failure-propagation CI check passes and its failure control is still proven by the negative-path test.
- [ ] #2 API 36 and API 23 instrumentation gates pass on the final source, with no unexplained failures or skipped required tests.
- [ ] #3 All full candidate-required suites and regression gates pass with exact source-bound evidence, including real API, signed upgrade, and required native checks.
- [ ] #4 The candidate report records required manual outcomes and blocking defect retests without unresolved blockers.
- [ ] #5 The named release owner explicitly accepts the exact source, APK, and report; publication-readiness exits successfully without override.
- [ ] #6 The release pull request targets main and all required CI checks pass before merge.
- [ ] #7 The merge to main is verified and the release task contains the complete validation package.
- [ ] #8 README impact: none, because this task completes validation and integration of the already-documented 3.0.3 release scope.
- [ ] #9 Business requirements impact: none, because this task does not change product behavior or scope.
- [ ] #10 Diagram impact: none, because this task changes no architecture or workflow boundaries.
- [ ] #11 ADR impact: none, because this task makes no architecture-significant decision.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Inspect CI failure logs and reproduce the Cucumber failure-propagation and API 23/36 instrumentation failures on the isolated 3.0.3 source; inspect TASK-246 and the exact candidate report for all outstanding release blockers.\n2. Add/adjust focused regression tests first for any code or workflow defects; preserve existing release behavior and avoid architecture/dependency changes.\n3. Fix only proven root causes, recording changed paths immediately through the Backlog CLI. Run relevant JVM/BDD/lint/coverage/architecture and both API instrumentation checks, then all required release/API/upgrade gates.\n4. Regenerate candidate-bound evidence if source or APK changes; resolve candidate test-map gaps, required manual results and blocking defect retests; record the exact named owner decision and run readiness without override.\n5. Create a PR to main, wait for every required CI check to pass, merge only when the full delivery validation package is complete, and verify main contains the merge.\nDepth: full release validation due signing, persistence, real API, Android and publication boundaries. Design: preserve existing hexagonal architecture; no architecture-significant change is planned. If root-cause remediation needs an architecture or dependency change, stop for approval. Legacy behavior: use existing regression coverage and add characterization before any refactor. Risks: stale candidate evidence, missing physical-device or owner acceptance, unrelated dirty primary checkout, test fixture/auth configuration and stable signer continuity. README impact: none, because release scope is already documented and this task only validates/integrates it. Business requirements impact: none, because product scope and behavior stay unchanged. Diagram impact: none, because architecture and workflows do not change. ADR impact: none, because no architecture decision is planned.
<!-- SECTION:PLAN:END -->
