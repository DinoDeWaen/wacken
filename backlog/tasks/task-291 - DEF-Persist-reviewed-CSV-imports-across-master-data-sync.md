---
id: TASK-291
title: 'DEF: Persist reviewed CSV imports across master data sync'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18 08:52'
updated_date: '2026-12-18 13:44'
labels: []
dependencies:
  - TASK-290
references:
  - reviewfestivalcsvusecase
  - syncedbandrepository
modified_files:
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - backend/flyway/sql/V022__reviewed_shared_csv_import.sql
  - app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java
  - app/src/main/java/be/wacken/planner/SupabaseReviewedCsvCommit.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java
  - app/src/main/java/be/wacken/planner/ImportCsvActivity.java
  - backend/flyway/tests/reviewed_csv_import.sql
  - >-
    infrastructure/src/test/java/be/wacken/planner/infrastructure/CsvImportMasterSyncRegressionTest.java
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - backlog/docs/business-requirements.md
  - README.md
  - scripts/verify-reviewed-csv-import.sh
  - app/src/test/java/be/wacken/planner/SupabaseReviewedCsvCommitTest.java
  - testing/test-map.json
  - app/build.gradle
  - app/src/test/java/be/wacken/planner/ReviewedCsvPostgrestIntegrationTest.java
  - backend/flyway/sql/V023__reviewed_shared_csv_import.sql
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Fix the reviewed CSV import that reports success locally but loses imported bands after sync and reopening. TASK-290 reproduces the failure. Scope includes preserving ratings, other festivals and authorization. Architecture approval required before changing shared persistence.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Imported bands and accepted lineup changes remain visible after sync and reopen.
- [x] #2 Rejected or failed imports preserve prior data and ratings.
- [ ] #3 Regression tests verify persistence through the real import wiring and sync.
- [x] #4 Architecture decision and validation evidence are recorded.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Record owner approval for shared persistence.
2. Add transactional RPC and authorized Android gateway.
3. Exercise the failing sync regression, SQL permissions and rollback, and real PostgREST import.
4. Run Gradle, lint and testing-tool checks, update ADR and documentation, and build signed 3.0.6.
5. Verify the signed candidate on a device after backend deployment.
Architecture significant: approved standard option 2. Device validation and deployment remain outstanding.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Implemented reviewed shared CSV persistence through Flyway V022 and an authorized PostgREST RPC. Accepted changes commit atomically, followed by a cache refresh. Group members may edit active lineup bands; global schedule and food changes require platform administrator access.

## Acceptance criteria validation

The real PostgreSQL/PostgREST regression imports a band, refreshes the master cache and verifies the band and lineup. SQL tests cover removal, metadata and rating preservation, replay, permission denial and rollback. Android device reopen remains to be verified.

## How to test

Run bash scripts/verify-reviewed-csv-import.sh with Docker and the Android SDK, then ./gradlew test :app:lintDebug. Apply V022 to the target backend before testing the 3.0.6 APK.

### Automated tests

- Gradle test and lintDebug passed.
- PostgreSQL/PostgREST integration gate passed with no skipped integration case.
- Python testing-tool suite passed 31 tests.
- Signed release 3.0.6 built and signature verified.

### Manual validation

No Android device test of the new shared operation has been run. No production migration or deployment was performed.

## TDD / BDD / approval-test evidence

TASK-290 recorded the failing post-sync assertion before implementation. The regression now uses the shared commit contract. Real HTTP and database tests verify the persistence boundary.

## Architecture impact

Architecture-significant change: yes.
Approval received: owner explicitly approved option 2 on 2026-12-18.
ADR: ADR0019 amended for the authorized shared transaction.

## README impact

README impact: updated CSV persistence guidance and flow.

## Business requirements impact

Business requirements impact: updated BR-034, BR-042 and BR-042a.

## Diagram impact

Diagram impact: updated the README CSV import flow to show the authorized transaction.

## ADR impact

ADR impact: updated ADR0019.

## Commits / logical change list

Shared import RPC, Android integration, regression tests and documentation.

## Risks and follow-up

V022 must be deployed before the new client can import. Platform administrator authorization is required for global schedule and food edits. Device validation and production release approval remain outstanding.

Reconciled with current main. Retained confirmed band linking and assigned the reviewed CSV migration V023 after V022.
<!-- SECTION:NOTES:END -->
