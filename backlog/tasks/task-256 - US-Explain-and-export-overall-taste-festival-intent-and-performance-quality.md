---
id: TASK-256
title: 'US: Explain and export overall taste, festival intent and performance quality'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 10:27'
labels:
  - ratings
  - exports
  - android
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-253
  - TASK-255
references:
  - doc-2
  - doc-3
modified_files:
  - >-
    application/src/test/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCaseTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionExportSource.java
  - >-
    application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java
  - app/src/test/java/be/wacken/planner/OpinionReviewJournalTest.java
  - app/src/main/java/be/wacken/planner/OpinionReviewJournal.java
  - app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java
  - app/src/main/java/be/wacken/planner/OpinionServices.java
  - app/src/main/java/be/wacken/planner/SettingsActivity.java
  - app/src/test/java/be/wacken/planner/RatingValueTextTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/BandRatingContextTest.java
  - app/src/main/java/be/wacken/planner/RatingValueText.java
  - app/src/main/java/be/wacken/planner/RatingStarsView.java
  - >-
    application/src/main/java/be/wacken/planner/application/BandRatingContext.java
  - app/src/main/java/be/wacken/planner/BandDetailActivity.java
  - app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java
  - app/src/main/java/be/wacken/planner/BandOpinionsActivity.java
  - application/src/qaTest/resources/features/rating-export-v3.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/RatingExportSteps.java
  - README.md
  - testing/test-map.json
  - >-
    groma/systems/wacken/containers/android-application/components/exportratinglifecyclecsvusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/exportratingswithproposalscsvusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedbandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionexportsource.md
  - >-
    groma/systems/wacken/containers/android-application/components/roompersonalbandratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinionexportsource.md
  - groma/flows/export-own-lifecycle-and-correction-audit.md
  - >-
    groma/systems/wacken/containers/android-application/components/banddetailactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/settingsactivity.md
  - backlog/docs/doc-3 - Current-rating-requirements-and-release-boundary.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want screens and CSV reports to explain which question each rating answers. Align wording and read models with the accepted domain model while preserving independent values and export compatibility.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Band/detail/archive views label overall band preference, selected-festival desire to attend and performance assessment distinctly; Slipknot3/5 remains understandable.
- [ ] #2 Accepted values and pending proposed changes are distinguishable; a declined or unresolved proposal never appears as an accepted opinion.
- [ ] #3 Own cached exports retain established contracts or offer an explicitly versioned alternative with the three roles and appropriate provenance; other members private history is not exported.
- [ ] #4 Existing snapshot values, original event dates and correction audit remain intact across direct opinion edits and proposal acceptance.
- [ ] #5 BDD and native/export contract tests cover missing values, archived context, accepted/kept proposals and offline export without changing scheduling input.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Implement approved doc-2 schema3 as a separate own cached Ratings with proposals export, preserving legacy CSV and exact lifecycle schema2 22-column contract. First characterize current exports; write JVM3/5/4, typed direct provenance, pending/accepted/kept/conflict, original dates/correction audit, escaping and owner-isolation controls before implementation. Publish a narrow preferences export snapshot port for verified canonical IDs, typed accepted metadata, retained direct events and proposal/decision facts. Reuse structured legacy lifecycle rows internally without parsing CSV, then add the eight approved metadata columns and explicit new row kinds. Do not invent IDs/dates or treat pending/proposed rows as accepted. Wire a member-bound Room read adapter and Settings v3 action; align native/detail/archive labels with overall taste, festival intent and performance quality using lower-level presentation/export tests. Finish current README/requirements/map/inventory and relevant BDD integration before Done. Follow owner steering: policy/export/wording checks on JVM; no new broad emulator matrix. Shared deployment, signed candidate human rehearsal and final owner release acceptance remain separate.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Schema3 export contract observed missing API/use case, then application181/181 passed with existing legacy/v2 tests unchanged. Separate30-column output preserves the exact22-column prefix and appends the8approved fields; accepted/proposed/pending direct facts remain distinct, foreign rows are filtered, quoted/multiline names parse, and original history/correction dates remain. Journal export seam observed red missing read method; after implementation full application/Android JVM/lint passed. Cache-only Settings v3 export uses Room repositories and a member-fenced transaction without network or festival initialization. New role-label controls observed red: combined context lacked explicit questions, and performance stars reused planning Veto/Must-see vocabulary. Added role-specific overall/performance labels while keeping default festival-intent meanings and all values/handlers unchanged; active/archive views explain each question. Full lower-level/compilation/lint rerun is in progress; no new emulator matrix.

Five new Cucumber cached-export cases observed undefined-step red, then complete business suite passed31executed5excluded. Application183/183 now pass, including the original legacy/v2 contracts unchanged, schema3 exact30columns, privacy/escaping/missing values/dates and role questions. New same-name/different-canonical-ID control observed a false AWAITING_REFRESH association; fixed by matching the explicit canonical ID rather than display name, while ambiguous legacy IDs stay blank. Android JVM294passed16fixture skips; smoke-source compilation and lint pass. No new emulator execution was needed for export/vocabulary work. Inventory6/6 passes with reviewed hashes and no mapping gaps. Schema3 read adapter/reporting transaction is cache-only and actor-fenced; proposals and pending direct events never populate accepted rows. Source/map/requirements reconciliation is being finalized before Done.
<!-- SECTION:NOTES:END -->
