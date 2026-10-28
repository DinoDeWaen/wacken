---
id: TASK-263
title: 'US: Inspect automation runs, values and trends in the test dashboard'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 15:25'
labels:
  - test-dashboard
  - test-results
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-262
modified_files:
  - tools/testing/package.json
  - tools/testing/package-lock.json
  - scripts/tests/test_testing_dashboard.py
  - scripts/testing_allure.py
  - scripts/testing.py
  - scripts/testing_dashboard.py
  - .github/workflows/ci.yml
  - testing/README.md
  - README.md
  - backlog/decisions/0025-allure-testing-dashboard-and-release-documents.md
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an owner, I want to inspect automation results and actual values across runs so I can understand failures and release readiness. Add run history and measurement views to the catalog dashboard; freshness, retention and incomplete evidence must be visible.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The owner can view all retained runs/attempts and filter by release candidate, source/branch, suite, environment/API, date and result.
- [x] #2 Run details show pass/fail/error/skip/blocked/missing counts, duration, coverage measurements with units/denominators where available, and case-level expected/actual/assertion details or explicit unavailable labels.
- [x] #3 Failing cases link to exact logs/artifacts and prior attempts; a later retry does not hide an earlier failure.
- [x] #4 History shows available duration/failure/coverage trends without inventing missing samples; stale results are visibly distinct from evidence for the current source.
- [x] #5 Fresh CI evidence appears through a documented refresh/update path; retained local/manual results are labeled by origin and do not masquerade as CI automation.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Implemented pinned Allure3.22.1 HTML generation from normalized records, per-attempt pages, current-source aggregate and bounded per-suite/environment history rebuilt from actual retained evidence.
Added searchable run history, UTC/outcome filters, measured durations/counts/coverage units, stale/local labels, exact sanitized logs and unavailable operands. Unique per-case attachments fix a shared-attachment import limitation discovered in browser validation.
Added bulk CI artifact import and an always-running post-job HTML artifact workflow. No hosted service or public publishing.
Dependency audit discovered DOMPurify3.4.16, including prebuilt browser assets. Pinned Node override3.4.17 (audit0); browser assets remain documented. Plain-text-only escaped inputs, no unsafe sanitizer modes/hooks, stripped analytics and local-only CSP constrain this delivery.
Validated12 command/report tests, actual Allure browser case detail and working log, CI YAML parsing, audit and diff checks. README/requirements/ADR/guide reflect actual commands and limits. No runtime/main-source change or separate web framework.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Allure3.22.1 now renders actual normalized execution evidence, with per-attempt reports, source-aware current aggregate, original status/values availability, safe logs and reproducible retained history. The small HTML index exposes all retained attempts and filters source/branch/candidate text, suite, environment, UTC date and outcome.

## Acceptance criteria validation
AC1: retained run filters and identities implemented; unassigned candidates are explicit. AC2: exact observed counts, durations and metric units/denominators shown; unavailable operands stay unavailable. AC3: prior attempts and sanitized logs retained; same log is separately attached per case to avoid Allure shared-attachment loss. AC4: per-suite/environment history rebuilt from retained samples, no fabricated samples; current/stale labels explicit. AC5: documented CI artifact import/local refresh and source/origin labels. AC6-7: docs, approved boundary and validation below.

## How to test
### Automated tests
python3 -m unittest discover -s scripts/tests -p test_testing*.py passed12 tests, including actual Allure generation and per-case readable text attachments. npm audit --prefix tools/testing --audit-level high reports0 known dependency advisories after Node override. CI YAML parses; git diff --check passed. CI post-job artifact wiring is locally checked but remote execution is not claimed.
### Manual validation
Opened actual retained Cucumber run in Allure, expanded scenarios and inspected saved-rating case: correct original SHA, local/stale labels, steps and unavailable operands. Opened sanitized log successfully. Step durations are unknown where not collected, rather than invented; case duration uses actual runner measurement and command-start time anchor is labelled.

## TDD / BDD / approval-test evidence
The --allure command test first failed as unsupported, then generated real HTML. Browser verification exposed a shared-log attachment issue; unique attachment identities fixed it and a2-case regression verifies neither attachment is missed. Existing dashboard/evidence failures and controls remain green.

## Architecture impact
Approved ADR0025; Allure isolated in tools/testing with lockfile. No Android runtime/domain or Groma main-source changes, public hosting, write service or credentials.

## README impact
README impact: updated real Allure install/generate/view commands and downloadable CI bundle guidance.

## Business requirements impact
Business requirements impact: updated delivered execution detail/history and source/retry semantics.

## Diagram impact
Diagram impact: none, because this implements the accepted local reporting design without changing app runtime boundaries.

## ADR impact
ADR impact: updated ADR0025 with dependency override and explicit bundled-browser/input restrictions.

## Commits / logical change list
Pinned tool/lockfile; normalized-to-Allure adapter; history/index/filter updates; CI aggregation; report and input-safety controls; usage/docs.

## Risks and follow-up
Allure prebuilt browser assets still embed DOMPurify3.4.16; npm override fixes the Node dependency, not those assets. Known template-mode/in-place-hook advisory conditions are excluded by this plain-text path; raw HTML/DOM attachments, hooks or public hosting require reassessment/upstream replacement. Generated HTML strips default remote analytics and enforces local-only CSP. Detailed run generation is bounded to latest30 attempts; all retained metadata remains indexed. No historical/native/API/upgrade evidence or human candidate acceptance is invented. Release report workflow follows TASK264-266 and retains external product dependencies.
<!-- SECTION:NOTES:END -->
