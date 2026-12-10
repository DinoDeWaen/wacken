---
id: TASK-277
title: 'DEF: Make music-link review checkboxes respond and explain unavailable choices'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-09 16:32'
updated_date: '2026-12-10 19:26'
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
  - app/src/test/java/be/wacken/planner/MusicLinksReviewContentTest.java
  - app/src/androidTest/java/be/wacken/planner/MusicLinksReviewAndroidTest.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewContent.java
  - app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java
  - README.md
  - backlog/docs/business-requirements.md
priority: high
type: bug
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
The owner cannot check Choose verified identity or I checked the identity evidence checkboxes. Open music discovery, search Burning Witches and tap these controls. Reproduce eligible and ineligible states separately: the screenshot explicitly shows unverified candidates, so some choices may intentionally be unavailable. Enabled controls must visibly toggle; unavailable choices must explain why and what the reviewer can do. Preserve verification and ambiguity safeguards. Action buttons are tracked in TASK-276. Owner report dated 2026-12-09; Burning Witches, Search missing music links. Proof: backlog/assets/music-links-2026-12-09/review-controls.png and provider-configuration.png. Screenshots show empty known links, unverified Swiss/US namesakes and provider warnings; tap failure is reported, not independently reproduced. Installed version/device/API are unconfirmed; supplied candidate was 3.0/code45. Related: TASK-266 release gate. Separate from TASK-246 imported-band linking and TASK-247 optional link preview.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given an eligible verified identity, when its checkbox is activated, then selection visibly changes and approval eligibility reflects the current selection.
- [ ] #2 Given enabled evidence acknowledgement, when activated repeatedly, then it visibly toggles and approval eligibility follows its value.
- [ ] #3 Given unverified or ambiguous evidence, then unavailable selection has a clear accessible explanation and cannot become eligible through acknowledgement alone.
- [ ] #4 Given namesakes or a changed search, then selection and acknowledgement cannot approve stale evidence or a different identity.
- [ ] #5 Regression tests favor lower application/presentation levels with minimal targeted emulator validation; manual reproduction and retest steps are recorded.
- [ ] #6 README and business requirements impact are recorded using canonical delivery-governance wording and affected review/troubleshooting instructions are updated.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Use owner-approved manual CLI checkpoints. Characterize existing selection, acknowledgement and invalidation through the existing native review boundary.
2. Add failing JVM guidance tests and one native checkbox-state regression; explain unavailable unverified/ambiguous/busy choices and visibly distinguish disabled controls.
3. Keep eligibility based on application verification, retain stale-search invalidation, and verify checkbox toggles update save eligibility.
4. Update review documentation and reviewed test mappings; run focused JVM checks and include the targeted native suite in the final batch validation. Finalize validation and close after the shared signed hotfix build.
Standard presentation-only repair: no dependency, persistence, security or verification-policy change; no ADR required.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no. Owner agreed 2026-12-10 to Backlog CLI tracking and manual checkpoints, leaving inactive harness state untouched. TASK276 implementation is validated and awaits the common final build; this task addresses checkbox-specific feedback and state only.

Checkbox guidance red/green JVM cycle completed: missing choice/acknowledgement guidance methods failed compilation, then four presentation tests pass. Native checkbox toggling, deselection, unavailable-choice feedback and prior search-invalidation cases will run together in the final focused review suite. Verification remains application-owned; no unverified identity becomes selectable. Final closure awaits native suite and common signed build.
<!-- SECTION:NOTES:END -->
