---
id: TASK-292
title: 'REL: Prepare official 3.0.6 CSV import release'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18 13:50'
updated_date: '2026-12-19 11:20'
labels: []
dependencies: []
references:
  - supabasemasterdataclient
modified_files:
  - releases/v3.0.6.md
  - README.md
  - app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java
  - backend/flyway/sql/V023__reviewed_shared_csv_import.sql
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - >-
    groma/systems/wacken/containers/android-application/components/supabasemasterdataclient.md
  - tools/groma/architecture-baseline.json
  - >-
    backlog/docs/testing/releases/doc-17 -
    Release-test-report-3.0.6-main-reviewed-csv.md
  - app/src/androidTest/java/be/wacken/planner/SignedUpgradeInstrumentation.java
  - backlog/docs/testing/releases/doc-18 - Release-test-report-3.0.6-final.md
priority: high
type: chore
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Publish the signed 3.0.6 release containing the verified reviewed CSV persistence fix and existing confirmed band linking.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Combined source retains confirmed linking and reviewed CSV persistence with ordered migrations.
- [x] #2 Required candidate evidence, owner acceptance and backend rollout are verified.
- [ ] #3 Official GitHub release contains the verified signed APK and release notes.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Integrate verified fixes with current main; validate tests and migrations; prepare signed candidate and release notes; run readiness; publish only after gates pass.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no new design. This integrates the previously approved TASK-291 shared CSV transaction and TASK-246 confirmed linking. Production received the approved linking migration; reviewed CSV was already deployed. Combined Gradle tests/lint and isolated PostgreSQL/PostgREST regression passed.

Combined-source validation passed: ./gradlew test :app:lintDebug and bash scripts/verify-reviewed-csv-import.sh. TASK-246 is Done on origin/main; its approved linking migration is deployed to production. CSV migration is V023 in the combined source.

Grouped the reviewed CSV adapter with the existing Supabase master-data adapters via Groma.

Reviewed Groma proposal: only the CSV adapter source ownership changed. All 293 relationships, 14 flows, 94 duplicate dispositions and exceptions remain unchanged.

The isolated signed upgrade first failed because the probe only accepted Room12 for a current baseline. Published 3.0.3 uses Room14. Updated the probe to support both current baseline schemas; a fresh upgrade retest is required.

Owner instructed merge and release after disclosure. Candidate 3.0.6-final, source f1ae277, APK 7d3f8daf, report doc-18. Readiness accepted with 61 explicit deferrals. Signed upgrade, JVM, API, lint and architecture passed. API23 native is unverified, API36 signed native failed, and 59 manual cases remain unrecorded. Both approved backend migrations are deployed.
<!-- SECTION:NOTES:END -->
