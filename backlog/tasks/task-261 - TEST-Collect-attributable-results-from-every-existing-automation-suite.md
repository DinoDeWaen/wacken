---
id: TASK-261
title: 'TEST: Collect attributable results from every existing automation suite'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 13:59'
labels:
  - test-dashboard
  - ci
  - test-results
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-249
  - TASK-257
modified_files:
  - scripts/tests/test_testing_evidence.py
  - scripts/testing.py
  - testing/suites.json
  - .github/workflows/ci.yml
  - testing/README.md
  - README.md
  - .gitignore
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As an owner, I want all existing automation represented in one trustworthy evidence stream. Normalize current runner outputs under the approved contract; expose actual assertions/measurements where available and avoid claiming every suite emits values it does not produce.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Each supported CI run produces an indexed result set for unit/BDD, API/SQL, native API23/API36, architecture, coverage/lint and upgrade gates when executed; local runs can be imported with their origin recorded.
- [x] #2 Every run and attempt records source SHA, branch/PR where available, environment/device/API, timestamps, duration, suite/case IDs and artifact/log locations without exposing credentials or member data.
- [x] #3 Passed, failed, error, skipped, blocked, cancelled, running, missing and not-applicable outcomes remain distinguishable; absent reports, failed collectors and zero required tests cannot become a green result.
- [x] #4 Available assertions/parameters and expected/actual values plus measured metrics retain units and provenance; unavailable or sensitive values are explicitly unavailable/redacted rather than fabricated.
- [x] #5 Retries preserve prior attempts, imports are idempotent and historical CI/releases are ingested only where source evidence remains available with coverage limits stated.
- [x] #6 Controlled failed, skipped, malformed and missing-report fixtures verify aggregation and CI artifact retention under the approved result contract.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Implemented scripts/testing.py run/import/index with versioned source-attributed records, dirty-content hashes, original attempts, sanitized log digests, fresh-report checks and immutable import conflict controls.
Added JUnit/Cucumber parsers and explicitly stage-level API/SQL/upgrade/runner checks plus lint/Groma/JaCoCo metrics. Added expected suite manifest and always-false standalone acceptance/readiness indicator.
CI now wraps existing jobs and retains safe evidence on success/failure; environment-gated JVM fixture skips retain skipped status with an explicit existing-policy reason.
TDD CLI checks passed9 tests covering positive records, hidden failures, skips, empty/malformed/stale/missing/duplicate reports, idempotent/conflicting imports and missing-suite/retry indexing. Real domain63 and BDD3 were freshly collected;14 other suites honestly remained missing. Python compile, CI YAML parse and diff checks passed.
Updated README, testing guide, reporting requirements and ignore rules. No production/runtime/Groma-source changes; ADR0025 covers integration. Remote CI/native/API/upgrade execution is not claimed. Fresh release build already passed after TASK257; this increment changes developer tooling only.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Added portable evidence command runner, immutable imports and expected-suite index. Existing CI commands now retain attributable records and redacted logs on success/failure. JUnit/Cucumber case detail is preserved; API/SQL/upgrade/safety checks are explicitly stage-level. JaCoCo/lint/Groma provide available counts with units.

## Acceptance criteria validation
AC1-2: suite manifest covers JVM/BDD, API/SQL, API23/API36, architecture, coverage/lint and opt-in upgrade; records retain source/dirty identity, origin, environment, times, duration, CI run/job/attempt, IDs and safe log/input hashes. AC3: skips, errors, missing/stale inputs and absent suites cannot become passes; cancellation/running states retained. AC4: operands remain unavailable unless actually emitted; stage exit codes and measured counts are explicit. AC5: attempts are retained; identical imports are idempotent and conflicts/digest/path mismatches fail; no invented historical backfill. AC6-8: negative controls, CI retention, documentation and validation below.

## How to test
### Automated tests
python3 scripts/tests/test_testing_evidence.py:9 tests passed. Python py_compile passed. Ruby YAML parser accepted CI configuration. git diff --check passed. Actual source-attributed runs: domain63 passed; Cucumber3 passed. Index showed2 retained attempts and14 expected suites missing, with readiness false. No remote CI, emulator, Docker API or signed upgrade run claimed in this task.
### Manual validation
Reviewed collector status handling and CI success/failure retention, standard report paths and stage labels. Verified real record counts and current-source flags before subsequent source edits; later edits/commits correctly make those runs historical. Test file paths and report values never imply human release acceptance.

## TDD / BDD / approval-test evidence
Initial CLI test failed because the command did not exist. Added positive collection, then failing tests for empty reports, hidden assertion failures, skipped required suites, Cucumber/stage parsing, imports and missing-suite index before implementation. All9 behavioral checks passed.

## Architecture impact
Approved ADR0025: Python stdlib developer CLI and file-based evidence, existing test commands/CI adapters only. No Android runtime/main-source or Groma-owned map change.

## README impact
README impact: updated actual collection/index commands and linked testing/README.md.

## Business requirements impact
Business requirements impact: updated delivered evidence collection scope while distinguishing it from human acceptance and release readiness.

## Diagram impact
Diagram impact: none, because this implements the already-approved developer evidence workflow without changing current Android runtime boundaries.

## ADR impact
ADR impact: none, because ADR0025 already covers the implemented file-based evidence/CI approach.

## Commits / logical change list
Collector/tests; suite manifest and guide; CI wrappers/artifacts; README/requirements/ignore alignment.

## Risks and follow-up
Remote CI has not executed this branch. API/SQL/upgrade wrappers preserve stage results, not invented per-assertion cases. Existing JVM API-fixture skips stay visibly skipped; dedicated API gates remain mandatory. Exact command arguments are not persisted to avoid leaking secrets; reproducibility uses documented commands and command digests. Local history and unavailable/expired input artifacts retain explicit limits. HTML generation follows in TASK262/263.
<!-- SECTION:NOTES:END -->
