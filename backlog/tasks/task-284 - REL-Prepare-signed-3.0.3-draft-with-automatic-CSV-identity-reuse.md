---
id: TASK-284
title: 'REL: Prepare signed 3.0.3 draft with automatic CSV identity reuse'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-12 19:49'
updated_date: '2026-12-13 13:12'
labels:
  - release
  - android
dependencies: []
modified_files:
  - app/build.gradle
  - releases/v3.0.3.md
  - README.md
  - testing/test-map.json
  - >-
    backlog/docs/testing/releases/doc-10 -
    Release-test-report-v3.0.3-task284-draft1.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Prepare a new unpublished GitHub draft containing completed TASK-283, so upper/lower-case CSV matches reuse existing bands without individual links. Preserve existing3.0.1/3.0.2 drafts. Use3.0.3/code48 with the stable signing key, same package and API23 minimum. No publication, official tag, main merge, new backend/schema or matching-policy change is authorized by this draft request. Retain known broad native/human/publication blockers visibly; no waiver or owner acceptance is implied. Follow release-process.md and delivery-governance.md. Continue documented manual Backlog CLI checkpoints without altering the earlier rejected inactive-hook state.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Release metadata and README identify version3.0.3/code48 and the completed case-insensitive CSV reuse/skip behavior; earlier drafts remain unchanged.
- [x] #2 A fresh signed release APK is built from clean recorded source; package, minimum SDK, stable signer, v1/v2 signatures and SHA256 are verified.
- [x] #3 Relevant JVM/BDD/lint/architecture, focused local/group review native checks and real festival-creation regression evidence are recorded, with skipped/unrun or known failing broad gates stated explicitly.
- [x] #4 A supported same-signer signed upgrade is verified with isolated fixture data, or any unavailable upgrade evidence is explicitly recorded as a publication blocker.
- [x] #5 A distinct source/APK-bound candidate report is generated with human acceptance pending and publication readiness evaluated without bypass.
- [x] #6 A new GitHub release is verified as draft with the exact source target, signed APK, checksum and validation/report evidence; downloaded APK matches the local digest and signature, with no official tag or publication.
- [x] #7 README, business requirements, diagram and ADR impact are recorded using canonical wording, and the final task contains the complete delivery validation package.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Prepare new3.0.3/code48 draft metadata from completed TASK-283; preserve earlier drafts and current matching/rating/persistence rules. Update app/build.gradle, releases/v3.0.3.md, README and the reviewed version-file test mapping through CLI file checkpoints.
2. Commit clean exact source and run JVM/BDD/coverage/ArchUnit/debug+release Android unit/lint and reporting checks. Run affected local/group native review checks and real festival creation serially to avoid shared Gradle outputs. Retain known broad native/human publication blockers without waiver; draft only.
3. Build a fresh signed release APK with the existing keychain-backed stable key, record source/build identity and verify signature/package/minSdk/version/digest. Verify the supported signed upgrade using new explicit emulator data files and the existing fixture probe; do not uninstall or wipe an existing installation.
4. Generate a distinct candidate report with human acceptance pending, evaluate readiness without bypass and package source/validation/checksum/upgrade evidence.
5. Push source branch, create an unpublished GitHub draft targeting exact build source, upload signed APK and evidence, download and verify assets, then finalize task validation and completion through CLI.
Depth: minimal release packaging; no behavior/architecture/dependency/schema/API change. README release-note link required; business/diagram/ADR impacts none except release evidence. Manual Backlog CLI checkpoint handover remains as documented under TASK-283; prior inactive-hook state is not reset or represented as enforced. Risks: known release-wide native failures, missing human/API23 acceptance, source/artifact mismatch and signing continuity.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Created a separate unpublished Wacken Planner 3.0.3/code48 GitHub draft containing TASK-283 automatic case-insensitive CSV reuse/skip. Earlier drafts remain unchanged. Exact clean build source: 4dce7b8c20a3e12821290682c876e34051ed4199. No main merge, official tag or publication.

## Validation

Fresh stable-key signed APK: be.wacken.planner; minSdk23; v1/v2 verification passed. APK SHA256: 4c2d7aa880733d359f46ba364a94946e4b81c69d91a2b495f044818e5b13ecfc. Signer SHA256: ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Clean build collector: 8dddb1c6-ec51-47d3-bef2-330d469ea685.

Serial Gradle validation passed: domain69, application197, infrastructure33, BDD70; Android debug/release325 each with16 existing opt-in skips; coverage/ArchUnit and lintDebug passed. Groma semantic/repeatability gate passed;27 fixture tests and31 reporting tests passed. These direct Gradle checks were not ingested as individual collector suite records, so the generated report correctly retains missing attributable-suite labels.

Focused local CSV/group canonical-review API36 native13 passed (debug installation, not complete signed-candidate coverage), record30881655-8478-4222-8918-bb8244fa2603. Real festival creation passed, record0dd51714-ae87-4c4a-9650-a6187358862b. Signed fixture-only published3.0/code45 to3.0.3/code48 upgrade passed with negative control and preserved auth, metadata, canonical identity, ratings/history and pending work; recordd747b691-8802-481a-b170-3630bfe354d7. Existing user installations were not wiped.

Candidate v3.0.3-task284-draft1 generated as doc-10 with exact build/APK binding and human acceptance Not accepted. Publication readiness evaluated false without override: candidate-attributed suite gaps, human/API23 acceptance and TASK-246 remain. Prior broad API36 failures remain unwaived (9 full-run failures; isolated candidate/baseline shared2). No new physical-device/human acceptance claimed.

## Delivery and impact

Draft: https://github.com/DinoDeWaen/wacken/releases/tag/untagged-76b184ff8a6296200d99. Assets: signed APK, SHA256SUMS, release-validation.json, release-test-report.md, readiness.json, groma-validation.json and upgrade-evidence.zip. Source target remains exact clean build SHA; later task/report commits are evidence only.

README impact: updated release-note link for3.0.3.
Business requirements impact: none, because this task only packages completed TASK-283 behavior; its requirements updates are already committed.
Diagram impact: none, because release metadata and evidence do not change architecture or workflows.
ADR impact: none, because no new architecture, dependency, persistence, API or identity-rule decision is introduced.

Manual Backlog CLI checkpoints used under the documented prior-task handover. Earlier inactive/rejected harness state was not reset; actual hook enforcement is not claimed. Draft completion does not assert publication readiness or owner acceptance.

Final remote verification: downloaded APK SHA256 matches the clean local build; downloaded SHA256SUMS is byte-identical; APK v1/v2 verification passed. GitHub reports isDraft=true, exact target4dce7b8c20a3e12821290682c876e34051ed4199 and all seven assets uploaded. Remote refs/tags/v3.0.3 is absent. Draft-scope acceptance criteria complete; publication remains blocked as documented.
<!-- SECTION:NOTES:END -->
