---
id: TASK-284
title: 'REL: Prepare signed 3.0.3 draft with automatic CSV identity reuse'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-12 19:49'
updated_date: '2026-12-12 19:52'
labels:
  - release
  - android
dependencies: []
modified_files:
  - app/build.gradle
  - releases/v3.0.3.md
  - README.md
  - testing/test-map.json
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Prepare a new unpublished GitHub draft containing completed TASK-283, so upper/lower-case CSV matches reuse existing bands without individual links. Preserve existing3.0.1/3.0.2 drafts. Use3.0.3/code48 with the stable signing key, same package and API23 minimum. No publication, official tag, main merge, new backend/schema or matching-policy change is authorized by this draft request. Retain known broad native/human/publication blockers visibly; no waiver or owner acceptance is implied. Follow release-process.md and delivery-governance.md. Continue documented manual Backlog CLI checkpoints without altering the earlier rejected inactive-hook state.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Release metadata and README identify version3.0.3/code48 and the completed case-insensitive CSV reuse/skip behavior; earlier drafts remain unchanged.
- [ ] #2 A fresh signed release APK is built from clean recorded source; package, minimum SDK, stable signer, v1/v2 signatures and SHA256 are verified.
- [ ] #3 Relevant JVM/BDD/lint/architecture, focused local/group review native checks and real festival-creation regression evidence are recorded, with skipped/unrun or known failing broad gates stated explicitly.
- [ ] #4 A supported same-signer signed upgrade is verified with isolated fixture data, or any unavailable upgrade evidence is explicitly recorded as a publication blocker.
- [ ] #5 A distinct source/APK-bound candidate report is generated with human acceptance pending and publication readiness evaluated without bypass.
- [ ] #6 A new GitHub release is verified as draft with the exact source target, signed APK, checksum and validation/report evidence; downloaded APK matches the local digest and signature, with no official tag or publication.
- [ ] #7 README, business requirements, diagram and ADR impact are recorded using canonical wording, and the final task contains the complete delivery validation package.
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
Architecture-significant change: no. User explicitly requests a new draft release after TASK-283 completion. Prepare3.0.3/code48 so it updates earlier3.0.2/code47 builds. Existing3.0.1/3.0.2 drafts stay unchanged. No publication, official tag or main merge. Continue documented manual CLI checkpoints; do not modify/reset prior rejected harness history or claim hook enforcement.

Reviewed app/build.gradle change is version metadata only (3.0.2/code47→3.0.3/code48); lintDebug static contract is unchanged. Updated that reviewed source digest. No product behavior, business requirements, diagrams, ADR, schema or dependency changes in this packaging task.
<!-- SECTION:NOTES:END -->
