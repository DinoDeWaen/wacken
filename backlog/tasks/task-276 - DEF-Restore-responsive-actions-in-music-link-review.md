---
id: TASK-276
title: 'DEF: Restore responsive actions in music-link review'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-09 13:12'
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
  - musiclinksreviewactivity
  - doc-7
modified_files:
  - app/src/androidTest/java/be/wacken/planner/MusicLinksReviewAndroidTest.java
  - app/src/test/java/be/wacken/planner/MusicLinksReviewContentTest.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewContent.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java
  - README.md
  - backlog/docs/business-requirements.md
priority: high
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Owner reports on 2026-12-09 that music-link review buttons do not respond, preventing band music linking. In Search missing music links, search Burning Witches and try source, refine, save and reject actions. Identify the failing subset during reproduction. Enabled actions must perform their labeled operation with visible feedback; disabled actions must explain prerequisites. Preserve verification, ambiguity and no-overwrite safeguards. Separate from TASK-246 imported-band linking and TASK-247 optional preview. Proof: backlog/assets/music-links-2026-12-09/review-controls.png and provider-configuration.png. Screenshots show empty known links, unverified namesake candidates and provider warnings; tap failure is owner-reported, not independently reproduced. Installed version/device/API are unconfirmed; supplied candidate was 3.0/code45. Related release gate: TASK-266.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given an enabled review action, when activated, then its labeled operation occurs with visible success or recoverable failure feedback.
- [x] #2 Given verified identity and required acknowledgement, when approved, then only eligible missing links are saved; unverified, ambiguous or stale candidates and existing links remain protected.
- [x] #3 Given unavailable actions, then the reason and a valid next step are visible; refine and reject operate on the current band without unintended saves.
- [x] #4 Regression tests favor lower application/presentation levels with minimal targeted emulator validation; reproduction and retest steps are recorded.
- [x] #5 README and business requirements impact are recorded using canonical delivery-governance wording and affected instructions are updated.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Diagnosed silent refinement, off-screen outcomes and missing prerequisites; source listener dispatch was valid.
2. Added JVM guidance and native control regressions, implemented immediate single-band refinement and visible band-local outcomes.
3. Verified full JVM/BDD/coverage/lint,12 native review cases, clean signed3.0.1 build and exact-APK signed upgrade.
4. Updated docs, recorded limitations and task-owned commit. Owner-approved manual CLI lifecycle used; harness state untouched. No architecture-significant change. Deviation: native input draft was repaired and replaced by stable framework control activation; physical-touch proof is not claimed.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Refinement now immediately checks the selected artist identifier for that band only. Save/reject outcomes appear beside the affected band and scroll into view; approval prerequisites and recoverable source-opening failure are visible. Existing source listeners were already registered; no global dead-listener defect was established.

## Acceptance criteria validation
AC1: native source dispatch, refinement, rejection and save regression passes. AC2: application approval-time verification/no-overwrite guards unchanged and tested. AC3: adjacent approval help and band-local outcomes implemented. AC4: JVM guidance and native wiring coverage recorded; owner-device retest steps below. AC5: README and Workflow11c updated.

## TDD / BDD / approval-test evidence
The retained native draft initially failed before product assertions due to input/monitor issues; it was corrected to normal native control activation with an HTTPS intent filter. The unchanged baseline then failed at the refinement lookup wait, and the patched APK passed. Presentation guidance began red with missing behavior, then passed. Existing verification/ambiguity/cancellation safeguards remain covered.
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
