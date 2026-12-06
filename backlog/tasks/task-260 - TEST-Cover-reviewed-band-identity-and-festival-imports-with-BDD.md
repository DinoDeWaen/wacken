---
id: TASK-260
title: 'TEST: Cover reviewed band identity and festival imports with BDD'
status: Done
assignee:
  - codex
created_date: '2026-10-27 06:54'
updated_date: '2026-12-06 15:33'
labels:
  - bdd
  - band-identity
  - imports
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-257
  - TASK-251
modified_files:
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - testing/catalog.json
  - testing/test-map.json
  - README.md
  - backend/flyway/tests/festival_creation.sql
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an admin, I want executable specifications for identity review and reliable imports so data cleanup cannot detach preferences or overwrite metadata. Reuse existing real integration/native coverage, and add business-readable assertions around the approved behavior.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Scenarios prove exact canonical reuse, new bands, explicit alias acceptance, no-match and ambiguous names never silently merge identity or opinions.
- [x] #2 Reviewed metadata scenarios distinguish verified evidence, explicit acceptance, missing-only updates, existing links and cancelled searches.
- [x] #3 Festival import scenarios validate known/unknown lineup handling and preserve previous data/ratings on rejected rows or failed persistence.
- [x] #4 Stable identity survives metadata and festival-name changes; required Summer Breeze real-creation regressions stay linked and executed in their existing gate.
- [x] #5 Each feature maps to current criteria and exact expected outcomes, with native/API evidence linked where application scenarios alone cannot prove the workflow.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Add JVM Cucumber examples through current application identity review, catalog metadata search/apply, CSV review/import, canonical reference and festival rename seams. Cover explicit candidate/no-match/ambiguity without silent writes, provider source evidence and explicit missing-only acceptance/cancel, known/new lineups and reject/failure preservation. Reuse real canonical creation SQL/HTTP gate for exact canonical/new/alias identities, atomic rollback, opinions and Summer Breeze63-band regression; run gate once through existing opt-in BDD and do not mimic backend identity rules in mocks. Link stable case IDs to criteria/business rules and API/native limits, retain TASK246 known independent safety blocker. Watch missing glue fail, then focused/full JVM and real creation gate green; inventory/docs and CLI final evidence. No emulator matrix or shared deployment.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Scope clarification from owner: future product-dependent BDD belongs to the Domain clarity, rating review and release quality milestone. Testing dashboard work will add missing BDD for implemented behavior and an explicit test-level/feature inventory; no future domain behavior is implemented here.

RED:13 identity/import examples plus6 verified-evidence examples failed as undefined before glue. GREEN:19 current application-component examples pass, including ambiguous/no-match discovery with no writes, explicit candidate/no-match, source URL/candidate/confidence retention without automatic save, explicit metadata acceptance/cancel, missing-only stale-link protection, actual corroborated MusicBrainz/Wikidata/official-site evidence versus name-only/ambiguous/absent/interrupted evidence, selective/rejected/invalid/duplicate CSV, transaction unavailable before write and canonical reference/festival rename. These tests execute public use cases and store facts only; they do not simulate SQL identity policy or prove live external retrieval/native UI. The existing real creation gate initially failed because festival_creation.sql still called retired archive_festival after v2 activation. Updated only that fixture to archive_festival_v2 and assert archived status with0 initialization/proposals; all original creation assertions remain. GREEN real SQL/PostgREST gate:16 AddFestivalPersistenceRegressionTest cases,0failures/errors/skips, including exact canonical/new names, punctuation/Unicode separation, explicit reviewed aliases, known aliases requiring explicit choice/conflicting reassignment denial, member accepted snapshots, injected rollback, concurrent/lost-response replay and complete Summer Breeze63-band import. Ordinary Cucumber report restored:67 executed,26 excluded. Inventory6/6 and diff check pass. Reproducible review: README focused commands and retained Cucumber/JUnit show exact fixtures and outcomes; provider fixture facts are not a claim of live verification. Required native/Room evidence remains linked through TASK251 and prior existing suites; no new emulator run. TASK246 independent link-persistence safety work is retained as a release blocker, not silently certified by application linking tests. Canonical delivery governance: README documents boundaries; doc3/doc2 and accepted ADR0027/0029/0030 remain current. Test/fixture-only changes require no new production diagram or ADR; current requirements unchanged.
<!-- SECTION:NOTES:END -->
