---
id: TASK-276
title: 'DEF: Restore responsive actions in music-link review'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-09 13:12'
updated_date: '2026-12-10 17:11'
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
1. Use owner-approved manual CLI lifecycle checkpoints; leave inactive harness state unchanged. Standard treatment within existing Android presentation and application boundaries.
2. Reproduce silent refinement and inaccessible feedback with the retained native action regression, plus JVM presentation tests for approval prerequisites. Preserve verification/no-overwrite characterization.
3. Make refinement run a fresh single-band lookup and surface action outcomes beside the affected band; explain unavailable approval. Keep checkbox-specific states and provider guidance for TASK-277/278.
4. Validate in a clean detached checkout to exclude unrelated AtomicBandLinkingUseCaseTest WIP; use focused JVM tests and one bounded native review suite. Update review instructions, test inventory and evidence.
5. Finalize task evidence and commit task-owned changes; build the final signed hotfix after TASK-277/278 and release metadata are complete.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Investigate and repair action feedback/wiring within existing approved review adapter and use-case boundaries; preserve ADR0015 verification policy. Actual fresh client session: 01a25bd0-ba63-75b2-8ed7-7d20bfe36e44. Empty apply_patch returned patch rejected: empty patch, with no observed harness denial; hook activation is not established.

Diagnosis: fresh session bind succeeded; doctor observedEvents=[] and activationVerified=false. No hook enforcement claim. Existing source listeners are registered. Refine merely replaces the term/removes evidence without running lookup or changing status; save and reject report only in status above the long evidence list, so feedback can be off-screen. Disabled save has no adjacent prerequisite explanation. Hypothesis: apparent non-response includes silent refinement/off-screen feedback rather than a global missing listener. Will prove with one native action regression, retain lower-level verification/no-overwrite characterization, and add pure presentation feedback tests. No policy relaxation or checkbox/configuration changes.

Session blocked after interrupted verification (actual client session 01a25bd0-ba63-75b2-8ed7-7d20bfe36e44). Resume doctor exited 2: Backlog harness: Unobserved task-file changes detected. Stop and investigate; use only the Backlog CLI. Do not reset the baseline. All task mutations in this session were direct backlog task edit commands; doctor before those checkpoints reported observedEvents=[] and activationVerified=false. No harness state or baseline changed manually. Bind itself succeeded, but lack of observed CLI hook events prevents continued integrity validation. Preserve existing regression test draft in app/src/androidTest/java/be/wacken/planner/MusicLinksReviewAndroidTest.java (already checkpointed); no production code changed. No passing red/green evidence: first application test attempt used host JDK25 and failed evaluating Gradle Test reports (Type T not present); explicit JDK21 attempt failed sandbox access to the existing Gradle wrapper cache lock. Escalated retry/tool sequence was interrupted before results returned. Native runner began APK preparation, but no connected test result directory exists on resume and adb lists no device. No APK build, commit, acceptance checks, or Done claim. Actual owner device/version and global dead-button report remain unconfirmed. Further task work requires supported client hook activation/integrity reconciliation through the documented harness, without resetting or bypassing this binding. TASK277/278 and TASK266 remain outstanding.

Owner approved on 2026-12-10: proceed with Backlog CLI tracking and manual file checkpoints while leaving the broken harness state untouched. No hook activation/enforcement claim. Architecture-significant change: no. No new dependency, schema, domain rule or provider strategy. Canonical Backlog remains the task source of truth.

Isolated application suite and coverage pass. Presentation regression is red because approval guidance is absent. First native red attempt exposed an Android16 targeted-input restriction in the retained test draft before the product assertion; switch test input to UiAutomation injection and rerun before claiming reproduction.

Native draft corrections: actual touchscreen input uses UiAutomation on Android16, and the ACTION_VIEW monitor must match the https data scheme. Prior failures before refinement were test monitoring/input failures, not evidence that production source listeners were missing.

Discarded unreliable pointer-injection draft after it failed before product assertions. Native regression now activates actual Android controls on the main thread, matching the existing suite; this proves listener dispatch and review behavior, not physical-device touch accuracy. Verification policy remains covered at application level.

Action repair verified: baseline native reviewActionsOpenSourceRefineCurrentBandRejectAndSaveWithFeedback fails at the refinement lookup wait; the same regression passes after the fix on API36. Source listener dispatch is valid. Full application suite/coverage passes; seven focused Android JVM tests pass (presentation guidance plus provider evidence). Native test uses framework control activation, not physical-device touch. Implementation is validated; task closure awaits final shared hotfix build, inventory/architecture checks and release evidence.
<!-- SECTION:NOTES:END -->
