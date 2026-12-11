---
id: TASK-281
title: 'REL: Build and validate the 3.0.1 music-link review hotfix'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-10T20:45:00Z'
updated_date: '2026-12-11T22:37:00Z'
labels:
  - release
  - android
  - music-links
milestone: m-5
dependencies:
  - TASK-276
  - TASK-277
  - TASK-278
references:
  - doc-7
  - >-
    https://github.com/DinoDeWaen/wacken/releases/tag/untagged-b52acd2ec5df0b2a6a7e
modified_files:
  - app/build.gradle
  - releases/v3.0.1.md
  - README.md
  - tools/groma/architecture-baseline.json
  - testing/test-map.json
  - app/src/androidTest/java/be/wacken/planner/SignedUpgradeInstrumentation.java
  - >-
    backlog/docs/testing/releases/doc-7 -
    Release-test-report-music-links-3.0.1-ee433906.md
priority: high
type: chore
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Deliver a signed 3.0.1/code46 update containing TASK-276, TASK-277 and TASK-278, preserving package, stable signing key and installed data. Build from a clean task-owned source checkout, record tests, artifact identity and candidate report, and complete the existing publication readiness/owner review workflow before any tag or GitHub publication. Preserve unrelated user WIP and leave unresolved TASK-266 prerequisites visible. Scope excludes relaxing verification, adding runtime provider credentials or silently accepting unrelated product defects. README and business requirements impact use canonical delivery-governance wording; no new architecture, schema or ADR is expected.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 VersionName is 3.0.1 and versionCode46; signed release APK retains be.wacken.planner and the stable release certificate.
- [ ] #2 Relevant JVM/BDD/coverage/lint, reviewed inventory and architecture gates pass with attributable evidence; focused native review and supported signed upgrade validation are recorded.
- [x] #3 A clean-source signed candidate, APK digest, release notes and Backlog report are prepared with no unrelated user changes.
- [ ] #4 Publication readiness and explicit exact-artifact owner acceptance are satisfied before tagging/uploading; unresolved prerequisites and retests are never marked passed.
- [x] #5 README, business requirements, diagram and ADR impact are recorded, and existing user work is preserved.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed fixes and review for TASK276-278; committed task-owned code, evidence and CLI archive-ID repair at b4d6e24.
2. Prepared3.0.1/code46 and reviewed Groma/inventory metadata at408b57c/ee433906; normal architecture gate passes with111components,353sources,14flows and unchanged92duplicate groups.
3. Built the clean signed candidate at ee433906, collected attributable JVM/BDD/API/coverage/lint/inventory/runner-safety and12-case scoped native evidence. Both full Android JVM variants pass325cases with0skips under local fixtures.
4. Exact published3.0/code45 ->candidate46 signed upgrade passes with all retained-data assertions. A separately built probe at f6b69557 corrects its stale expected schema12->13; failed attempt retained and candidate bytes unchanged. Candidate doc7 and local download/dashboard prepared.
5. Pending: full artifact-level nativeAPI23/API36 evidence or explicitly reviewed risk decisions, TASK246 completion, required human outcomes and exact source/APK/report owner acceptance. No tag or GitHub publication while readiness is false.
Owner-approved manual CLI lifecycle/checkpoints used; harness state untouched. No production architecture/security/schema change. Deviation: outdated probe and old-CLI archive-ID collisions required bounded test/tool metadata repairs; unrelated user WIP remained unchanged.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Signed3.0.1/code46 candidate is built, independently reviewed and available locally and as an unpublished GitHub draft. TASK276-278 are Done. Publication remains blocked; this release task stays In Progress.

## Acceptance criteria validation
AC1 complete: package be.wacken.planner, version3.0.1/code46,minAPI23, stable signer retained.
AC2 partial: all JVM/BDD/localAPI/coverage/lint/inventory/architecture checks and focused native review plus signed upgrade pass. Full artifact-level nativeAPI23/API36 acceptance is not recorded.
AC3 complete: clean source/APK, notes, digest and report doc7 prepared without unrelated changes.
AC4 pending: readiness exit1, required human outcomes and owner acceptance absent; TASK246 remains In Progress.
AC5 complete: README/business requirements and impact notes updated, user work preserved.

## How to test
### Automated tests
Clean APK source ee433906c8018ad8e3a4b63f773f0328ded327ad. Attributable records: .local/music-links-3.0.1-release/.local/testing-evidence.
Domain69/application184/infrastructure33 pass. Ordinary executableBDD67 pass. Full Android JVM debug325 and release325 pass with zero skips using real disposable PostgreSQL/PostgREST fixtures. Creation16 API cases pass; rating SQL/HTTP contracts pass. Coverage, lint, eight inventory tests, runner controls and normal Groma gate pass.
Focused native music-review suite:12cases pass on API36. This is framework control activation, not physical-device touch accuracy or complete native release acceptance.
Signed upgrade record16b916e9-f6da-4385-a4c5-9e5b3a4a4fec tests the exact APK, baseline45 rejected before update, install-r46 passes and preserves cached metadata, auth, festivals, ratings/history, corrections, pending data and startup. Probe provenance is .local/release/upgrade-probe-3.0.1.json; source f6b69557c291c78078e68fa5fb996e4839a56938. Eight upgrade-runner safety fixtures pass. Earlier failed probe and skipped/collection-error attempts remain recorded.
### Manual validation
Owner outcomes remain Not run. Install the candidate over the stable-key app without uninstalling; review the reported music controls, unavailable-choice reasons, refinement feedback and provider setup help. Record actual outcomes against doc7. No owner decision is inferred from automation or the general release request.

## TDD / BDD / approval-test evidence
The original warning failed the provider regression, missing guidance failed JVM coverage, and baseline refinement failed native lookup continuation; repaired behavior passes. Application verification/ambiguity/no-overwrite invariants are unchanged and protected. Existing executableBDD stays green. The probe-only schema expectation repair followed its real failed exact-APK upgrade and retains an independent target13 assertion and all original retention checks.

## Architecture impact
Architecture-significant change: no. Existing providers, native review, signed distribution and migration code remain unchanged in responsibility.
Approval received: owner agreed on2026-12-10 to manual CLI tracking/checkpoints with the inactive harness untouched. No hook activation claim.
ADR impact: none, because no architectural decision changed.

## README impact
README impact: updated music-review guidance, provider setup ownership and prepared3.0.1 notes link.

## Business requirements impact
Business requirements impact: updated Workflow11c in the fix tasks; release packaging adds no further business behavior.

## Diagram impact
Diagram impact: updated existing review component Code ownership only. Relationships/flows unchanged; external baseline proposal reviewed before accepting exact ownership/count deltas. Known scanner limitations and92duplicate fingerprints retained.

## Commits / logical change list
b4d6e24 fixes;408b57c/ee433906 versioned candidate/inventory;f6b69557 test-probe repair. The APK remains built from ee433906 with unchanged production bytes. Later task/report closure commits are documentation only.

## Risks and follow-up
APK .local/release/wacken-3.0.1.apk. SHA256 a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55. Stable certificate SHA256 ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Build record527e10aa-5154-44f7-92c6-06dd35570cad.
Candidate music-links-3.0.1-ee433906; report doc7. Local review http://127.0.0.1:18765/ serves the exact verified APK; localhost download digest was checked. Readiness is false: full nativeAPI23/API36 artifact evidence missing,50required human outcomes pending, TASK246 unfinished and ownerAccepted=false. No release tag or publication performed. An explicitly requested unpublished GitHub draft and its assets are now uploaded; readiness remains false. TASK266 remains In Progress. Do not equate signed candidate creation or closed music defects with release acceptance.
The original unrelated modified/untracked user files match saved content hashes; no destructive reset/stash or broad staging was used. CLI1.55 doctor repaired only the archived276/277 collision to279/280, preserving active defect IDs. Broader document-ID warnings were not changed.

Owner explicitly requested a GitHub draft for the prepared3.0.1 candidate. This authorizes unpublished draft creation and asset upload only; publication readiness, TASK246, full native artifact acceptance and exact-owner review remain open. Target the APK source ee433906c8018ad8e3a4b63f773f0328ded327ad, retain stable-key APK bytes, and verify the uploaded download before reporting availability.
## GitHub draft requested by owner
On2026-12-11 the owner explicitly requested a draft version. Created https://github.com/DinoDeWaen/wacken/releases/tag/untagged-b52acd2ec5df0b2a6a7e with tagName v3.0.1, draft=true, targetCommitish ee433906c8018ad8e3a4b63f773f0328ded327ad and latest=false. No release tag was created; published v3.0 remains the stable release.
Attached app-release.apk, SHA256SUMS, release-validation.json, release-test-report.md and upgrade-evidence.zip. Downloaded all five assets through GitHub CLI and verified each against its local SHA256. The downloaded APK remains a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55. Receipt retained at .local/release/github-draft-3.0.1/github-receipt.json.
This draft request does not accept or defer publication gates. TASK281 remains In Progress; TASK246, broader artifact-level native evidence and exact owner acceptance remain outstanding.
<!-- SECTION:NOTES:END -->
