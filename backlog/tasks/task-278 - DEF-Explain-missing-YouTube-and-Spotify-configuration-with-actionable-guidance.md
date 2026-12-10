---
id: TASK-278
title: >-
  DEF: Explain missing YouTube and Spotify configuration with actionable
  guidance
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-09 16:32'
updated_date: '2026-12-10 20:45'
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
- [ ] #1 Given an unconfigured provider, then review explains its supported setup/recovery path and whether the reviewer or app distributor must act.
- [ ] #2 Given configuration guidance or a help action, then it leads to accurate supported instructions and clearly explains if runtime configuration is unsupported.
- [ ] #3 Given unavailable providers, then the screen distinguishes availability from identity verification and explains public-source discovery without promising verified results.
- [ ] #4 Given configured, unconfigured and failed-provider states, then each has accurate guidance without exposing credentials or preventing valid public-source review.
- [ ] #5 Regression tests favor lower application/presentation levels with minimal targeted emulator validation; manual reproduction and retest steps are recorded.
- [ ] #6 README and business requirements impact are recorded using canonical delivery-governance wording and affected review/troubleshooting instructions are updated.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Use approved manual Backlog CLI checkpoints and inspect existing build-time provider setup; retain optional public discovery.
2. Add failing provider-adapter JVM cases for unconfigured/configured/failing states, plus pure setup-help content coverage.
3. Explain in the review warnings and an always-available setup-help dialog that the app maintainer supplies configuration in a build; no runtime Settings or provider sign-in is available. Keep public source verification independent and expose no credentials.
4. Update setup/review documentation, run focused JVM tests plus one final native review suite, then validate and package 3.0.1/code46 with the stable signing key.
Standard existing presentation/adapter boundaries; no new provider, dependency, credential storage, backend or verification rule. README and requirements updated; ADR/architecture unchanged.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Owner approved manual CLI checkpoints on 2026-12-10; harness remains untouched. Existing optional Spotify client credentials and YouTube API key are build configuration, not user settings. TASK276/277 implementation validation is retained pending the final batch build and native checks.

Release-tool compatibility: Backlog1.55 doctor verified and repaired duplicate archive IDs using doctor --fix --yes only. Active music defects TASK276/277 preserved; historical archived band-detail/export records renumbered279/280. CLI verified no duplicate task IDs remain. Existing historical reference wording remains historical and current defect references retain their intended active IDs. Unrelated existing document-ID warnings and cross-branch diagnostics were not modified. Full JVM/BDD/lint passes; 12 native review cases pass. New content helper is owned by the existing review-screen Groma component via CLI combine, no new architectural responsibility.
<!-- SECTION:NOTES:END -->
