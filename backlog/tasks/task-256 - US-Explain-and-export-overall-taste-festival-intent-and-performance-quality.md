---
id: TASK-256
title: 'US: Explain and export overall taste, festival intent and performance quality'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-08 13:46'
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
- [x] #1 Band/detail/archive views label overall band preference, selected-festival desire to attend and performance assessment distinctly; Slipknot3/5 remains understandable.
- [x] #2 Accepted values and pending proposed changes are distinguishable; a declined or unresolved proposal never appears as an accepted opinion.
- [x] #3 Own cached exports retain established contracts or offer an explicitly versioned alternative with the three roles and appropriate provenance; other members private history is not exported.
- [x] #4 Existing snapshot values, original event dates and correction audit remain intact across direct opinion edits and proposal acceptance.
- [x] #5 BDD and native/export contract tests cover missing values, archived context, accepted/kept proposals and offline export without changing scheduling input.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed approved doc-2 schema3 and role clarity implementation: unchanged legacy/v2 characterization; own typed reporting facts; explicit30-column v3; member-fenced cache-only Room/Settings wiring; independent quality/taste/intent labels;5business examples and183application/294Android JVM passes; no new native matrix; README/doc-3/ADR0030/source map/inventory and pinned semantic baseline reconciled. Detailed reproducible checks and limitations are in implementation notes.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Separates overall taste, festival intent and performance quality in presentation and cached schema3 CSV; proposal/pending facts remain distinct from accepted values, and unknown historical IDs remain blank.

## Acceptance criteria validation

All 7 acceptance criteria are checked in the canonical Backlog CLI. The original task-specific validation and any limitations are preserved verbatim below. This reconciliation changes note structure only; it checks no additional criterion and records no human acceptance.

## How to test

The approved implementation was fast-forwarded into main from30c1422 to256958b on8December2026. A clean checkout of that merged commit passed domain/application/infrastructure JVM suites, Android JVM debug/release suites, ordinary Cucumber BDD, coverage gates and lintDebug. All23 opt-in real SQL/HTTP BDD examples passed after starting the local Docker engine; the creation gate executed16 HTTP regressions without skips, including Summer Breeze63-band import. Ordinary Android JVM fixture skips remain skips. Groma passed with111components,352owned sources,14flows and92reviewed duplicate groups. Reporting31/31 and harness34/34 controls passed. Reproduce with the README commands and JDK21/installed Android SDK; use disposable SQL fixtures. The clean validation checkout excludes preserved unrelated TASK246 WIP. Prior native evidence remains as recorded below; this audit adds no emulator or human execution.

## TDD / BDD / approval-test evidence

Existing red-to-green and characterization evidence is preserved below. The merge/audit changes no runtime policy and needed no new implementation test. Relevant checks were rerun on merged source256958b. Assertions and exact example inputs remain in the committed tests, including their failure controls; no skipped gate is represented as passing.

## Architecture impact

Architecture-significant change: yes for the original task. Approved schema3/role contracts in doc-2 and current requirements doc-3.
Approval received: owner approved the standard design in this chat; doc-2 records the concrete approved scope. No new design was introduced by this merge audit.

The merge/audit itself introduces no new architecture, API, schema or dependency design. ADR impact: none, because integration adds no architectural decision beyond the already-approved implementation; original ADR evidence remains below.

## README impact

README impact: updated with the merged implementation, documenting the implemented domain boundaries, rating roles, relevant BDD commands and evidence limits. This note-format reconciliation requires no additional README change because public behavior/setup are unchanged.

## Business requirements impact

Business requirements impact: updated through the current rating requirements in doc-3 and linked from the README; original task-specific rule impacts remain below. The merge audit changes no business rule and does not restore superseded unconditional-promotion expectations.

## Diagram impact

Diagram impact: none, because this merge audit and note formatting change no architecture semantics. The merged approved Groma model passed its fresh two-scan gate.

## Commits / logical change list

Implementation history and per-task logical changes are preserved below and are now included in main at256958b. The integration fast-forward retained the preceding TASK275 changes. This audit used the Backlog CLI from /Users/dino/Documents/backlog/wacken for all task metadata updates.

## Risks and follow-up

TASK266 remains In Progress with genuine human/report acceptance and exact-artifact device/upgrade requirements open. TASK246 remains an independent nondeferrable release blocker. No shared backend rollout, publication or owner acceptance was performed. Earlier explicit limitations and deferred findings remain in the original evidence ledger below. Current main's reporting dependency audit has3moderate findings and0high/critical; no automatic dependency upgrade or risk acceptance was applied. Original note text is retained for chronology, not as a claim that older artifacts certify the new build.

## Original implementation ledger (preserved verbatim)

Schema3 export contract observed missing API/use case, then application181/181 passed with existing legacy/v2 tests unchanged. Separate30-column output preserves the exact22-column prefix and appends the8approved fields; accepted/proposed/pending direct facts remain distinct, foreign rows are filtered, quoted/multiline names parse, and original history/correction dates remain. Journal export seam observed red missing read method; after implementation full application/Android JVM/lint passed. Cache-only Settings v3 export uses Room repositories and a member-fenced transaction without network or festival initialization. New role-label controls observed red: combined context lacked explicit questions, and performance stars reused planning Veto/Must-see vocabulary. Added role-specific overall/performance labels while keeping default festival-intent meanings and all values/handlers unchanged; active/archive views explain each question. Full lower-level/compilation/lint rerun is in progress; no new emulator matrix.

Five new Cucumber cached-export cases observed undefined-step red, then complete business suite passed31executed5excluded. Application183/183 now pass, including the original legacy/v2 contracts unchanged, schema3 exact30columns, privacy/escaping/missing values/dates and role questions. New same-name/different-canonical-ID control observed a false AWAITING_REFRESH association; fixed by matching the explicit canonical ID rather than display name, while ambiguous legacy IDs stay blank. Android JVM294passed16fixture skips; smoke-source compilation and lint pass. No new emulator execution was needed for export/vocabulary work. Inventory6/6 passes with reviewed hashes and no mapping gaps. Schema3 read adapter/reporting transaction is cache-only and actor-fenced; proposals and pending direct events never populate accepted rows. Source/map/requirements reconciliation is being finalized before Done.

Architecture at product/map7de0167: schema2/schema3 structured row generation is one versioned reporting responsibility; public opinion report facts co-owned by preferences; thin cached export adapter co-owned by own opinion readers. Export flow/collaborations are current viaGromaCLI. Changed duplicate group reviewed individually:22/30-cell frame initializers intentionally retain separate version contracts while shared encoding/date/common records remain centralized; all format/owner/canonical-ID controls pass. Pins and two existing exceptions unchanged. Current source ownership is351sources in110components,14flows,93reviewedgroups; final semantic gate is rerunning. README impact: v3 fields/role/status semantics, exact v2 preservation and lower-level commands documented. Business requirements impact: CLI doc-3 BR120/current reporting clarification implemented. Diagram impact: own cache/report source owners and flow current. ADR impact: accepted ADR0030/doc-2 reporting design implemented; no new schema/wire decision. Manual reproduction (not a human result): offline Settings→Ratings with proposals CSV(v3); inspect accepted3/intent5/performance4, pending/proposed rows, direct provenance and original dates; compare legacy/v2 headers unchanged. Reopen active/archive details and inspect role-specific questions/quality accessibility without altering values or schedule. All Backlog changes useCLI.

Final verification at product/map7de0167: application183/183; Android JVM294passed16existing fixture skips; Cucumber31executed5excluded; Android smoke-source compilation and lint passed; inventory6/6 and diff whitespace passed. Pinned clean-checkout Groma gate passed110components351owned sources14flows93individually reviewedgroups, two scans0created, unchanged pins/two existing exceptions. Added versioned CSV frame group reviewed; prior archived planning/performance section similarity retired as their explicit role captions/quality behavior diverged. No new emulator execution was used for this task, following owner steering; existing focused native adapter/appearance evidence remains linked through253–255. All7criteria are satisfied with JVM/export/BDD behavior and existing native-control validation; physical signed-candidate sharing/accessibility/field review remains266.
Acceptance evidence: actual-context3/5/4 labels explain independent questions; pending/kept/conflict/accepted proposal rows stay distinct from cached accepted rows; separate schema3 append-only metadata preserves both existing CSV contracts, verifies owner on each private fact, retains canonical identity and dates/audit, and performs no network or data writes. Five executable cached-export cases plus unit missing/private/escaping/same-name-ID controls pass. Schedule behavior/default planning meanings are unchanged. Finalized plan: characterize old formats, red→green new fact/row contracts, cache-only actor-fenced wiring, role-specific presentation, business examples, source/README/current requirements/ADR/map/inventory/baseline reconciliation. Isolated implementation only; no shared deployment, human case result or release acceptance claimed.
<!-- SECTION:NOTES:END -->
