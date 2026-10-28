---
id: TASK-262
title: 'US: Browse test cases and acceptance coverage in a dashboard'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 15:07'
labels:
  - test-dashboard
  - test-catalog
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-261
modified_files:
  - scripts/tests/test_testing_dashboard.py
  - scripts/testing_dashboard.py
  - scripts/testing.py
  - testing/README.md
  - README.md
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an owner, I want a dashboard showing what is tested and what remains uncovered. Deliver the case catalog and acceptance traceability view over real collected evidence, with a clear route to source tests and manual reproduction.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The owner can browse/search cases by bounded context/capability, feature, Backlog task/criterion, automation type and active/superseded/manual status.
- [x] #2 Each case shows business purpose, Given/When/Then or manual steps, expected outcome, source/scenario link and its latest attributable result.
- [x] #3 Coverage distinguishes mapped-and-executed cases, mapped-but-not-run cases, manual-only cases and unmapped acceptance gaps; test count is not presented as business coverage.
- [x] #4 Cases without automation or missing recent evidence remain visible; original three QA tests are clearly distinguished from expanded executable BDD.
- [x] #5 Access, deployment and refresh behavior match the approved dashboard proposal; a real owner-accessible URL or documented local entrypoint is verified with representative cases.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
- [x] #8 The catalog and coverage view is delivered as a simple HTML dashboard using existing reporting tools or a suitable framework where practical, following the tool assessment in TASK-249, with links to the Backlog.md release test reports.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed generated HTML catalog/coverage entrypoint with3 stable cases, GWT/expected/source text and all current Backlog criterion snapshots through supported CLI reads.
Added case/capability/automation filters, manual/not-run/executed/unmapped distinctions, literal-text mapping invalidation and16 historical audit rows.
TDD renderer CLI test: initially failed without command, then passed with explicit missing evidence, changed mapping and HTML escaping. All10 dashboard/evidence tests passed.
Verified real local URL in browser, search reducing3 cases to1 and accessible labels/source links. Collapsed large coverage/audit sections for practical navigation. README/requirements/guide updated.
No write service, external hosting, runtime module or source ownership change. Allure detail generation is TASK263; candidate report links appear only after actual candidate reports exist.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Generated local HTML case catalog and acceptance coverage from portable evidence plus supported Backlog CLI snapshots. Cases retain steps, expected values and safe source copies. All criterion gaps remain visible; task completion is not treated as current coverage.

## Acceptance criteria validation
Search/filter cases by capability, task/criterion text, automation and active/superseded/manual state. Case detail shows business purpose/GWT/expected/source and current result or not-run state. Literal mapping text changes invalidate old links. Historical partial/gaps and unexecuted cases remain visible. Real documented local entrypoint verified. Allure detail/report destinations are linked when generated, not invented.

## How to test
### Automated tests
python3 -m unittest discover -s scripts/tests -p test_testing*.py:10 tests passed. Renderer test covers absent results, unmapped/changed criteria and script-text escaping. git diff --check passed.
### Manual validation
Generated real Backlog snapshot and opened http://127.0.0.1:8765 in the in-app browser. Verified3 catalog cases,16 historical audit rows,1642 criterion rows (1638 unmapped at that snapshot) and stale results after source changes. Search case-list-rate left exactly1 visible case; reviewed DOM/source links and compact page layout. Snapshot counts are historical generated values, not a coverage promise.

## TDD / BDD / approval-test evidence
First dashboard CLI test failed because the command did not exist; implemented the public command and observable output until it passed. All10 evidence/dashboard tests remain green.

## Architecture impact
Approved ADR0025: small generated index beside Allure, Python stdlib only. No public deployment/write API, domain/runtime or Groma-owned source change.

## README impact
README impact: updated actual HTML generation/loopback serving commands and usage.

## Business requirements impact
Business requirements impact: updated delivered case/coverage view and mapping-gap semantics.

## Diagram impact
Diagram impact: none, because this implements the approved local generated-view workflow without changing app runtime boundaries.

## ADR impact
ADR impact: none, because ADR0025 already authorizes this HTML entrypoint.

## Commits / logical change list
Renderer and public CLI; behavior test; usage, README and delivery-requirement alignment.

## Risks and follow-up
Only3 initial executable cases are catalogued. Old task criteria can be superseded; they are labelled historical and remain unvalidated where unmapped. Task snapshots are explicit refreshes. Detailed automation history/Allure is TASK263 and candidate documents follow TASK264; no candidate/approval fabricated. No app runtime change or new release build required for this HTML-only increment.
<!-- SECTION:NOTES:END -->
