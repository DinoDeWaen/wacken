---
id: TASK-257
title: 'TEST: Add executable Cucumber BDD and acceptance-to-case traceability'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-10-28 13:46'
labels:
  - bdd
  - test-catalog
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-249
modified_files:
  - application/build.gradle
  - >-
    application/src/qaTest/java/be/wacken/planner/application/BusinessFeatures.java
  - application/src/qaTest/resources/features/existing-behavior.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ListingAndRatingQaScenarioTest.java
  - application/src/qaTest/java/be/wacken/planner/application/BusinessSteps.java
  - application/src/qaTest/resources/features/runner-controls.feature
  - testing/catalog.json
  - scripts/tests/test_bdd_runner.py
  - .github/workflows/ci.yml
  - backlog/docs/bdd-evidence-reconciliation.md
  - README.md
  - backlog/docs/testing-strategy.md
  - backlog/decisions/0025-allure-testing-dashboard-and-release-documents.md
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an owner, I want executable business specifications and a truthful coverage catalog rather than BDD claims based on three generic QA tests. Implement the documented Cucumber requirement, establish stable IDs and reconcile current acceptance evidence. Existing unit/native/API gates remain in place.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 A documented command executes real Gherkin features with Cucumber and fails for undefined/pending steps, zero selected scenarios or scenario assertion failures; an intentional negative control proves CI propagation.
- [x] #2 Existing listing/rating happy and invalid-input QA scenarios plus archive start-state assertions have executable feature coverage or an explicit linked equivalent; they are not counted twice.
- [x] #3 A catalog maps current business rules and Backlog acceptance criteria to stable case/scenario IDs, owning contexts, source locations and automation level; historical/superseded criteria are labeled explicitly.
- [x] #4 The16 completed tasks identified by the BDD audit have their stale QA references reconciled with current tests/replacements or explicit gaps; missing coverage is never marked validated.
- [x] #5 CI retains scenario-level machine-readable and human-readable reports with source/environment identity, and a failed BDD step blocks the build.
- [x] #6 The approved test-strategy/dependency ADR and README document runner commands, tags, limitations and how to add a case.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed existing QA characterization (3 passing JUnit examples), then red Gherkin (3 undefined failures), then implemented GWT steps with equivalent public use-case assertions.
Pinned test-only Cucumber7.20.1 and Platform suite1.11.4; QA selects Cucumber only to avoid counting old helpers twice. Added3 stable cases and reconstructed16 historical BDD criteria as partial/gaps.
Actual runner controls prove undefined, pending, assertion and all-filtered selections fail; the harness restores3 passing scenarios. CI retains machine/human reports, source metadata and negative-control logs.
Validated fresh domain63/application163 and coverage gates, Cucumber3 and all4 negative controls; fresh app:clean assembleRelease succeeded. Updated README, testing/business docs, reconciliation and ADR0025. No runtime rule or main-source ownership change.
Deviation: no original audit list existed; reconstructed exactly16 prior completed BDD-criterion tasks from all completed tasks through CLI and documented the method.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Real Cucumber Gherkin now executes the3 preserved QA examples once. Stable cases map to literal task criteria/revisions;16 historical completed tasks retain explicit partial/gap labels in testing/catalog.json and bdd-evidence-reconciliation.md.

## Acceptance criteria validation
AC1: real runner rejects undefined, pending, assertion failure and empty selection. AC2: equivalent listing/rating/invalid/archive assertions execute only through Cucumber. AC3-4:3 catalog cases plus16 reconstructed historical criteria, superseded-rule warnings and explicit gaps. AC5: CI retains JSON/HTML/JUnit/source metadata and failure logs; normal QA remains required. AC6-8: approved ADR versions, usage/docs and validation recorded.

## How to test
### Automated tests
JDK21 ./gradlew :application:test :domain:test :application:qaTest --rerun-tasks passed: application163/domain63, no failures/skips, coverage thresholds passed. Cucumber JSON has3 selected/passed scenarios. python3 scripts/tests/test_bdd_runner.py passed actual Gradle undefined/pending/assertion/zero-selection negative controls and restored positive report. git diff --check and catalog/tag/source checks passed. JDK21 ./gradlew :app:clean :app:assembleRelease passed53 tasks, producing a fresh local unsigned validation APK; no release publication or signing verification claimed.
### Manual validation
Reviewed GWT expected values against legacy QA assertions and public use cases. Read all completed tasks through CLI; excluding task9 baseline and task249 design leaves exactly16 BDD-related criteria. No original audit file recovered; method is documented honestly.

## TDD / BDD / approval-test evidence
Baseline old QA passed; initial new features failed3 UndefinedStepException cases; implemented step definitions made3 scenarios pass. Added real build failure controls, including protection against all-filtered scenarios appearing green. Scope limited to approved application/runner seams.

## Architecture impact
Owner approved standard approach2026-10-28. Test-only Cucumber7.20.1/Platform1.11.4 under ADR0025; no Android domain/application runtime or Groma-owned main-source changes.

## README impact
README impact: updated actual QA command, tags, adding cases, reports and limitations.

## Business requirements impact
Business requirements impact: updated delivered initial executable QA scope and explicit historical gaps; no Android rule changed.

## Diagram impact
Diagram impact: none, because current runtime boundaries are unchanged and this increment only changes test execution/CI evidence.

## ADR impact
ADR impact: updated ADR0025 with validated test dependency versions.

## Commits / logical change list
QA runner/features/steps and negative controls; portable catalog and audit reconstruction; CI artifact retention; aligned docs and task validation.

## Risks and follow-up
Only3 business examples are currently implemented. Other features remain explicit gaps until TASK258-260/product dependencies are delivered. General test report sources remain to be collected by TASK261. Remote CI/native/API/upgrade not rerun for this test-only change; no full milestone or human release acceptance claimed.
<!-- SECTION:NOTES:END -->
