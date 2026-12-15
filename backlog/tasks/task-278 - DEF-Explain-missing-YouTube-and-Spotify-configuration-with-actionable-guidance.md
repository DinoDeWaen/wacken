---
id: TASK-278
title: >-
  DEF: Explain missing YouTube and Spotify configuration with actionable
  guidance
status: Done
assignee:
  - '@codex'
created_date: '2026-12-09 16:32'
updated_date: '2026-12-11T08:51:00Z'
labels:
  - android
  - music-links
  - owner-reported
  - release-quality
milestone: m-5
dependencies: []
references:
  - backlog/assets/music-links-2026-12-09/review-controls.png
  - backlog/assets/music-links-2026-12-09/provider-configuration.png
  - verifiedmusiclinksprovider
  - musiclinksreviewactivity
  - doc-7
modified_files:
  - app/src/test/java/be/wacken/planner/VerifiedMusicLinksProviderTest.java
  - app/src/test/java/be/wacken/planner/MusicLinksReviewContentTest.java
  - app/src/androidTest/java/be/wacken/planner/MusicLinksReviewAndroidTest.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewContent.java
  - app/src/main/java/be/wacken/planner/VerifiedMusicLinksProvider.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java
  - README.md
  - backlog/docs/business-requirements.md
  - >-
    groma/systems/wacken/containers/android-application/components/musiclinksreviewcontent.md
  - >-
    groma/systems/wacken/containers/android-application/components/musiclinksreviewactivity.md
  - testing/test-map.json
  - >-
    backlog/archive/tasks/task-276 -
    US-014-Band-detail-rating-screen-with-music-links.md
  - >-
    backlog/archive/tasks/task-277 -
    US-Export-all-band-ratings-CSV-from-settings.md
  - >-
    backlog/archive/tasks/task-279 -
    US-014-Band-detail-rating-screen-with-music-links.md
  - >-
    backlog/archive/tasks/task-280 -
    US-Export-all-band-ratings-CSV-from-settings.md
priority: medium
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
The owner sees Spotify is not configured; public identity sources are still checked and YouTube is not configured; public identity sources are still checked, but cannot find where to configure them. Search missing music links for Burning Witches to inspect these messages. Explain the supported setup or recovery path, who can perform it, and which discovery remains available. If configuration belongs to the distributor/build rather than the end user, say so plainly. Do not invent a runtime settings page, expose provider secrets or weaken identity verification. Owner report dated 2026-12-09; Burning Witches, Search missing music links. Proof: backlog/assets/music-links-2026-12-09/review-controls.png and provider-configuration.png. Screenshots show empty known links, unverified Swiss/US namesakes and provider warnings; tap failure is reported, not independently reproduced. Installed version/device/API are unconfirmed; supplied candidate was 3.0/code45. Related: TASK-266 release gate. Separate from TASK-246 imported-band linking and TASK-247 optional link preview.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given an unconfigured provider, then review explains its supported setup/recovery path and whether the reviewer or app distributor must act.
- [x] #2 Given configuration guidance or a help action, then it leads to accurate supported instructions and clearly explains if runtime configuration is unsupported.
- [x] #3 Given unavailable providers, then the screen distinguishes availability from identity verification and explains public-source discovery without promising verified results.
- [x] #4 Given configured, unconfigured and failed-provider states, then each has accurate guidance without exposing credentials or preventing valid public-source review.
- [x] #5 Regression tests favor lower application/presentation levels with minimal targeted emulator validation; manual reproduction and retest steps are recorded.
- [x] #6 README and business requirements impact are recorded using canonical delivery-governance wording and affected review/troubleshooting instructions are updated.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Confirmed optional provider credentials are build configuration within existing adapters.
2. Added red provider-message regression and configured/failing state tests; added pure help-copy and native help interaction coverage.
3. Implemented warnings and expandable inline help, retaining public checks and verification. Deviation: inline help replaces the provisional dialog wording; no new screen/runtime credential settings were added.
4. Updated docs, reviewed test inventory and existing Groma ownership; full checks, clean signed build and exact-APK upgrade pass.
5. Repaired only conflicting archived task IDs via Backlog1.55 doctor, preserving active276/277; historical references remain historical. Owner-approved CLI/manual checkpoints; no harness reset or enforcement claim.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Provider warnings now identify the app maintainer and configured-update recovery path. Expandable YouTube and Spotify setup help is available before searching and explains that Settings has no runtime setup/sign-in. Public identity checks remain available and configuration never substitutes for verification. No credential values are displayed.

## Acceptance criteria validation
AC1-3: adapter warnings and visible setup help explain ownership, supported build-time configuration, public sources and independent verification. AC4: configured/unconfigured/failing-provider JVM cases pass; failures suggest retry and do not expose transport details. AC5: lower-level tests and native help-open/close case pass. AC6: README and Workflow11c updated.

## TDD / BDD / approval-test evidence
missingProviderConfigurationNamesTheMaintainerAndKeepsPublicEvidence failed on the original warning, then passed with the guidance. Configured-provider and transport-failure cases remain distinct. Pure setup-help content and native expand/collapse coverage pass.
BDD-style task examples are covered through the native/application boundaries; existing executable BDD remains green.

## How to test

### Automated tests
Final clean candidate source: ee433906c8018ad8e3a4b63f773f0328ded327ad.
Run ./gradlew test qaTest :app:lintDebug with JDK21. Domain69, application184 and infrastructure33 pass; Android JVM debug/release each325 cases now pass without skips under real local fixtures; earlier ordinary runs had16 opt-in skips; executable ordinary BDD67 cases pass. Coverage, lint, reviewed inventory and the unsuppressed Groma gate pass.
Run sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.MusicLinksReviewAndroidTest on an isolated emulator: all12 cases pass. This uses native framework control activation, not owner-device touch measurement.
Attributable records: .local/music-links-3.0.1-release/.local/testing-evidence. Native record b75493a8-6d68-4b37-8fd1-38320002461a; signed-build record527e10aa-5154-44f7-92c6-06dd35570cad.

### Manual validation
Owner-device execution is not claimed. Open Settings/Admin/Find music links or a band review; search Burning Witches, inspect identity evidence and unavailable-choice reasons. Refine the intended artist identifier and observe a fresh lookup. For a genuinely verified result, select it, toggle evidence acknowledgement and save only eligible missing links; reject proposals and observe the outcome beside that band. Open and close YouTube and Spotify setup help. Unverified results must remain unsaveable.

## Architecture impact
Architecture-significant change: no. Existing native adapter and optional provider boundaries, ADR0015 verification and persistence behavior retained. Approval received: owner agreed on2026-12-10 to manual CLI tracking/checkpoints while the inactive harness state remains untouched. No hook-enforcement claim.
ADR impact: none, because no architecture or verification-policy decision changed.

## README impact
README impact: updated verified music-review instructions and provider setup guidance.

## Business requirements impact
Business requirements impact: updated Workflow11c with immediate refinement, visible outcomes, disabled-choice explanations and setup ownership.

## Diagram impact
Diagram impact: updated existing musiclinksreviewactivity Code ownership to include its presentation-copy helper; authored relationships and flows are unchanged.

## Commits / logical change list
b4d6e24 implements TASK276-278; 408b57c and ee433906 prepare the versioned candidate and reviewed metadata. No unrelated user changes were staged.

## Risks and follow-up
Signed candidate: .local/release/wacken-3.0.1.apk, version3.0.1/code46, minAPI23, package be.wacken.planner, SHA256 a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55.
Stable signer ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f matches the published3.0 baseline. Exact-APK signed45->46 upgrade passes with retained fixture data; record16b916e9-f6da-4385-a4c5-9e5b3a4a4fec. The independent probe at f6b69557 corrects its stale Room12 target assertion to13, with all retention checks intact; failed attempt retained and APK bytes unchanged.
Candidate report doc-7 is not owner-accepted. TASK266/TASK246 and publication requirements remain separate. Owner installed version/device is unconfirmed; unverified Burning Witches results may correctly remain blocked. Festival-wide viewport/selection preservation has code review and existing application coverage, without a new dedicated physical-device journey.
Final real-API completion: creation16 SQL/API cases pass (07cea191-77c0-4d13-bf4b-acb7d3ad34f8); rating SQL/HTTP contracts pass (90a843d6-26de-4b20-ac52-01edd0106e6e). Full debug325/325 and release325/325 pass with zero skips, records d9691245-caf2-44e3-99e8-6db652417ae3 and9b51c6b8-856f-4cc9-9b5d-f2289eb41af3. Earlier skipped and failed attempts remain visible.
<!-- SECTION:NOTES:END -->
