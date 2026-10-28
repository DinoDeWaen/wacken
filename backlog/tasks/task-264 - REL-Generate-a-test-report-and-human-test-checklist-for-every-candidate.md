---
id: TASK-264
title: 'REL: Generate a test report and human test checklist for every candidate'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 15:42'
labels:
  - release-quality
  - test-report
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-263
modified_files:
  - >-
    backlog/docs/testing/templates/doc-1 -
    Release-candidate-test-report-template.md
  - scripts/tests/test_testing_release.py
  - scripts/testing_release.py
  - scripts/testing.py
  - scripts/testing_dashboard.py
  - testing/README.md
  - README.md
  - backlog/docs/release-process.md
  - backlog/docs/business-requirements.md
  - backlog/docs/testing-dashboard-proposal.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want a report and APK before publication so I can test the candidate and identify defects. Automate a reusable release-candidate report, not a post-publication summary. Do not silently backfill historical releases with tests that were never run.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Every newly designated release candidate gets a readable report linked from the dashboard and retained with a unique version/candidate ID, exact source SHA, APK digest, installable artifact, signer/version and supported upgrade path.
- [x] #2 The report summarizes mapped cases and automation results/values with logs, missing/skipped/blocked evidence, known risks and open defects; source-mismatched results are not counted as candidate passes.
- [x] #3 A human checklist supplies preconditions, safe test data, device/API/appearance requirements, steps and expected outcomes for changed features and critical regression/upgrade/offline flows.
- [x] #4 Each manual case initially shows Not run and supports pending/pass/fail/blocked outcomes; generated automation never fabricates a human test or approval.
- [x] #5 A rebuild or fix creates a new identifiable candidate report and keeps prior evidence; reports are reproducible/exportable and the process applies to every future release, not just this milestone.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
- [x] #8 Every release-candidate test report is created as a Backlog.md document through supported document CLI operations, linked from the HTML dashboard, and retains the candidate identity, automation evidence, human checklist, defect and retest links required by this task. Regeneration preserves recorded human outcomes and prior candidate reports.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Implemented candidate command requiring a passed clean-source candidate-build record, matching APK digest, actual apksigner/aapt checks, same-signer/package higher-code baseline and API23 metadata.
Creates unique Backlog documents through CLI, reads catalog/suite requirements at the exact build revision, excludes mismatched/dirty automation and initializes human checklist rows Not run.
Regeneration replaces only the bounded automated section and retains manual text; candidate identity is immutable, local mutations lock and interrupted initialization retains its document ID. Added dashboard report/APK exports and a clearly labelled real Backlog template doc1.
TDD isolated real Backlog doc tests pass with explicit SDK test doubles: document create/regenerate/manual-note preservation, signing failure, dirty source, APK mismatch and identity conflict. Combined13 report/dashboard/evidence tests pass; diff checks pass. No actual signed candidate or human test fabricated.
Updated README/release/business/proposal/guide. Moved the same product prerequisites from report tooling to final TASK266 without removing any release check. No new architecture outside approved ADR0025.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Implemented reusable signed-candidate designation and Backlog test-report generation. Reports contain exact source/APK/signer/baseline, attributable automation and missing evidence, catalog-feature plus startup/offline/upgrade manual checklists. Dashboard exports actual registered documents and verified APKs. Created doc1 as an explicitly non-candidate format template.

## Acceptance criteria validation
AC1-2: candidate identity derives from verified APK/compatible baseline and clean matching build record; exact-source automated evidence only. AC3-4: safe preconditions/environment/steps/expected checklists and Not run human rows; no implied human execution/approval. AC5: immutable unique candidate identities preserve old reports; unchanged refresh is reproducible. AC6-8: supported doc CLI only, preserved human sections, linked exports and documentation/validation. Product-scenario prerequisites remain mandatory directly on TASK266.

## How to test
### Automated tests
python3 -m unittest discover -s scripts/tests -p test_testing*.py:13 tests passed. Release test initializes an isolated Backlog project and exercises real document create/view/update operations; apksigner/aapt are explicitly test doubles and fixture bytes are not real APKs. It verifies manual-note preservation, no duplicate document, rejected signing failure/dirty build/changed APK/conflicting candidate ID. git diff --check passed.
### Manual validation
Read actual project Backlog doc1 through CLI and generated its dashboard export. It clearly states TEMPLATE ONLY, Not run and Not accepted. No real signed candidate, publication, source attestation beyond the build record, or human test result is claimed. Real signing/build/upgrade execution remains the future candidate workflow.

## TDD / BDD / approval-test evidence
Initial public candidate CLI test failed as unsupported; implementation produced real isolated documents and passed positive/regeneration/failure controls. Existing evidence/dashboard/Allure tests stay green.

## Architecture impact
Approved ADR0025: supported Backlog document integration, file-based local registry and existing Android SDK verification. No new service, credentials, domain/runtime behavior or Groma source change. POSIX local mutation locks are developer tooling.

## README impact
README impact: updated actual candidate generation and template navigation.

## Business requirements impact
Business requirements impact: updated delivered candidate documents and retained final product prerequisites.

## Diagram impact
Diagram impact: none, because the approved local evidence/document workflow is implemented without app runtime boundary changes.

## ADR impact
ADR impact: none, because ADR0025 already covers this candidate/document boundary.

## Commits / logical change list
Candidate verification/report generator; isolated Backlog integration tests; real doc1 template; dashboard document/APK exports; release/README/business/proposal/guide alignment; final-gate dependency preservation.

## Risks and follow-up
Backlog documents have no atomic compare-and-swap for independent browser edits. Regeneration checks for observed changes and tool mutations lock; avoid concurrent manual edits during refresh. No real candidate was designated, so full candidate/human/defect/retest rehearsal remains TASK266. TASK265 implements recording outcomes/linked defects. New APK versions and publication are never invented by this task.
<!-- SECTION:NOTES:END -->
