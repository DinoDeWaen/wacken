---
id: TASK-267
title: 'TEST: Add missing executable BDD for implemented festival and rating workflows'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-28 19:48'
updated_date: '2026-10-28 20:33'
labels:
  - bdd
  - release-quality
milestone: m-6
dependencies:
  - TASK-257
modified_files:
  - application/src/qaTest/resources/features/delivered-workflows.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/DeliveredWorkflowSteps.java
  - testing/catalog.json
  - scripts/tests/test_bdd_runner.py
  - application/src/qaTest/resources/features/backend-contracts.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/BackendContractSteps.java
  - application/build.gradle
  - .github/workflows/ci.yml
  - backlog/docs/bdd-evidence-reconciliation.md
  - README.md
  - testing/README.md
  - backlog/docs/business-requirements.md
  - scripts/testing_dashboard.py
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a maintainer, I want the missing business-readable tests for already delivered features so current behavior is protected without implementing future domain/rating changes. Reconcile the 16-task historical BDD audit against current accepted behavior, retain native/API/UI limits and superseded criteria explicitly.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given existing delivered festival, rating, import, archive and read-only workflows, executable Cucumber scenarios exercise the real public application behavior and exact outcomes, including failure and isolation paths.
- [x] #2 Scenarios have stable case IDs linked to current Backlog feature criteria and business rules; historical audit entries distinguish added application BDD from outstanding SQL/native/UI evidence and superseded expectations.
- [x] #3 No future domain/rating behavior or production-policy change is introduced; missing backend/native evidence is never relabelled as an application BDD pass.
- [x] #4 The regular QA/CI command executes the scenarios with failure propagation and scenario-level reports; README and reconciliation document the resulting behavior and limitations.
- [x] #5 Relevant tests, finalized plan and canonical README/business/diagram/ADR impact notes form a complete validation package before Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reconciled all16 historical BDD tasks with current accepted rules and retained superseded/native limitations.
2. Added23 missing public application-component scenarios and2 real isolated SQL/HTTP contract scenarios, preserving3 originals.
3. Added stable case/feature/criterion/rule/level mappings and opt-in selection; CI API gates run unchanged real contracts through Cucumber.
4. Ran26 ordinary cases,2 real system contracts, actual runner failure controls,19 reporting tests, fresh release APK build, YAML and diff checks.
5. Updated README/testing guide/requirements/reconciliation, recorded validation and owner-authorized domain milestone moves.
Approved ADR0025 applies; no production policy/schema/runtime change. Deviation: real contract subprocess inherits the actual test JVM JAVA_HOME after validation exposed the host JVM mismatch.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Added 25 missing delivered-behavior BDD cases: 23 application-component scenarios and two real PostgreSQL/PostgREST system-contract scenarios. The three original examples remain, so default QA executes26 and opt-in system/API executes2. Future domain-dependent BDD and the final release rehearsal were moved to m-5 as the owner requested.

## Acceptance criteria validation

1. Real public use cases cover after-rating/member/festival isolation, reset operation identity, archived/out-of-lineup rejection, planning separation, failed/no-active archive, creation validation/conflict, archived history, explicit band linking, missing-only metadata, invalid/stale/selective CSV review, separate-value export and correction ownership.
2. All28 cases have stable IDs, literal criterion/rule mappings and explicit levels/scope. The16-task audit retains superseded rules and native/UI limits instead of claiming full historical acceptance.
3. No production policy/schema/application behavior changed. The two system scenarios invoke unchanged real SQL/HTTP assertions, including authoritative creation/seeding, rollback, RLS, replay and delivered4→planning5/after3→archive3→next3.
4. Default runner and CI API gates select the intended cases and emit Cucumber results. Controls compare default observed IDs against the active non-opt-in catalog and reject duplicates.
5. Validation and impact package follows.

## How to test

### Automated tests

JDK21: ./gradlew :application:qaTest (26 selected scenarios pass).
Docker+JDK21: ./gradlew :application:qaTest -PqaTags=@system-api --rerun-tasks (both real contracts pass; creation regression XML has no skips and existing lifecycle assertions pass).
JAVA_HOME=Temurin21 python3 scripts/tests/test_bdd_runner.py: undefined/pending/assertion/empty selections fail correctly and26 default cases are restored.
python3 -m unittest discover -s scripts/tests -p 'test_testing*.py':19 tests pass.
Fresh :app:clean :app:assembleRelease passed; this is a local validation APK, not a designated or published candidate.
CI YAML parsed; git diff --check passed. Remote CI not run.

### Manual validation

Reviewed Gherkin and per-case boundary labels against existing use cases, original task criteria and current BR100/101/105a/106–116. Confirmed old hover0–4 expectations are not restored. SQL/PostgREST fixtures are isolated disposable Docker containers; no production database was touched.

## TDD / BDD / approval-test evidence

Added delivered Gherkin before step implementation:20 undefined steps failed. Implemented controlled external-port fixtures around real use cases, then expanded list/detail checks. Real API BDD exposed a child Gradle JVM mismatch; inheriting the actual test JVM JAVA_HOME fixed it, and both contracts passed on rerun. No fake server promotion/seeding algorithm was written.

## Architecture impact

Architecture-significant change: none beyond previously approved ADR0025 test seams; same Cucumber/JUnit runner, with opt-in system-contract selection. Existing API scripts/SQL and hexagonal production boundaries are unchanged.
Approval received: standard Allure/Cucumber/report proposal and explicit request for retrospective BDD.
ADR impact: none, because existing ADR0025 covers these test levels and integration boundaries.

## README impact

README impact: updated26 default/two opt-in cases, commands, current scope and reconciliation; full guide in testing/README.md.

## Business requirements impact

Business requirements impact: updated owner milestone/scope clarification and implemented retrospective BDD evidence; existing product rules remain unchanged.

## Diagram impact

Diagram impact: none, because production containers/components/dependencies are unchanged.

## Commits / logical change list

Delivered-workflow Gherkin/steps; opt-in authoritative contract Gherkin/steps and inherited JVM environment; stable catalog/criterion/rule mappings; normal selection control; CI API selection; audit and source-of-truth updates; owner-authorized milestone moves.

## Risks and follow-up

Cucumber style does not imply end-to-end coverage. Application fakes cannot prove RLS/SQL/Room/native behavior; system-contract cases aggregate their unchanged assertion suites rather than inventing per-SQL-case measurements. Native appearance/scrolling/accessibility/migration and genuine human acceptance remain separate. TASK268 adds per-test level/feature visibility. Future TASK258–260 and TASK266 remain in the domain milestone; no new release or owner acceptance was invented.
<!-- SECTION:NOTES:END -->
