---
id: TASK-245
title: 'DEF: Keep the rating row in place when a rating is clicked'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-23 09:16'
updated_date: '2026-10-27 18:04'
labels:
  - android
  - ux
  - regression
  - release-3.1
milestone: m-4
dependencies: []
references:
  - mainactivity
modified_files:
  - app/src/androidTest/java/be/wacken/planner/CriticalFlowsAndroidTest.java
  - app/src/main/java/be/wacken/planner/MainActivity.java
priority: medium
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
User-reported defect after release3.0: clicking a rating makes the row jump to the top. This disrupts reading and consecutive rating work.

As an attendee, I want the row and scroll position to stay stable when I select a rating, so I can continue without finding my place again.

Reproduce the reported interaction on the affected native screen before selecting a fix; the exact screen and root cause have not yet been independently confirmed. Preserve the visible position and existing ordering when the edited row remains eligible for the active filter, including subsequent refresh/save feedback. Legitimate removal by an active filter should keep a sensible nearby scroll anchor.

Scope is the unwanted jump and its regression coverage. Rating values, member/festival scope, save/sync semantics and existing filter rules must remain unchanged. Business requirements impact: none, because this restores existing context-retention behavior without changing business rules. Assess README and architecture impacts during implementation using delivery-governance.md.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given a scrolled rating view and a visible row that remains eligible for the current filter, when its rating is clicked or changed, then the row keeps its position and the view does not jump to the top.
- [x] #2 Given the same interaction, when local save feedback or a later refresh/sync acknowledgement arrives, then the visible position stays stable and only the intended scoped rating is changed without duplicate writes.
- [x] #3 Repeated rating changes and reset retain stable context in both Dark and Light; active search/filter rules continue to work, and legitimate filtered-out rows leave a sensible nearby scroll position.
- [x] #4 A failing native regression reproduces the reported jump before the fix, passes afterward, and implementation notes document the actual affected screen and repeatable manual steps.
- [x] #5 README and business requirements impacts use canonical delivery-governance wording; the complete validation package is recorded before merge.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reproduced the real active-festival overview jump with a failing native pixel-offset assertion (-37 expected, 0 observed); confirmed red before the production edit.
2. Removed only the two save-time pending-scroll calls in MainActivity. Existing detail-return restoration, alphabetic ordering, filtering, scoped persistence and synchronization remain intact. No legacy restructuring or new production code/dependency.
3. Added two native Given/When/Then regression flows: repeated edits to a second visible row with exact write auditing and delayed durable acknowledgement rendering; Unrated removal with nearby viewport retention and the existing detail Reset, in Dark and Light. All 32 critical native tests passed on isolated Android 36; test, qaTest and lintDebug passed.
4. Deleted the previous local release APK, verified the existing keystore, built a fresh signed release APK and recorded source/artifact evidence and manual reproduction steps. Reviewed impacts against existing retained-state requirements and ADR0024.
Final architecture assessment: not architecture-significant; no approval or ADR required. Standard native behavior-test depth. README/business requirements/diagram impact: none, existing context-retention contract restored.
Deviations: the default AVD held a signed installation, so used an isolated temporary data directory. Android first-boot services initially crashed; restarted this task-owned emulator. An unrelated emulator was present, so deployed and ran instrumentation using explicit emulator-5554 serial rather than the single-device smoke wrapper. No unrelated emulator or signed app was removed. Delayed acknowledgement is simulated in Room and passed through the real sync renderer; no live Supabase mutation. Production/test files committed as 51aec6263f2796192c8fb91a5ffcf88337a7e16a.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Fixed the confirmed active-festival Bands overview jump. Saving a rating reused the detail-return scroll helper, which explicitly moved the edited row to the top. Removed only the pending-scroll assignment and restore call from successful inline saves. Detail-return restoration, alphabetical ordering, filtering and rating persistence are unchanged.

## Acceptance criteria validation

- AC1: native regression holds the first visible row and exact pixel offset while editing the second visible row below the top.
- AC2: repeated 4/2/5 clicks produce exactly one database insert per click for the intended band/member/festival. A persisted SYNCED acknowledgement rendered through the actual loadBandList callback path preserves the viewport and creates no extra writes. The unrelated fixture band and after-ratings remain unchanged.
- AC3: both Dark and Light cover repeated edits, search and Unrated filtering, removal of a newly rated row with the following band kept nearby, and the existing detail Reset-to-zero followed by retained overview context.
- AC4: native red before the fix: expected pixel offset -37, observed 0 (1 failure, 6.264 seconds). Same original test after the two-line fix: OK (1 test), 21.891 seconds. Expanded tests: OK (2 tests), 30.577 seconds. Full critical class: OK (32 tests), 205.907 seconds.
- AC5: validation and impact package below; no merge or publication performed.

## How to test

### Automated tests

- JDK21: ./gradlew :app:assembleDebug :app:assembleDebugAndroidTest test qaTest :app:lintDebug — BUILD SUCCESSFUL, 113 tasks, 33 seconds. Includes existing JVM boundary/coverage gates and Android unit suites.
- On an isolated emulator with airplane mode enabled and Wi-Fi disabled: sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.CriticalFlowsAndroidTest.
- This run used explicit serial-scoped installation and instrumentation because an unrelated task had emulator-5558 connected: adb -s emulator-5554 install --no-streaming -r for app-debug.apk and app-debug-androidTest.apk, then adb -s emulator-5554 shell am instrument -w -r -e class be.wacken.planner.CriticalFlowsAndroidTest be.wacken.planner.test/be.wacken.planner.NativeUiTestRunner. Actual target: owned Android36 emulator, /private/tmp/wacken-task245-avd. Raw final output: /private/tmp/wacken-task245-native.txt; OK (32 tests).
- Focused methods: overviewRatingKeepsScrolledRowAndOffsetInBothAppearances and ratingFilteredRowKeepsNearbyContextAndResetStaysUnratedInBothAppearances.
- git diff --check passed.
- Deleted the previous local release APK as required, verified the existing stable keystore, then ./gradlew :app:assembleRelease with Keychain-backed signing variables — BUILD SUCCESSFUL, 53 tasks, 1m8s. apksigner verify passed with v1/v2 signatures and one signer.
- Fresh local artifact: app/build/outputs/apk/release/app-release.apk; SHA256 f9d96020e0c3ccffe61a2e4bc251b818511ec3b018ad9478b0fc17dba32df11c. Signer SHA256 ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. This task rebuild retains version3.0/code45; it is not a published3.1 candidate or an upgrade release.

### Manual validation

Repeatable steps: open Bands with enough lineup entries to scroll; keep All bands or search matching multiple entries; scroll so an editable row sits below the first visible row; click4, then2, then5. Confirm the row stays in place and Saved on this device feedback appears. Switch appearance and repeat. Under Unrated, rate a row and confirm only that row leaves while a nearby band remains visible. Open the rated band detail, Reset, and return; confirm zero remains unrated. Reopen/refresh and confirm stored scoped values. These interactions were exercised by native automation; no physical-device or human usability session is claimed.

## TDD / BDD / approval-test evidence

Red/green bug-fix loop used the real Activity, ListView and native rating controls. Given a scrolled 30-band lineup, When ratings change or acknowledgement is rendered, Then row/offset and scoped writes remain stable. Given Unrated, When a band receives a value, Then it leaves the filter without losing nearby context; Reset persists zero. Existing critical native tests characterize detail return, recreation, appearance, scoped reset, archive read-only controls and navigation. No legacy structural refactor or approval snapshot was needed. The original red assertion is the meaningful failure control; removing only the save-time scroll calls made it green.

## Architecture impact

- Architecture-significant change: no. Existing Android presentation state only; no new boundaries, ports, dependencies, schemas or business rules.
- Approval received: not required under delivery-governance.md for this local view-state repair.
- ADR: ADR0024 retained screen-state responsibility and ADR0016 rating semantics remain in force.
- Groma task links record both changed files and mainactivity. Architecture ownership/relationships are unchanged, so no map curation or semantic baseline update was required.

## README impact

README impact: none, because this restores the already documented retained Bands context and leaves setup, commands, architecture and public rating rules unchanged.

## Business requirements impact

Business requirements impact: none, because this restores existing context-retention behavior and preserves all member/festival scope, filter and rating rules.

## Diagram impact

Diagram impact: none, because components, ownership and interactions are unchanged.
ADR impact: none, because this applies existing presentation-state decisions without a new architecture decision.

## Commits / logical change list

- Source commit: 51aec6263f2796192c8fb91a5ffcf88337a7e16a on codex/milestone-3-1-rating-row. Two production-line deletions and two native regression flows with fixtures/write auditing.
- Exact validated source SHA256: MainActivity.java 97aa95e41b35973700a2cbaf5a082bd2eaca0a458acf1fbe5de77e1646a5a923; CriticalFlowsAndroidTest.java b5f20a267b7bf9baf05002079a10abf3ab9365f979638f904217df994080ddf0. Build/test ran against this content before the source commit; no code changed afterward.
- Task plan, acceptance and validation updates are managed through Backlog CLI. Unrelated pre-existing workspace changes remain separate.

## Risks and follow-up

Native validation used Android36; API23, the complete repository instrumentation suite and live Supabase were not rerun for this UI-only fix. A delayed acknowledgement was simulated in Room and rendered through the same method as the successful sync callback. Physical/human validation remains unmeasured. The default emulator contained a signed APK, so its app/data were preserved; temporary emulator first boot suffered system-service failures before a resource-limited restart. Only emulator-5554 was operated; the unrelated emulator was left alone. Remaining milestone tasks246 and247 are separate work. No new provider, data migration, version bump, PR merge or release publication occurred.
<!-- SECTION:NOTES:END -->
