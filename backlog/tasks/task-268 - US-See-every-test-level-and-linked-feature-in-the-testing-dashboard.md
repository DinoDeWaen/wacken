---
id: TASK-268
title: 'US: See every test level and linked feature in the testing dashboard'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-28 19:48'
updated_date: '2026-10-28 21:16'
labels:
  - testing
  - dashboard
  - traceability
milestone: m-6
dependencies:
  - TASK-267
  - TASK-262
  - TASK-261
modified_files:
  - scripts/tests/test_testing_inventory.py
  - scripts/testing_inventory.py
  - testing/test-map.json
  - scripts/testing_dashboard.py
  - scripts/tests/test_testing_dashboard.py
  - scripts/testing_allure.py
  - README.md
  - backlog/docs/testing-strategy.md
  - testing/README.md
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the owner, I want a complete inventory of tests with explicit test levels and linked features so I can see what is tested at each boundary, what has executed, and where feature mapping or coverage is missing. BDD is a specification style, not automatically an end-to-end test level.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 The generated inventory discovers every supported source test and every retained executed case, with stable identity, source link and declared test level; parameterized/variant executions are distinguished from source test definitions.
- [x] #2 Each test shows linked business features and Backlog criteria where reviewed mappings exist; unmapped tests remain visible as mapping gaps and are not silently guessed.
- [x] #3 Level classifications distinguish unit, application component, adapter integration, native/device, system/API, architecture and tooling checks, separately from BDD/framework, automation method and last execution status.
- [x] #4 The owner can search/filter the full test inventory by test level, feature, mapping state, source and result, and see a feature-by-level coverage matrix with explicit unrun/missing evidence.
- [x] #5 New tests or stale/deleted mapping sources are visible; meaningful discovery, mapping and rendering failure controls pass in CI.
- [x] #6 README, testing strategy and usage guide explain the inventory, classification rules and scope limits; complete validation package and canonical impact notes are recorded before Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Added explicit reviewed feature/level/source-hash metadata and per-method overrides for mixed native/network classes.
2. Implemented source discovery, exact result joins, parameterized/environment variants, unmapped/stale/unsupported gaps and CI review enforcement with failing controls first.
3. Added paginated filters, feature-level matrix, source/evidence links, inventory JSON and Allure feature/level/style/mapping labels.
4. Fixed scenario reproduction to retain Gherkin Background preconditions; browser-checked filters, empty state and pagination.
5. All25 reporting tests and fresh local release APK build pass; README/strategy/guide/requirements and canonical validation package finalized.
Approved ADR0025 applies; no production/runtime/framework/SQL change. No scope deviation; future domain work remains in m-5.

Final follow-up: corrected observed narrow-window table overflow, verified800px geometry and bounded matrix scrolling; retained all source/data semantics and completed final source refresh.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Added the complete supported-source test/check inventory, feature-by-level matrix, filters/pagination, exact result/variant joins, source/evidence links, JSON export and Allure level/feature/style labels. The final reviewed inventory contains774 definitions across177 sources; no current mapping gaps, stale sources/methods or parser issues. The retained2490 pre-refresh execution observations all join exactly; definitions and observations remain separate counts.

## Acceptance criteria validation

1. Java JUnit/JUnit3 methods, Gherkin scenarios, Python methods, Bun calls, SQL assertion blocks and declared script/build entry points are discovered. Parameterized factories/invocations and debug/release/environment variants remain distinct. Inactive historical QA helpers stay visible without inflating the active matrix.
2. An explicit reviewed manifest links each current definition to feature(s), Backlog feature references, rationale and scope. Mixed classes have method overrides; source-level associations are labelled source links rather than pretending to be exact acceptance proof.
3. Levels distinguish unit, application-component, actual adapter integration, native-device, system/API, signed upgrade, static source/XML contracts, architecture and tooling. Cucumber is labelled BDD style separately; unjoined executions are unclassified, never guessed.
4. Browser-verified level+feature filtering, source search, empty result, pagination and the feature-by-level matrix are available. Stale, suite-only, not-run and build/environment variants remain explicit.
5. New/unsupported sources, removed mappings and changed reviewed SHA256 are surfaced. Changed sources are excluded from the reviewed matrix. CI's repository inventory test rejects unreviewed/unmapped/stale entries.
6. README, testing strategy, guide and requirements updated; validation package below.

## How to test

### Automated tests

python3 -m unittest discover -s scripts/tests -p 'test_testing*.py':25 pass.
Meaningful controls cover Java annotation/comment/string discrimination; JUnit3/Python/Bun/SQL/Gherkin discovery; multiple parameterized invocations; wrong/unmatched identities; stale passes; unknown feature/path rejection; missing and changed mappings; unsupported dynamic Bun tests; HTML escaping; full current-repository mapping review; actual generated Allure unknown-level labels/log attachments; Background reproduction and all existing release/review controls.
Fresh JDK21 :app:clean :app:assembleRelease passed in19s (local validation APK, not a published/designated candidate).
git diff --check passed. Existing CI discover pattern includes the new tests. Remote CI not run.
A final unchanged-source collection and regenerated downloadable bundle will retain fresh ordinary/API BDD and broader local suite evidence.

### Manual validation

Browser level=static-contract + feature=local-storage shows exactly3 source-contract definitions, explicitly not actual Room migration; search for a nonexistent test shows0; clearing filters and Next moves to page2. Actual Room instrumentation and the real loopback timeout test are classified separately with reviewed overrides. Case reproduction now includes Background Given preconditions. Source copies remain escaped/redacted and HTML stays local-only.

## TDD / BDD / approval-test evidence

Inventory tests preceded the module (red: missing module). Changed-source and unsupported-source controls failed before their implementation. Actual repository check failed on changed test-source hashes until the tests and their unchanged tooling feature/boundary were explicitly reviewed. Allure label assertion failed before trace labels were added. Background visibility failed before steps extraction included preconditions. All25 controls are green.

## Architecture impact

Architecture-significant change: none; added metadata/discovery and HTML/Allure labels within the approved static reporting adapter. No production application changes, framework/service/database schema or dependency.
Approval received: user explicitly requested test levels/features and existing missing BDD under the approved standard approach.
ADR impact: none, because ADR0025's reporting contracts and clean production boundaries are preserved.

## README impact

README impact: updated All tests & levels entry point, filters, matrix, source/check/observation distinctions and mapping maintenance.

## Business requirements impact

Business requirements impact: updated explicit inventory/traceability requirement and current implementation; product/domain behavior unchanged.

## Diagram impact

Diagram impact: none, because runtime/application/Backlog/reporting boundaries are unchanged.

## Commits / logical change list

Reviewed level/feature registry and source hashes; source parsers and result joins; paginated inventory/matrix/source exports; Allure labels; Background reproduction fix; discovery/drift/HTML controls and documentation.

## Risks and follow-up

Source-level feature links and suite-only evidence do not establish full acceptance. Unsupported grammar is visible as a gap, not silently passed. Native/device/upgrade/human evidence remains separate and can be absent; previous runs do not become current passes. Review changed tests before refreshing hashes. The documented prebuilt Allure browser dependency restriction remains local-only; no raw HTML attachments or new public hosting were added. Domain-dependent TASK258–260 and TASK266 stay in m-5. No product prerequisite, release version, real owner acceptance, production database change or publication was invented.

Final browser review at an800px-wide window exposed a readability issue: long Java test names could force the level/feature/result columns off-screen. Reopening to wrap the definition table and bound the feature-matrix scroll region, then rechecking browser geometry before final delivery.

Readability follow-up verified in browser: at viewport800px the three definition columns fit within752px with no horizontal overflow, while the24-feature/10-level matrix has its own bounded520px scroll region and sticky headers/feature names. Added wrapping for long method/source identifiers and kept filter controls readable. Existing six inventory controls pass. No classification, source mapping or application behavior changed.

Final readability regression: six inventory controls and three dashboard/Allure integration controls passed after the CSS-only follow-up; git diff --check passed. Task complete; final evidence collection and artifact packaging use this committed source.
<!-- SECTION:NOTES:END -->
