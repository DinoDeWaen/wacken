---
id: TASK-249
title: 'ARCH: Choose test evidence, dashboard and release review contracts'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-10-28 13:32'
labels:
  - test-dashboard
  - release-quality
  - architecture
  - domain-release-quality
milestone: m-6
dependencies: []
modified_files:
  - backlog/docs/testing-dashboard-proposal.md
  - README.md
  - backlog/decisions/0025-allure-testing-dashboard-and-release-documents.md
  - backlog/docs/business-requirements.md
  - backlog/docs/testing-strategy.md
  - backlog/docs/release-process.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a maintainer, I need a concrete evidence and dashboard design before implementation so every displayed result is attributable and release review is trustworthy. This is a bounded architecture proposal reusing current automation where practical. No dashboard deployment or new production service is authorized by task creation.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given existing Gradle/JUnit QA, API/SQL, native, architecture, coverage and upgrade gates, the proposal inventories actual result sources and identifies missing structured output without calling QA3 full BDD coverage.
- [x] #2 Given a test case, run, attempt and release candidate, stable identifiers, source revision, environment, expected/actual values, status, timestamps and artifact links have distinct meanings and retain provenance.
- [x] #3 Given the dashboard is for the owner and test automation, minimal and standard hosting/storage/access options are compared against the existing repository/CI; no production app menu, paid service or new credential flow is presumed.
- [x] #4 Given release testing, the contract separates automated evidence, pending human cases, linked defects, retest results and human release acceptance; green CI never implies human approval.
- [x] #5 Architecture-significant dependencies, persistence, hosting or test-strategy changes are explicitly approved and recorded in an ADR before implementation; sensitive fixture/member/token data is excluded from published evidence.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
- [x] #8 The proposal uses a Backlog.md document as the release-candidate test report and a simple HTML dashboard for the test catalog, coverage, run results and trends; both derive automated summaries from the same attributable evidence.
- [x] #9 Existing test/reporting tools and suitable frameworks are evaluated before custom dashboard development; the recommendation explains capability fit, integration gaps, maintenance and the simplest viable delivery approach.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed: inventoried existing CI/Gradle/native/API/SQL/coverage/upgrade sources and gaps; compared reporting alternatives; recorded evidence, retention and human-review contracts.
Owner approved standard Allure/Cucumber/file-based approach on 2026-10-28. ADR0025 accepted before integration.
Validated disposable Allure3.22.1 under Node22.20.0: actual historical JUnit reports imported11 cases; generated single-file HTML; intentional assertion failure and absent-input controls exited1. An empty native report confirmed the need for independent suite-manifest checks.
Aligned README, business reporting needs, testing strategy and release process with approved design while distinguishing unimplemented commands.
No product code, runtime dependencies or architecture-map changes. Follow-on integration belongs to TASK257/261 onward. No deviation from approved standard scope.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Approved standard testing architecture is recorded in ADR0025 and testing-dashboard-proposal.md: Allure HTML execution views, small Backlog coverage index, portable evidence bundles and CLI-managed release test documents. Owner explicitly approved the standard proposal and cases/tests on 2026-10-28.

## Acceptance criteria validation
All nine criteria addressed by the source inventory, contract, alternatives, owner approval, ADR and documentation reconciliation. This task finalizes design and compatibility validation only, not the dashboard milestone.

## How to test
### Automated tests
Disposable Allure3.22.1 with Node22.20.0: awesome --single-file generated index.html/summary.json/test-results.json from historical real JUnit XML; allure log reported11 passed cases. quality-gate --max-failures 0 rejected an intentional failing test (exit1); absent required results with --min-tests-count 1 exited1. git diff --check passed. Source-path/README checks from the proposal increment passed.
### Manual validation
Inspected exact CI, Gradle, existing QA sources and native/API/SQL/upgrade runners. A sampled Android report contained0 tests: no native execution pass claimed. Generated files exist under /private/tmp/wacken-allure-249/html. These checks establish reporting compatibility, not current source validation.

## TDD / BDD / approval-test evidence
No product behavior changed. Proposal enumerates BDD/TDD and malformed/missing/source-mismatch/manual-preservation negative controls for follow-on implementation. Compatibility checks include positive and intentionally failing controls. Full app tests and release APK were not rebuilt for this documentation/design task; no binary changed.

## Architecture impact
Architecture-significant standard proposal explicitly approved by the owner in this chat on2026-10-28. ADR0025 accepted before implementation. No Android domain/application/runtime change, public deployment, database or continuous write service introduced.

## README impact
README impact: updated approved dashboard direction and ADR navigation, clearly identifying commands as not yet implemented.

## Business requirements impact
Business requirements impact: updated delivery reporting needs with HTML evidence, Backlog release documents, visible gaps and explicit human acceptance; Android product rules remain unchanged.

## Diagram impact
Diagram impact: none, because this increment changes no existing runtime boundary or architecture-map element; the approved integration workflow is documented in prose.

## ADR impact
ADR impact: created ADR0025 for approved Allure/Cucumber/file-based evidence and Backlog document/task integration.

## Commits / logical change list
Source inventory and comparison; accepted evidence/review contract; ADR; README/business/testing/release documentation alignment; task source-file links and validation evidence.

## Risks and follow-up
TASK257 validates Cucumber and reconstructs the historical16-task QA audit list, which was not present in inspected docs. TASK261 must reject missing/empty suites independently of Allure and retain exact source provenance. TASK258-260 and candidate rehearsal retain external product dependencies. No release or human test acceptance is implied.
<!-- SECTION:NOTES:END -->
