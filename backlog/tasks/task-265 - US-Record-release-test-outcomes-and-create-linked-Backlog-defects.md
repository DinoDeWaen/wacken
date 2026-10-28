---
id: TASK-265
title: 'US: Record release test outcomes and create linked Backlog defects'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 18:37'
labels:
  - release-quality
  - uat
  - defects
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-264
modified_files:
  - scripts/tests/test_testing_release.py
  - scripts/testing_review.py
  - scripts/testing.py
  - scripts/testing_release.py
  - testing/README.md
  - README.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a release tester, I want to record results and turn failures into actionable defects so they can be fixed before release. Start with a focused case-to-defect and retest workflow over the approved dashboard/report contracts; rich general issue tracking is out of scope.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The owner can record a manual case result with candidate, tester/date, device, actual outcome and optional evidence; automated results remain separate and immutable.
- [x] #2 A failed case can produce a defect containing reproducible steps, expected/actual results, candidate/source, environment and evidence links through supported Backlog CLI operations only.
- [x] #3 Creating a defect twice for the same finding links/reuses or clearly identifies the existing defect instead of silently duplicating it; cancellation creates nothing.
- [x] #4 Defects link back to case/run/candidate and forward to fix/retest evidence; severity and release-blocking disposition are visible.
- [x] #5 After a fix, a fresh candidate can record a retest while retaining the original failure; a defect is not treated as verified just because code was committed or CI passed.
- [x] #6 The approved dashboard-to-Backlog integration uses explicit user actions and appropriate access; no direct task-markdown writes or automatic sending to external people is introduced.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Implemented and tested explicit manual outcomes/history and supported Backlog defect operations.
2. Added dry-run, stale-hash refusal and finding identity deduplication.
3. Validated changed-artifact retests retaining old failures and leaving defects open.
4. Fixed report refresh preserving review metadata, updated README/guide and ran all reporting controls.
Approved ADR0025. No browser write API or external messaging. No scope deviation; candidate rehearsal belongs to TASK266.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Added explicit manual outcomes, dry-run/confirmed Backlog defect creation and fresh-candidate retests. Report refresh preserves human outcome history and defect metadata. Original failures remain visible; retest evidence does not close a defect or accept a release automatically.

## Acceptance criteria validation

1. Manual command records candidate/case/tester/UTC/device/actual/evidence only in human sections.
2. Defect command uses real Backlog CLI task creation with reproduction, expected/actual, source/APK/report and evidence.
3. Dry run creates nothing; repeated finding reuses one task; stale document hash rejects before creation.
4. Severity and blocking disposition appear in report and task; retest appends source/artifact evidence.
5. Same-candidate fail-to-pass is refused; different-artifact fresh-candidate retest retains original failure.
6. Commands are explicit owner actions; no external messages or browser write service.
7. README and testing guide updated; impact reconciled below.
8. All 13 reporting/evidence/dashboard tests pass, including actual isolated Backlog doc/task operations.

## How to test

### Automated tests

python3 -m unittest discover -s scripts/tests -p 'test_testing*.py'
13 tests passed. git diff --check passed.

### Manual validation

The public CLI was exercised against disposable Backlog projects by the integration test: report creation/refresh, owner-note preservation, manual fail, dry-run, stale-hash refusal, defect creation twice, fresh candidate pass with retained original fail and unclosed task. SDK/APK values are explicit test doubles; no real human execution, signed candidate or acceptance is claimed.

## TDD / BDD / approval-test evidence

Extended the public-boundary integration test before completing manual actions. Given a recorded failure, when confirmed twice, then one linked defect exists. Given a changed candidate artifact, when the tester records a linked retest, then the old failure remains and the defect stays open. Regression check exposed registry metadata loss on report regeneration; fixed by preserving existing fields.

## Architecture impact

Architecture-significant change: within previously approved reporting adapter/CLI design.
Approval received: user approved standard Allure/report proposal.
ADR: accepted ADR0025; no new runtime dependency or application/domain boundary.
ADR impact: none, because the approved explicit CLI/report integration covers these actions.

## README impact

README impact: updated reporting entry point and commands; full examples in testing/README.md.

## Business requirements impact

Business requirements impact: none, because explicit human review, defect/retest evidence and no inferred acceptance implement the already recorded release-quality requirements.

## Diagram impact

Diagram impact: none, because existing reporting adapter and Backlog boundaries are unchanged.

## Commits / logical change list

Manual outcomes and history; explicit idempotent defect creation; fresh-artifact retests; registry refresh regression fix; public CLI integration tests and usage guide.

## Risks and follow-up

Backlog documents lack atomic compare-and-swap against independent editor writes; avoid concurrent editing (local actions are locked and observed changes rejected). TASK266 still requires actual candidate evidence, explicit owner acceptance and unfinished product/BDD prerequisites. Fixture tests are not a real candidate rehearsal. Existing Allure bundled-browser limitation remains documented. No merge or publication performed.
<!-- SECTION:NOTES:END -->
