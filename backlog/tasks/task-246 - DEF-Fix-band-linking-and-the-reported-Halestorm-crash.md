---
id: TASK-246
title: 'DEF: Fix band linking and the reported Halestorm crash'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-23 09:22'
updated_date: '2026-10-29 12:02'
labels:
  - android
  - band-linking
  - regression
  - release-3.1
milestone: m-4
dependencies: []
references:
  - bandlinkreviewactivity
modified_files:
  - app/src/androidTest/java/be/wacken/planner/BandLinkingAndroidTest.java
  - app/src/main/java/be/wacken/planner/BandLinkReviewActivity.java
  - backlog/docs/release-3.1-linking-safety-proposal.md
  - testing/test-map.json
  - >-
    app/src/test/java/be/wacken/planner/BandLinkReviewActivityRegressionTest.java
  - README.md
  - backlog/docs/business-requirements.md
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
- [ ] #1 The reported no-effect linking action and Halestorm crash are validated on the actual native flow; reproduction steps, observed outcome and crash/error evidence are recorded, with a failing regression for the confirmed cause before the fix.
- [ ] #2 Given an imported band and an explicitly approved existing-band match, when linking succeeds, then the action completes without a crash, the intended canonical relationship is persisted and the user receives clear success feedback naming the linked band.
- [ ] #3 Given a successfully linked band, then its linked state and canonical target are visibly identifiable in the relevant band context and remain correct after leaving and reopening the screen or restarting the app.
- [ ] #4 Given a persisted successful link, when the user next opens the unresolved link-bands review, then that entry is excluded; remaining unlinked entries remain available, and an empty review explains that no bands need linking.
- [ ] #5 Given cancellation, offline/remote failure or a rejected/conflicting link, then the app does not falsely show success or hide unresolved work; it preserves existing data and offers appropriate recovery without duplicate operations.
- [ ] #6 Approved linking preserves existing canonical identity, metadata, member/festival rating, history and pending-work rules; native regressions cover Halestorm, visible linked state and review exclusion in both appearances, with relevant boundary tests where affected.
- [ ] #7 README and business requirements document the changed visible linking/review behavior using canonical impact wording; architecture impact is assessed and the complete delivery validation package is recorded before merge.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Standard treatment: reproduce the actual Settings-to-link-review Halestorm flow with native regression and capture its exact failure before diagnosis or fix.
2. Inspect affected UI, existing application linking/review and repository boundaries; preserve canonical identity, metadata, ratings and pending data. Assess architecture before implementation; no new persistence/API/policy boundary without explicit approval.
3. Add failing behavioral tests for confirmed defect, persisted linked context, unresolved-review exclusion and failure/cancellation. Implement the smallest safe fix with BDD/TDD and existing adapters.
4. Validate focused application/JVM/native regressions in both appearances, inventory mapping, lint and fresh local release APK. Update README/business requirements and canonical validation package; assess diagram/ADR impact.

Completed slice: reproduced the native Settings/Halestorm crash, added two device regressions with red/green, moved approval to a retained background operation, protected duplicates/back navigation, passed application/JVM/native/inventory/lint/build checks and documented the partial state. No architecture boundary was changed. Remaining work is gated on explicit approval of the concrete standard proposal: backlog/docs/release-3.1-linking-safety-proposal.md. The discovered destructive multi-request full-lineup write cannot satisfy failure preservation; do not mark Done or publish 3.1 before the approved atomic correction, durable visible target and review exclusion are completed.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Native reproduction: scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.BandLinkingAndroidTest enters Settings > Link imported bands > Halestorm > Link selected match using disposable offline fixtures. Initial harness needed an explicit RESUMED lifecycle wait; corrected run fails with android.os.NetworkOnMainThreadException on API36. No production database or data touched. Ranked checks: synchronous remote write in click handler, uncaught remote failure, and resolved links still eligible for review. Investigating persistence safety before choosing the full correction.

## Validated crash correction (partial task)

Approval now uses a retained background operation, with progress and recoverable unconfirmed-write feedback. While busy, native controls and back navigation cannot start another approval or discard the pending result. Recreation observes the existing operation without replaying it. The failure message does not claim that the legacy server sequence rolled back.

## Acceptance criteria validation

The actual Settings/Halestorm approval path was reproduced on Android API36 and failed with NetworkOnMainThreadException before the correction. The exception passes through SupabaseMasterDataClient, SyncingFestivalLineupRepository, LinkImportedBandUseCase and the Activity click handler. The same path is now green. Full task criteria remain unchecked: successful atomic persistence, durable linked context and unresolved-review exclusion are not implemented or validated. TASK247 has not started.

## How to test

### Automated tests

Native command: sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.BandLinkingAndroidTest. Two tests pass: actual signed-in offline approval and controlled slow failure with UI-thread assertion, duplicate-click prevention, back navigation and retained recreation. A second red/green cycle exposed and corrected abandoning an in-flight write through Back to settings. Fixture data, auth and appearance preferences are restored.
JDK21 complete application tests, Android JVM debug tests, lintDebug and assembleRelease pass. The first filtered application invocation passed its linking cases but failed the global coverage threshold because it ran only that class; the complete application rerun passes the unchanged coverage gate.
All six inventory controls pass; the new native source is reviewed as native-device / band-linking, with explicit failure-only scope. The obsolete variable-name assertion was replaced by actual native wiring coverage; remaining static UI checks stay classified static-contract. git diff --check passes.

### Manual validation

Native automated execution only, on API36. No human appearance review, API23 run, successful backend link, signed upgrade, owner acceptance or publication is claimed. The local release APK is a build validation artifact only.

## TDD / BDD / approval-test evidence

The native regression captured the actual crash before implementation. Additional retained-operation/back-navigation behavior followed red/green. Tests express the observable approval/failure/recreation behavior through real Activities; existing linking application tests remain green. No new Cucumber acceptance-completeness claim is made for this unfinished story.

## Architecture impact

Architecture-significant change in the completed slice: none; threading and retained native state stay inside the existing Android adapter, using the existing use case and repository interfaces. The remaining persistence repair IS architecture-significant and is not implemented. See backlog/docs/release-3.1-linking-safety-proposal.md for minimal, standard and maximum options, impact and acceptance checks. Standard is recommended: a targeted authenticated atomic operation, stable request replay and acknowledged linked state. Approval is still required for its new port/API/transaction/persistence contracts. No production data or schema was changed.

## README impact

README impact: updated the partial 3.1 correction and explicit release-blocking persistence limitation.

## Business requirements impact

Business requirements impact: updated BR107/108 progress, unresolved failures, durable visible acknowledgement and completed-review exclusion; implementation status explicitly remains partial.

## Diagram impact

Diagram impact: none, because the completed native correction preserves existing ownership and collaboration boundaries. The proposed new collaboration must be documented after approval.

ADR impact: none, because no new architecture has been implemented. Record the proposed transaction/acknowledgement decision after human approval.

## Commits / logical change list

Native crash/failure/recreation regression, retained off-thread approval and navigation protection, reviewed inventory mapping, README/requirements progress and concrete safety proposal. A partial fix commit preserves this work without closing the task.

## Risks and follow-up

Release3.1 remains incomplete. SupabaseMasterDataClient.saveFestivalLineup currently DELETEs the whole lineup before resolving bands and POSTing replacements in separate requests; subsequent failure cannot roll back the deletion. Existing direct-write permissions also differ for ordinary members and platform administrators. The UI fix alone must not be presented as safe completed linking or released. Pending architecture approval is required by delivery-governance.md for ports/adapters, API contracts and transaction boundaries. No automatic identity/rating/history merge is proposed.
<!-- SECTION:NOTES:END -->
