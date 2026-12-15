---
id: TASK-246
title: 'DEF: Fix band linking and the reported Halestorm crash'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-23 09:22'
updated_date: '2026-12-14 19:41'
labels:
  - android
  - band-linking
  - regression
  - release-3.1
milestone: m-4
dependencies: []
references:
  - bandlinkreviewactivity
  - reviewimportedbandlinksusecase
  - wackendatabase
  - apprepositories
  - banddetailactivity
  - supabasemasterdataclient
  - confirmedbandlinkrepository
  - supabaseconfirmedbandlinkrepository
  - roomconfirmedbandlink
  - roomconfirmedbandlinkdao
  - confirmedbandlink
  - confirmedbandlinkcommand
modified_files:
  - README.md
  - app/src/androidTest/java/be/wacken/planner/BandLinkingAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/persistence/ConfirmedBandLinkDatabaseTest.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/BandDetailActivity.java
  - app/src/main/java/be/wacken/planner/BandLinkReviewActivity.java
  - app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java
  - app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java
  - app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLink.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLinkDao.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupEntryDao.java
  - app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java
  - app/src/test/java/be/wacken/planner/SupabaseMasterDataClientTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/ConfirmedBandLink.java
  - >-
    application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkCommand.java
  - >-
    application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java
  - >-
    application/src/main/java/be/wacken/planner/application/LinkImportedBandUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewImportedBandLinksUseCase.java
  - >-
    application/src/test/java/be/wacken/planner/application/ImportedBandLinkingUseCaseTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/ConfirmedBandLinkingUseCaseTest.java
  - backlog/docs/business-requirements.md
  - scripts/verify-rating-state.sh
  - testing/test-map.json
  - backend/flyway/sql/V022__atomic_confirmed_band_link.sql
  - backend/flyway/tests/confirmed_band_link.sql
  - backend/flyway/tests/confirmed_band_link_api.py
  - backlog/decisions/0031-atomic-imported-band-link-confirmation.md
  - tools/groma/architecture-baseline.json
  - >-
    groma/systems/wacken/containers/android-application/components/apprepositories.md
  - >-
    groma/systems/wacken/containers/android-application/components/banddetailactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandlinkreviewactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/reviewimportedbandlinksusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasemasterdataclient.md
  - >-
    groma/systems/wacken/containers/android-application/components/wackendatabase.md
  - >-
    groma/systems/wacken/containers/android-application/components/confirmedbandlink.md
  - >-
    groma/systems/wacken/containers/android-application/components/confirmedbandlinkcommand.md
  - >-
    groma/systems/wacken/containers/android-application/components/confirmedbandlinkrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomconfirmedbandlink.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomconfirmedbandlinkdao.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabaseconfirmedbandlinkrepository.md
priority: high
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
User reports that linking appears to do nothing and that trying to link Halestorm crashes the app. These are reported symptoms, not independently confirmed findings yet. Validate the actual Settings link-bands flow, reproduce the Halestorm case and record the cause before fixing it.

As a festival attendee reviewing imported bands, I want an approved link to complete safely, visibly identify the linked canonical band and stop appearing as unresolved in later linking reviews, so I can trust the result and avoid repeating completed work.

In scope: reproduce and fix the ineffective/crashing linking action, truthful progress/success/failure feedback, persistent visible linked status and exclusion of successfully linked entries from the next unresolved review. An empty review should explain that no bands need linking. Preserve existing explicit identity approval, canonical reuse, metadata protection, member/festival ratings, history and pending-operation guarantees. No automatic fuzzy linking or broader identity-policy redesign.

Business requirements impact: updated during implementation for persistent visible linked state and resolved-review eligibility. README impact: updated user-visible linking behavior or documented canonical no-impact rationale for unchanged instructions. Assess architecture impact before coding; significant changes require explicit human approval and ADR handling.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The reported no-effect linking action and Halestorm crash are validated on the actual native flow; reproduction steps, observed outcome and crash/error evidence are recorded, with a failing regression for the confirmed cause before the fix.
- [x] #2 Given an imported band and an explicitly approved existing-band match, when linking succeeds, then the action completes without a crash, the intended canonical relationship is persisted and the user receives clear success feedback naming the linked band.
- [x] #3 Given a successfully linked band, then its linked state and canonical target are visibly identifiable in the relevant band context and remain correct after leaving and reopening the screen or restarting the app.
- [x] #4 Given a persisted successful link, when the user next opens the unresolved link-bands review, then that entry is excluded; remaining unlinked entries remain available, and an empty review explains that no bands need linking.
- [x] #5 Given cancellation, offline/remote failure or a rejected/conflicting link, then the app does not falsely show success or hide unresolved work; it preserves existing data and offers appropriate recovery without duplicate operations.
- [x] #6 Approved linking preserves existing canonical identity, metadata, member/festival rating, history and pending-work rules; native regressions cover Halestorm, visible linked state and review exclusion in both appearances, with relevant boundary tests where affected.
- [x] #7 README and business requirements document the changed visible linking/review behavior using canonical impact wording; architecture impact is assessed and the complete delivery validation package is recorded before merge.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reproduce the Settings-to-link-review Halestorm case on API 36; capture the original NetworkOnMainThreadException and red native regression.
2. With release-owner approval, implement a dedicated application port and command/result, authenticated atomic RPC with durable immutable receipt and retry replay, additive Room persistence, and only-after-ack local lineup update.
3. Add application, PostgREST/PostgreSQL and Room/device boundary regressions; preserve metadata, ratings and existing full-lineup behavior for unrelated callers.
4. Update README, business requirements, C4 architecture records and ADR; refresh reviewed test inventory.
5. Run application/unit/lint/release build, API 36 linking and Room migration instrumentation, real PostgreSQL/PostgREST and inventory checks; record API 23 in the broader release matrix under TASK-288.
6. Record the validation package and close criteria through Backlog CLI.
Deviation: API 23 was not available locally and remains a required TASK-288 release CI gate; it is not claimed as passed.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Implemented authenticated, atomic per-band confirmation. The app persists an operation before the remote request, reuses its operation ID and payload on retry, and updates the Room lineup only after a matching server acknowledgement. Confirmed links remain visible after reopening and no longer appear in unresolved review. Existing full-lineup persistence remains for unrelated callers. Server receipts snapshot the original names so replay survives later canonical renames.

## Acceptance criteria validation

- #1 Reproduced Settings > Link imported bands > Halestorm > Link selected match on API 36. The pre-fix red regression recorded `android.os.NetworkOnMainThreadException` from the synchronous remote write. The fixed path runs remotely off the UI thread, retains its operation through recreation, and reports recoverable failure without losing unresolved work.
- #2 Authenticated RPC and native success flow verify the selected canonical target, matching acknowledgement, and named success state.
- #3 Room close/reopen and recreated detail-screen checks verify persisted target identity and visible linked label.
- #4 Review use-case and native checks verify confirmed entries are excluded and the empty review explains that no unresolved links need review.
- #5 Native offline/controlled failure and PostgreSQL/PostgREST conflict, replay, mismatch and membership tests verify no false confirmation or duplicate write; server tests preserve lineup and metadata on rejection.
- #6 Boundary tests cover existing opinion preservation, conflicting lineup target, retries, rotation, both appearances, and Room migration/reopen. API 36 native flow passed. API 23 remains in the release matrix tracked by TASK-288.
- #7 README and business requirements updated; architecture approval recorded; ADR and Groma component records/relationships added; test map refreshed.

## How to test

### Automated tests

- `./gradlew :application:test :app:testDebugUnitTest :app:lintDebug :app:assembleRelease` — passed.
- `sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.BandLinkingAndroidTest` — 3 API 36 native tests passed.
- `ANDROID_SERIAL=emulator-5554 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=be.wacken.planner.persistence.ConfirmedBandLinkDatabaseTest` — 2 Room migration/reopen tests passed.
- `sh scripts/verify-rating-state.sh` — passed, including real PostgreSQL and PostgREST link authorization, atomicity, concurrent replay, durable receipt, renamed-name replay and member isolation.
- `python3 scripts/tests/test_testing_inventory.py` — 8 tests passed.
- `git diff --check HEAD` — passed. Pinned Groma scan ran twice; the second scan created no new components.

### Manual validation

Automated native execution only; no human appearance review or production database operation is claimed. API 23, signed-upgrade, exact release candidate acceptance and publication readiness are tracked by TASK-288.

## TDD / BDD / approval-test evidence

The actual Halestorm native flow failed before the change with NetworkOnMainThreadException. The retained regression now passes through the real Activity and verifies failure recovery, background execution, retry safety, success visibility and review exclusion. Application, Room, PostgreSQL and PostgREST tests exercise the approved behavior boundaries. No new Cucumber acceptance-completeness claim is made.

## Architecture impact

- Architecture-significant change: yes.
- Approval received: release owner approved the standard atomic per-band linking proposal on 2026-12-14 before implementation.
- ADR: created `backlog/decisions/0031-atomic-imported-band-link-confirmation.md`; no fuzzy linking, global identity merge or rating/history migration was added.

## README impact

README impact: updated user-visible confirmed-link and unresolved-review behavior and the Android C4 container description.

## Business requirements impact

Business requirements impact: updated BR-108 with explicit per-band acknowledgement, conflict rules and persistent review eligibility.

## Diagram impact

Diagram impact: updated Groma component ownership, descriptions and relationships for the application port, authenticated adapter, Room receipt and Activity wiring.

## ADR impact

ADR impact: created ADR 0031 for the approved atomic confirmation and replay boundary.

## Commits / logical change list

Implemented the dedicated confirmed-link application contract, Supabase adapter/RPC migration, retry and Room ledger, UI acknowledgement, automated boundaries, testing inventory, README/business requirements and Groma/ADR documentation. The completed changes are committed on the release branch before starting unrelated release-gate remediation.

## Risks and follow-up

The additive SQL migration must be included in backend deployment. API 23 and exact candidate-bound release gates remain outstanding under TASK-288; this task makes no publication-readiness claim. No production data was changed.

## Architecture gate evidence

The first semantic review found three unconnected value/persistence records and five newly surfaced similar-code groups. I added the real use/ownership relationships and retained the small record/constructor and endpoint-specific projection patterns after inspecting their callers and behavior; each group now has a specific rationale and evidence in the reviewed baseline. The scanner count increase reflects the newly added Java source and its expected unresolved external/framework references. The pinned Groma semantic gate passed with 0 errors: 117 components, 359 owned source files, 14 flows, 94 reviewed duplicate groups, and 0 components created across both repeatability scans. The Groma gate test suite passed 27 tests.

Architecture commits: 39dd694 (relationships) and ee34090 (reviewed baseline). Implementation commit: 08815cc.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Completed approved atomic imported-band linking with acknowledged, durable state and replay-safe recovery. All TASK-246 acceptance criteria are checked and the delivery validation package is recorded. Release-specific API 23 and candidate gates remain tracked under TASK-288.
<!-- SECTION:FINAL_SUMMARY:END -->
