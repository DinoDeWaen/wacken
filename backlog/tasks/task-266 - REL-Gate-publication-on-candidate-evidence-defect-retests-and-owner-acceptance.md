---
id: TASK-266
title: >-
  REL: Gate publication on candidate evidence, defect retests and owner
  acceptance
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-12-08 14:16'
labels:
  - release-quality
  - release-gate
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-246
  - TASK-250
  - TASK-256
  - TASK-258
  - TASK-259
  - TASK-260
  - TASK-265
references:
  - doc-6
modified_files:
  - GLOSSARY.md
  - README.md
  - Release-test-report-domain-quality-30fa590.md
  - app/src/androidTest/assets/migrations/v12-schema.sql
  - >-
    app/src/androidTest/java/be/wacken/planner/ArchivedRatingCorrectionAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/ArchivedRatingCorrectionCacheAndroidTest.java
  - app/src/androidTest/java/be/wacken/planner/BandOpinionsAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/OpinionReviewAndroidSmokeTest.java
  - app/src/androidTest/java/be/wacken/planner/OpinionReviewRoomAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/persistence/BandOpinionDatabaseTest.java
  - app/src/main/AndroidManifest.xml
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java
  - app/src/main/java/be/wacken/planner/BandDetailActivity.java
  - app/src/main/java/be/wacken/planner/BandOpinionsActivity.java
  - app/src/main/java/be/wacken/planner/ExportFileWriter.java
  - app/src/main/java/be/wacken/planner/MainActivity.java
  - app/src/main/java/be/wacken/planner/OpinionReviewActivity.java
  - app/src/main/java/be/wacken/planner/OpinionReviewJournal.java
  - app/src/main/java/be/wacken/planner/OpinionReviewPersistence.java
  - app/src/main/java/be/wacken/planner/OpinionReviewPresentation.java
  - app/src/main/java/be/wacken/planner/OpinionReviewSync.java
  - app/src/main/java/be/wacken/planner/OpinionServices.java
  - app/src/main/java/be/wacken/planner/OpinionSync.java
  - app/src/main/java/be/wacken/planner/OpinionSyncStore.java
  - app/src/main/java/be/wacken/planner/RatingStarsView.java
  - app/src/main/java/be/wacken/planner/RatingStateSync.java
  - app/src/main/java/be/wacken/planner/RatingStateSyncStore.java
  - app/src/main/java/be/wacken/planner/RatingValueText.java
  - app/src/main/java/be/wacken/planner/RoomArchivedRatingCorrectionCache.java
  - app/src/main/java/be/wacken/planner/RoomFestivalArchiveCache.java
  - app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java
  - app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java
  - app/src/main/java/be/wacken/planner/ScheduleActivity.java
  - app/src/main/java/be/wacken/planner/ScheduleManualSelections.java
  - app/src/main/java/be/wacken/planner/SettingsActivity.java
  - >-
    app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java
  - app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java
  - app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java
  - app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java
  - app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomCachedOpinionProposal.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomCanonicalBandReference.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java
  - app/src/main/java/be/wacken/planner/persistence/RoomOpinionReviewBatch.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomPendingOpinionOperation.java
  - app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRating.java
  - >-
    app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java
  - app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java
  - app/src/test/java/be/wacken/planner/ArchivedCorrectionOpinionGuardTest.java
  - app/src/test/java/be/wacken/planner/ArchivedRatingCorrectionGatewayTest.java
  - app/src/test/java/be/wacken/planner/ExportFileWriterTest.java
  - app/src/test/java/be/wacken/planner/OpinionReviewJournalTest.java
  - app/src/test/java/be/wacken/planner/OpinionReviewPersistenceTest.java
  - app/src/test/java/be/wacken/planner/OpinionReviewPresentationTest.java
  - app/src/test/java/be/wacken/planner/OpinionReviewSyncTest.java
  - app/src/test/java/be/wacken/planner/OpinionSyncTest.java
  - app/src/test/java/be/wacken/planner/RatingStateSyncTest.java
  - app/src/test/java/be/wacken/planner/RatingValueTextTest.java
  - app/src/test/java/be/wacken/planner/SupabaseBandOpinionClientTest.java
  - app/src/test/java/be/wacken/planner/SupabaseFestivalArchiveGatewayTest.java
  - app/src/test/java/be/wacken/planner/SupabaseOpinionReviewClientTest.java
  - app/src/test/java/be/wacken/planner/SupabaseRatingStateClientTest.java
  - app/src/test/java/be/wacken/planner/WackenDatabaseFestivalMigrationTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/AddFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ArchiveActiveFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ArchivedRatingCorrectionUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/BandRatingContext.java
  - >-
    application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java
  - >-
    application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ImportInitialBandListUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalBandsUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ShowFestivalStartUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java
  - >-
    application/src/main/java/be/wacken/planner/application/catalog/api/BandCatalog.java
  - >-
    application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/FestivalLifecycleOperations.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/FestivalPlanningData.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/AddFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ArchiveActiveFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ArchivedRatingCorrectionUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/PlanningStarsProjection.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ShowFestivalStartUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/api/GroupPlanning.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/api/ManualScheduleChoices.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/internal/ManualScheduleChoiceState.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinionSnapshot.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinions.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditing.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionExportSource.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionProposal.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReview.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewBatch.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewStore.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/PendingOpinionOperation.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionReview.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/BackendContractSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/GroupPlanningSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/RatingExportSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/RatingModel2ApiSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - application/src/qaTest/resources/features/group-planning.feature
  - application/src/qaTest/resources/features/rating-export-v3.feature
  - application/src/qaTest/resources/features/rating-model2.feature
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - >-
    application/src/test/java/be/wacken/planner/application/BandRatingContextTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCaseTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/ManualScheduleChoicesTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/OpinionEditingTest.java
  - >-
    application/src/test/java/be/wacken/planner/application/OpinionReviewTest.java
  - backend/flyway/sql/V019__typed_direct_band_opinions.sql
  - backend/flyway/sql/V020__archive_opinion_proposals.sql
  - backend/flyway/sql/V021__band_opinion_review_decisions.sql
  - backend/flyway/tests/band_opinion_legacy_fixture.sql
  - backend/flyway/tests/band_opinion_proposals.sql
  - backend/flyway/tests/band_opinion_upgrade.sql
  - backend/flyway/tests/band_opinions_api.py
  - backend/flyway/tests/festival_creation.sql
  - backlog/decisions/0027-rating-language-and-context-ownership.md
  - backlog/decisions/0028-incremental-application-context-boundaries.md
  - backlog/decisions/0029-manual-schedule-choice-application-seam.md
  - backlog/decisions/0030-direct-opinions-and-archive-proposal-persistence.md
  - >-
    backlog/decisions/decision-1 -
    ADR0029-approval-festival-scoped-manual-choices-behind-Group-Planning-concrete-design-doc-2.md
  - >-
    backlog/decisions/decision-2 -
    ADR0030-approval-additive-direct-opinion-and-archive-proposal-persistence-concrete-design-doc-2.md
  - backlog/docs/business-requirements.md
  - backlog/docs/canonical-rating-reference-validation.md
  - backlog/docs/doc-2 - Approved-remaining-domain-milestone-implementation.md
  - backlog/docs/doc-3 - Current-rating-requirements-and-release-boundary.md
  - backlog/docs/domain-rating-ownership-proposal.md
  - backlog/docs/domain-release-remaining-design.md
  - backlog/docs/groma-domain-ownership-review-2026-12-05.md
  - backlog/docs/release-process.md
  - backlog/docs/testing/releases/doc-4 -
  - >-
    backlog/docs/testing/releases/doc-4 -
    Release-test-report-domain-quality-30fa590.md
  - >-
    backlog/docs/testing/releases/doc-5 -
    Release-test-report-domain-quality-b7145ff.md
  - >-
    backlog/docs/testing/releases/doc-6 -
    Merged-main-app-build-and-milestone-audit.md
  - >-
    backlog/tasks/task-248 -
    ARCH-Define-rating-language-and-bounded-context-ownership.md
  - >-
    backlog/tasks/task-250 -
    REF-Make-accepted-domain-ownership-explicit-and-enforce-dependencies.md
  - >-
    backlog/tasks/task-251 -
    REF-Preserve-canonical-band-identity-across-preference-and-festival-references.md
  - >-
    backlog/tasks/task-252 -
    REF-Put-manual-schedule-choice-behavior-behind-Group-Planning.md
  - >-
    backlog/tasks/task-253 -
    US-Edit-an-overall-band-rating-independently-of-festival-intent.md
  - >-
    backlog/tasks/task-254 -
    US-Archive-performances-and-propose-differing-overall-band-ratings.md
  - >-
    backlog/tasks/task-255 -
    US-Review-proposed-band-rating-changes-in-bulk-with-Accept-all.md
  - >-
    backlog/tasks/task-256 -
    US-Explain-and-export-overall-taste-festival-intent-and-performance-quality.md
  - >-
    backlog/tasks/task-258 -
    TEST-Prove-independent-rating-roles-and-bulk-validation-with-BDD.md
  - >-
    backlog/tasks/task-259 -
    TEST-Cover-group-decisions-and-schedule-choices-with-BDD-scenarios.md
  - >-
    backlog/tasks/task-260 -
    TEST-Cover-reviewed-band-identity-and-festival-imports-with-BDD.md
  - >-
    backlog/tasks/task-266 -
    REL-Gate-publication-on-candidate-evidence-defect-retests-and-owner-acceptance.md
  - docs/superpowers/plans/2026-12-05-manual-schedule-choices.md
  - domain/src/main/java/be/wacken/planner/domain/CanonicalBand.java
  - domain/src/main/java/be/wacken/planner/domain/FestivalRatingReference.java
  - domain/src/main/java/be/wacken/planner/domain/OpinionSource.java
  - domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java
  - domain/src/main/java/be/wacken/planner/domain/ReferencedFestivalRating.java
  - >-
    domain/src/test/java/be/wacken/planner/domain/FestivalRatingReferenceTest.java
  - domain/src/test/java/be/wacken/planner/domain/OpinionSourceTest.java
  - groma/actors/festival-attendee.md
  - groma/flows/archive-and-establish-personal-opinions.md
  - groma/flows/correct-own-archived-assessment.md
  - groma/flows/export-own-lifecycle-and-correction-audit.md
  - groma/flows/review-own-archive-proposals.md
  - >-
    groma/systems/wacken/containers/android-application/components/addfestivalusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/apprepositories.md
  - >-
    groma/systems/wacken/containers/android-application/components/archivedratingcorrectionusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/banddetailactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandopinionsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/canonicalband.md
  - >-
    groma/systems/wacken/containers/android-application/components/catalogoperations.md
  - >-
    groma/systems/wacken/containers/android-application/components/contextservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/exportfilewriter.md
  - >-
    groma/systems/wacken/containers/android-application/components/exportratinglifecyclecsvusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/festivalarchivegateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/generatesharedscheduleusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/importfestivalcsvusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/mainactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/manualschedulechoices.md
  - >-
    groma/systems/wacken/containers/android-application/components/memberratingprojection.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewjournal.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionreviewsync.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/opinionsync.md
  - >-
    groma/systems/wacken/containers/android-application/components/personalbandratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/ratingstatesync.md
  - >-
    groma/systems/wacken/containers/android-application/components/repositoryplanningdata.md
  - >-
    groma/systems/wacken/containers/android-application/components/reviewfestivalbandsusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomfestivalafterratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/roomopinioneditingstore.md
  - >-
    groma/systems/wacken/containers/android-application/components/roompersonalbandratingrepository.md
  - >-
    groma/systems/wacken/containers/android-application/components/scheduleactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/settingsactivity.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedbandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasearchivedratingcorrectiongateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasebandopinionclient.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabaseopinionreviewclient.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabaseratingstateclient.md
  - >-
    groma/systems/wacken/containers/android-application/components/viewbandratingcontextusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/wackendatabase.md
  - >-
    infrastructure/src/test/java/be/wacken/planner/architecture/HexagonalArchitectureTest.java
  - scripts/testing.py
  - scripts/testing_dashboard.py
  - scripts/testing_gate.py
  - scripts/testing_inventory.py
  - scripts/testing_release.py
  - scripts/tests/test_testing_dashboard.py
  - scripts/tests/test_testing_evidence.py
  - scripts/tests/test_testing_gate.py
  - scripts/tests/test_testing_inventory.py
  - scripts/tests/test_testing_release.py
  - scripts/verify-rating-state.sh
  - testing/README.md
  - testing/catalog.json
  - testing/test-map.json
  - tools/groma/architecture-baseline.json
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want time to test and fix defects before release, not discover them after publication. Wire the new evidence/review loop into release readiness and validate it on this milestone. This is a publication gate and rehearsal, not permission to publish without final owner acceptance.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given a candidate with failed or missing required automation, untested required human cases or unresolved release-blocking defects, publication cannot be marked ready.
- [x] #2 Given a defect fix, impacted automation and human retests use the fresh candidate; prior results for changed sources/artifacts are invalidated or explicitly justified as unaffected.
- [x] #3 The owner explicitly accepts the final candidate report before publication; no unattended automation infers approval from silence or a green build.
- [x] #4 Exceptional deferrals require an explicit named human decision, rationale and visible risk; unaccepted failures or skips never become passes.
- [ ] #5 The first candidate for this milestone exercises the report, human testing, linked defect and retest workflow end to end, with dry-run defects clearly marked and no fabricated human execution.
- [x] #6 Release-process documentation makes report generation and this review loop mandatory for every future release while retaining existing signed upgrade, backend rollout and distribution checks; no release number/date/publication is invented by this task.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Product/BDD prerequisites TASK250/256/258/259/260 are now Done. Complete one fresh whole-branch review and one red-to-green Critical/Important fix pass. Preserve inherited uncommitted AGENTS/config changes; prepare clean detached candidate checkout at final reviewed source. Securely use existing signing configuration without printing secrets, build signed local candidate and bind exact APK/source/baseline in collector and CLI-created report. Collect meaningful lower-level JVM/BDD/API/tooling/lint evidence; emulator use remains minimal focused native/upgrade requirements only, no reboot/reset or broad rerun. Keep unexecuted exact-artifact/API23/human cases, fixture skips, known TASK246 blocker and reporting dependency risk explicit. Rehearse linked defect flow truthfully with dry-run labels where synthetic; do not claim human execution. Produce concrete candidate report and remaining human/owner actions before requesting genuine candidate acceptance. No shared backend deployment, merge, push, tag or publication.

8December owner explicitly requested integration into the canonical checkout, app build and complete m-5 audit. Main fast-forwarded from30c1422 to256958b. Audit all12tasks through CLI, run merged JVM/BDD/API/tooling/lint checks and build signed APK from a clean checkout of merged main while preserving unrelated WIP. Record canonical visible statuses and leave actual human/owner and TASK246 release criteria open.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Implemented the reusable publication-readiness and explicit owner-decision tooling. Missing/failed/skipped automation, incomplete required human cases, unresolved blocking defects, missing fresh-candidate retests and unfinished delivery prerequisites block readiness. Native/upgrade evidence requires an unchanged candidate APK binding. Owner decisions bind exact source/APK/report digest; report changes invalidate approval. Named risk deferrals remain visible without changing failures into passes.

TASK266 remains In Progress: the real first candidate/human rehearsal (criterion5) and exact-candidate validation remain outstanding. TASK250/256/258/259/260 are unfinished delivery prerequisites and remain enforced. No candidate, release date/version, human execution, acceptance, tag or publication was invented.

## Acceptance criteria validation

1–4: automated failure controls and real isolated Backlog CLI integration validate conservative readiness, fresh-artifact retests, explicit owner decision and named source/report-bound deferrals. Unfinished delivery prerequisites cannot be deferred.
5: NOT COMPLETE. Only explicit synthetic fixture executions/decisions exist; a real signed candidate and owner execution are still required.
6–7: release process and README require the gate before every future tag/publication while retaining all existing upgrade/backend/distribution checks. Business requirements reconcile current tooling versus unfinished rehearsal.
8: reporting controls pass; real candidate validation remains open.

## How to test

### Automated tests

python3 -m unittest discover -s scripts/tests -p 'test_testing*.py'
19 tests passed, including real temporary Backlog docs/tasks, explicit fixture candidate fail/defect/retest, fixture owner review, readiness and invalidation on report edit. Test SDK/APK/owner values are clearly synthetic.
git diff --check passed. CI YAML parsed with Ruby YAML. npm audit --prefix tools/testing --omit=dev reports0 vulnerabilities in installed dependency graph; this does not fix the documented prebuilt Allure browser asset limitation.

### Manual validation

Public CLI integration exercises temporary Backlog documents and tasks. The dashboard was inspected in browser, including case filtering, Allure case detail/steps and attached plaintext log. Final preview refresh will retain real local runs and visibly missing other suites. Remote CI has not run; no actual candidate report/owner decision exists.

## TDD / BDD / approval-test evidence

Added gate BDD-oriented tests before implementation (red: missing module), then implemented assessment. Added artifact-binding failure control before collector support (red: unrecognized option), then captured before/after APK digest. Added CLI review/readiness integration before gate-task support (red: unrecognized option). Green controls cover missing/failed/skipped/dirty/wrong-source/wrong-artifact evidence, incomplete manual outcomes, absent owner decision, closed defect without fresh retest, incomplete deferral, nondeferrable prerequisite, changed artifact during a test and changed report after approval.

## Architecture impact

Architecture-significant change: within the approved evidence/report/explicit-action contracts.
Approval received: owner approved standard Allure proposal and cases.
ADR: accepted ADR0025.
ADR impact: none, because no new runtime dependency, application/domain layer or browser write service was added.

## README impact

README impact: updated publication readiness, explicit review, exact-artifact and remaining rehearsal status; full guide in testing/README.md.

## Business requirements impact

Business requirements impact: updated implemented review/gate behavior and explicitly outstanding real candidate/product-specific prerequisites.

## Diagram impact

Diagram impact: none, because the existing tooling-to-Backlog boundary and deployment remain unchanged.

## Commits / logical change list

Gate assessment and owner-decision digest; unchanged candidate artifact binding; named deferrals; isolated CLI and failure controls; mandatory release-process/README/requirements updates.

## Risks and follow-up

Do not mark this task Done or merge/publish on fixture tests. Complete TASK250/256/258/259/260, designate a clean signed candidate and run all required suites/manual cases plus genuine defect/retest rehearsal, then obtain explicit owner acceptance. Candidate registries, artifacts, report documents and evidence must travel together. Commands record trusted explicit owner actions; they do not authenticate identities or publish releases. Avoid concurrent document editing because Backlog has no atomic independent-editor CAS. Existing prebuilt Allure DOMPurify limitation remains restricted/documented. Remote CI still requires a pushed branch and actual run.

Continuation requested by the owner after reconfirming the standard proposal. The remaining BDD prerequisites remain To Do. Continuing independent real-suite collection and dashboard validation; asking whether the separate prerequisite product work should also be included. This is not release-candidate acceptance.

Broader local validation completed: application 163/163 and infrastructure 29/29 passed. Android debug and release unit variants each reported 257 passed and 16 skipped backend-fixture cases; skips remain skipped under the documented fixture policy. Domain/application JaCoCo reports and configured test-finalizer coverage verification passed; line coverage was 374/439 and 1530/1709 respectively. Android lint passed. Smoke-runner safety 3 tests, signed-upgrade runner safety 8 tests and test-image safety 6 tests passed. These checks are not native device/backend execution or a real signed-candidate rehearsal. Exact records and sanitized logs are retained in .local/testing-evidence. A final collection after this progress commit will align the preview to one unchanged source state. The separate prerequisite scope question remains pending.

End-to-end dashboard validation found duplicate HTML IDs on the Automation filter and section: the navigation anchor landed on the filter. Added a public generated-HTML regression requiring unique IDs and exactly one semantic content target per navigation fragment (red: 13 IDs versus 12 unique). Renamed the filter/JavaScript binding and offset section anchors below sticky filters. Browser verification confirms one SECTION target, visible heading below filters and working manual/all automation filtering (0 then 3 visible catalog cases). Full reporting controls passed (19 tests); diff hygiene passed. README impact: none for this navigation correction, because existing documented navigation and filtering remain the intended behavior. Business requirements impact: none for this correction, because no business policy changed. Diagram impact: none, because reporting boundaries are unchanged. ADR impact: none, because this is a presentation bug fix within ADR0025. Evidence import rehearsal successfully preserved all 23 retained real records and logs. No additional application/runtime changes were made.

Owner scope clarification: move the product-dependent final release/candidate rehearsal to the domain/release-quality milestone. Reusable dashboard/review tooling is implemented; genuine candidate/human acceptance and existing product dependencies remain unchanged. Independent retrospective BDD and test inventory work continue in Testing dashboard.

Owner latest direction: move testing to lower levels and keep emulator tests to a minimum. This continuation closed remaining BDD tasks through JVM/API:67 ordinary component examples,21 revised rating API examples,16 real creation HTTP regressions. No additional emulator run/reboot/reset. One final fresh whole-branch read-only review dispatched per executing-plans skill; not repeated per task. Release acceptance remains separate from prior standard design approval.

Final fresh whole-branch review3536585 (gpt-6.2-astra) HOLD:8Important findings accepted for one red→green fix pass: unique immutable schema3 share URI across accounts; preserve v2 canonical IDs through main rating cache; recheck direct drafts before first review attempt while retaining uncertain exact replay; coordinate overlapping review pulls across services; permit renamed canonical band to refresh/dismiss confirmed receipt; avoid inferred canonical IDs for historical/name-only CSV facts; remove permanently deleted-source proposal from actionable read; scope archived correction guard to AFTER and exact canonical band. Two Minor findings deferred: old performance editor archive wording and local opinion-editor re-render on return. No rereview will be dispatched; covering regressions and full suites establish fixes. Final rulings: signed-candidate/physical usability/human/owner acceptance remain explicitly incomplete TASK266 and will not be inferred — cost: publication stays blocked until real evidence. TASK246 remains independent and changes do not worsen its unsafe persistence path — cost: release stays blocked until its own verified fix/disposition. Signing credentials availability was checked without exposing values; candidate build waits for review fixes.

Final fix pass RED→GREEN: OpinionReviewJournalTest first-attempt-after-draft and renamed-canonical receipt cases failed before fixes; ExportRatingsWithProposalsCsvUseCaseTest reused-name historical identity failed before blank IDs; ExportFileWriterTest reproduced same-path overwrite before unique directories; SupabaseRatingStateClientTest currentOpinions canonical ID assertion failed before typed snapshot path; OpinionReviewSyncTest two independent instances reproduced reversed publication before member-scoped complete-I/O lock; ArchivedCorrectionOpinionGuardTest planning/other-canonical cases failed before guard correction; real PostgreSQL deleted-source test failed with permanently actionable proposal before v2 list exclusion. All8 accepted Important findings fixed in one pass. Production rating sync/archive/correction now carry typed canonical snapshots into existing transactional monotonic Room merge; main sync publishes both snapshots atomically. Correction capture carries the RPC-resolved canonical ID through in-flight recovery; native fixture assembly updated to provide its explicit canonical ID and compiled, not rerun. GREEN whole lower-level suite: domain69,application184,infrastructure33; Android release317total301pass16existing skips; debug full pass then overwritten by real creation16/16 report; ordinary BDD67 and real API23 examples pass; lintDebug and Android test compilation pass. Real API includes deleted-source immutable-context control plus all prior staged upgrade/rollback/member/race/replay and SummerBreeze63-band regressions. No emulator execution added. Final review minor(deferred): performance editor archive wording; opinion editor local re-render after returning from successful review. No second review per executing-plans skill. Source/map/baseline reconciliation and clean signed candidate still pending; no merge/publication readiness claimed.

Architecture clean-checkout proposal:111components352sources14flows92reviewed duplicate groups; both disposable scans converge. Only retired duplicate is immutable Snapshot constructor boilerplate after typed CurrentOpinions contract; no new duplicate groups. Scanner facts change only with new helper/calls, existing diagnostic categories and two stale exceptions unchanged. New immutable export helper and relationship/lock semantics authored through Groma CLI. Reporting validation found a duplicate new case-metadata-missing-only ID colliding with an existing delivered case. Added explicit duplicate-catalog rejection regression (RED: ValueError not raised), renamed only the new case to case-metadata-stale-link-protected and restored distinct identities. This is completion of the same final fix/verification pass, not a rereview. Historical/name-only schema3 facts now correctly retain blank canonical IDs; existing accepted/proposal/direct facts keep operation-bound IDs. Published v2.35.1/code44 baseline downloaded through gh CLI for local candidate signer/package verification.

Candidate rehearsal30fa590 built successfully from clean detached checkout with existing release signer; exact signed APK/package/minSdk23/same-signer higher-code baseline binding created reportdoc4 via CLI. This remains an initial technical rehearsal, human rows Not run and owner Not accepted. Reporting integration then reproducibly exposed Backlog/Bun pipe truncation above64KiB (same unchanged document alternated65292/65855bytes). Added a real CLI100KiB-tail regression, observed missing FINAL_REPORT_SENTINEL before fix. The Backlog wrapper now captures CLI output into a temporary regular file before reading; all writes still use native Backlog CLI. Candidate evidence will be regenerated from a fresh clean final source after this tooling fix; no human or owner result inferred.

Reporting transport fix is GREEN: real100KiB Backlog CLI-tail regression8reads retains complete sentinel; full reporting controls27/27 pass in72s, including explicit synthetic candidate failure/linked defect/fresh-candidate retest/readiness/owner decision controls. Dashboard fixture commands now use isolated --backlog-root so the genuine local candidate registry cannot contaminate the no-candidate fixture. All simulated human outcomes remain only in disposable test projects. Initial candidate doc4 remains genuine signed artifact evidence with50human cases Not run and owner Not accepted; it is superseded by final-source candidate after this tooling-only fix. Existing published baseline is2.35.1/code44, candidate3.0/code45,minSdk23, identical signerede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. No emulator tests added.

The first exact-source a96a33f evidence collection correctly blocked BDD because all Cucumber outline examples reused their catalog ID. Added RED controls for distinct invocation IDs, shared catalog joins, retained failure aggregation and indexable duplicate-payload collection errors. GREEN: actual ordinary report67invocations now has67distinct IDs linked to43catalog definitions; per-example steps remain intact. Each outline invocation retains a stable framework-ID digest plus catalogCaseId. Dashboard/inventory aggregate without dropping failed examples, and invalid parsed cases stay in unvalidatedCases under a valid visible error record instead of poisoning the archive. Failed earlier archives remain retained separately; final collection uses a fresh named archive. No app/runtime changes followed e0e7438. Pinned reporting-tool dependency audit remains10 findings (9moderate1high); no blind audit fix or owner deferral was recorded. Main checkout CLI confirms TASK246 still In Progress with approved but unfinished atomic-linking persistence, so its release blocker remains explicit.

Ruling: add existing TASK246 as an explicit nondeferrable TASK266 delivery prerequisite — its confirmed destructive linking persistence is a known release blocker, and a visible note alone must not permit readiness to pass after unrelated evidence completes — cost if wrong: final milestone/release readiness waits for independent approved M4 work; no TASK246 implementation or workspace was changed. All prior prerequisites are retained. Final clean sourceb7145ff collection: domain69/application184/infrastructure33; Android JVM debug/release317each with301pass16existing skips; APIcreation1business contract with16real HTTP regressions and APIrating22business examples, all pass; ordinary BDD67pass; both coverage gates,lintDebug,Groma and runner/report controls pass. Runner controls initially failed only because pinned Allure was absent in the clean checkout; installing the already-pinned cached dependency and rerunning produced a fresh passed record. Failed setup attempt remains retained. Audit10known findings and exact-artifact native/upgrade/human/owner gaps remain explicit. Final signed local candidate reportdoc5 uses exact APK/source/baseline binding; no publication or human acceptance.

Final handoff evidence: clean detached b7145ff signed candidate build recordab1c7595-5424-4395-be2f-fb8364b30d0e; doc5 and immutable registered APK. Final runner-safety recordbf6a40d3-c75a-43fc-aaf4-6405b1031bb1 is passed with clean source (17runner+31report controls); earlier missing-tool and dirty-source setup attempts are retained, never promoted. Backlog read-only snapshot generation auto-normalized only the disposable candidate config; restored that owned config to HEAD, copied the pinned reporter into an actual ignored directory and used an explicit CLI-exported task snapshot thereafter. Implementation-checkout inherited AGENTS/config changes remain untouched. Local read-only dashboard and exact APK served on127.0.0.1:8765; report, audit and readiness artifacts retained together. Final readiness correctly false:2ordinary JVM skip-policy blockers, native-api23/native-api36/signed-upgrade missing exact APK evidence,50unrun human cases, unfinished nondeferrable TASK246 and no owner acceptance. No extra emulator run, shared backend deployment, merge, push, tag or publication. TASK266 criteria5/8 remain open. Ruling: defer exact-artifact device/upgrade runs until the known independent release blocker is resolved, keeping emulator work minimal and avoiding certification of an artifact that must change — cost: final milestone remains11/12 pending that work and genuine owner testing. Standard design approval is retained and will not be requested again.

Architecture-significant change: no. Approval received: owner explicitly requested merge and app build in this chat on8December2026. Main was fast-forwarded to codex/domain-release-quality (256958b), retaining the preceding TASK275 merge. Overlapping older WIP was preserved in a named Git stash and exact backup /private/tmp/wacken-merge-20261208; older task drafts and future-direction prose are superseded by the verified branch versions, not reapplied over completed work. Other main-checkout WIP remains in place. All canonical Backlog reads/writes for this integration run from /Users/dino/Documents/backlog/wacken. Hook doctor reports configuration present but no observed client events, activationVerified:false; no enforcement claim. Merge approval is not publication or fabricated human acceptance.

8December integration complete: main fast-forwarded30c1422→256958b; signed APK .local/release/domain-quality-main-256958b.apk (SHA256022a6834fca56c22db05caf37c19b672fecb1f3f6dd94310b33c6749d6e7011a), existing signer verified; packagebe.wacken.planner/version3.0/code45/minSdk23. Clean merged-source JVM,67ordinaryBDD,23realSQL/HTTPBDD,coverage,lint,Groma,31reporting and34harness controls pass. Docker-stopped startup failure retained, unchanged gates passed after starting Docker. Audit found9older Done tasks missing closure headings; existing evidence was structured through CLI with original notes preserved and no checkbox/status changes. All11Done tasks now pass the closure-package validator; TASK266 remains6/8 with criteria5/8 open. Current canonical Backlog milestone is11/12Done, no longer branch-local. See doc-6 for merged-main build/milestone audit. Unrelated WIP preserved and hash-checked; overwritten older milestone drafts retained in named stash4b83f01b6080566c85955564eadfb72385db2cf3 plus exact backup. No emulator runs, shared backend deployment, push, tag, publication or fabricated human/owner acceptance. Current reporting dependency audit:3moderate,0high/critical; no automatic fix.
<!-- SECTION:NOTES:END -->
