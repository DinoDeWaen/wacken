---
id: TASK-281
title: 'REL: Build and validate the 3.0.1 music-link review hotfix'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-10T20:45:00Z'
updated_date: '2026-12-11 08:16'
labels:
  - release
  - android
  - music-links
milestone: m-5
dependencies:
  - TASK-276
  - TASK-277
  - TASK-278
modified_files:
  - app/build.gradle
  - releases/v3.0.1.md
  - README.md
  - tools/groma/architecture-baseline.json
  - testing/test-map.json
  - app/src/androidTest/java/be/wacken/planner/SignedUpgradeInstrumentation.java
priority: high
type: chore
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Deliver a signed 3.0.1/code46 update containing TASK-276, TASK-277 and TASK-278, preserving package, stable signing key and installed data. Build from a clean task-owned source checkout, record tests, artifact identity and candidate report, and complete the existing publication readiness/owner review workflow before any tag or GitHub publication. Preserve unrelated user WIP and leave unresolved TASK-266 prerequisites visible. Scope excludes relaxing verification, adding runtime provider credentials or silently accepting unrelated product defects. README and business requirements impact use canonical delivery-governance wording; no new architecture, schema or ADR is expected.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 VersionName is 3.0.1 and versionCode46; signed release APK retains be.wacken.planner and the stable release certificate.
- [ ] #2 Relevant JVM/BDD/coverage/lint, reviewed inventory and architecture gates pass with attributable evidence; focused native review and supported signed upgrade validation are recorded.
- [ ] #3 A clean-source signed candidate, APK digest, release notes and Backlog report are prepared with no unrelated user changes.
- [ ] #4 Publication readiness and explicit exact-artifact owner acceptance are satisfied before tagging/uploading; unresolved prerequisites and retests are never marked passed.
- [ ] #5 README, business requirements, diagram and ADR impact are recorded, and existing user work is preserved.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Use owner-approved manual CLI lifecycle tracking; keep inactive harness state unchanged. Review fixes committed at b4d6e24 and preserve unrelated WIP.
2. Bump 3.0.1/code46 and add truthful release notes. Validate reviewed inventory, Groma ownership and scanner diagnostic changes without suppressing gates.
3. Commit task-owned release metadata, create a clean validation checkout at that exact commit, rerun attributable required checks and build a signed release with the existing keychain key.
4. Verify package/version/certificate/digest; validate retained-data signed upgrade against the exact published3.0 baseline using the isolated emulator; generate the Backlog candidate report and publication readiness result.
5. Close the three fix tasks after shared signed-build evidence. Keep release publication pending any unmet prerequisites, human retests and exact-report owner acceptance; do not fabricate these or publish a tag early.
No architecture-significant change: existing build/signing/distribution and verification rules retained. README/release notes updated; business behavior documented in fix tasks. Known risk: TASK266 release gate still lists unfinished TASK246 and human acceptance requirements.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Owner authorized fixes and a new release, and explicitly agreed 2026-12-10 to manual CLI checkpoints without touching broken harness state. Signed candidate preparation is authorized; exact-artifact owner acceptance must still follow the existing release gate. Code review found no correctness issues; viewport/festival-specific and physical-touch evidence limits remain documented.

Reviewed external Groma proposal from b4d6e24: only MusicLinksReviewContent ownership added to existing musiclinksreviewactivity; authored meaning, relationships, flows, pins and exceptions unchanged. All92 duplicate fingerprints identical; no missing sources. Operations/tokenized/invocations increase by9/6/56; existing info-only missing external facts+12 and unresolved-call facts+38, with diagnostic categories/counts unchanged and compiled/lint gates passing. Independent read-only reviewer regenerated semantic projection and candidate exactly; validate(snapshot,candidate) has no errors. These aggregate scanner facts are retained limitations, not new runtime/compiler failures. Accepted only the reviewed ownership/count deltas; no gate suppression or blanket refresh.

Clean-source evidence exposed one mapping change from the version bump: app/build.gradle is an explicit lint/static-contract source in test-map. Reviewed diff contains only version45/3.0 ->46/3.0.1, with no runner/dependency change; updated only its reviewed digest. Existing failed collection attempt is retained. Final evidence will be recollected on the completed source commit rather than relabeling older runs.

Signed candidate built clean at ee433906, SHA256 a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55, stable signer retained, package be.wacken.planner,3.0.1/code46,min23. First exact-APK upgrade attempt failed only at stale probe assertion Candidate migrated to Room12; actual current WackenDatabase annotation and accepted MIGRATION12_13 require13. Updating only the test expectation to13; baseline seed remains12, before-update versionCode rejection and every preservation assertion remain. Failed upgrade record d81de6d2-f1b1-47ed-a954-a28a835abc2f is retained. The candidate APK will not be rebuilt or relabeled: a separately identified fixed probe will test these exact existing bytes.

Reviewed probe mapping: system-upgrade level and release-tooling feature unchanged; only the independent expected candidate schema12->13 assertion changed. Updated its test-map digest after source review. No target production APK, migration or schema code changed.
<!-- SECTION:NOTES:END -->
