---
id: TASK-282
title: >-
  Defect: Festival CSV import incorrectly proposes removing and re-adding
  existing bands
status: Done
assignee:
  - '@codex'
created_date: '2026-12-12 07:20'
updated_date: '2026-12-12 13:49'
labels:
  - bug
  - festival-csv-import
  - canonical-band-identity
dependencies: []
references:
  - reviewfestivalcsvusecase
  - localcsvimportreviewdialog
  - apprepositories
modified_files:
  - application/src/test/resources/summer_breeze_2027_import.csv
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java
  - app/src/main/java/be/wacken/planner/AppRepositories.java
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - backlog/docs/festival-data-csv-schemas.md
  - README.md
  - backlog/docs/business-requirements.md
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - testing/test-map.json
  - testing/catalog.json
  - app/build.gradle
  - releases/v3.0.2.md
  - >-
    backlog/docs/testing/releases/doc-8 -
    Release-test-report-v3.0.2-task282-draft1.md
  - tools/groma/architecture-baseline.json
  - >-
    backlog/docs/testing/releases/doc-9 -
    Release-test-report-v3.0.2-task282-draft2.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
## Problem

When importing the updated Summer Breeze 2027 bands CSV, the import review proposes both adding and removing existing bands, including Abbie Falls.

An updated lineup import should preserve existing canonical band identities and only propose genuine changes.

Type: Bug
Component: Festival CSV import / canonical band identity

## Investigation

- Reproduce using summer_breeze_2027_import.csv.
- Compare imported IDs and names against existing canonical band identities.
- Investigate case sensitivity, whitespace, generated IDs and confirmed aliases.
- Determine whether the issue originates in CSV generation, identity resolution or change detection.
- Verify compliance with ADR0016, ADR0018 and ADR0019.
- Check whether existing ratings, metadata and lineup relationships are at risk.

## Implementation constraints

- Follow AGENTS.md, the Backlog CLI workflow, Groma instructions and existing engineering skills.
- Follow red → green → refactor.
- Do not introduce a workaround requiring users to retrieve internal canonical IDs before creating a festival CSV.
- Do not change approved identity-matching rules without explicit approval.
- Distinguish local lineup updates from group-wide festival creation and verify both workflows where affected.
- Assess architecture impact before implementation; obtain explicit human approval before any architecture-significant change and create or update an ADR if approved.
- Keep scope focused on this defect and preserving approved identity behavior.

## Delivery expectations

Complete the validation package in backlog/docs/delivery-governance.md before merge or Done, including automated tests, manual validation, TDD/BDD evidence, final implementation plan, risks, and canonical impact notes: README impact: updated ... or none, because ...; Business requirements impact: updated ... or none, because ...; Diagram impact: updated ... or none, because ...; ADR impact: created ..., updated ... or none, because ....
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Root cause is reproduced, documented and covered by a failing regression test before implementation.
- [x] #2 Given an identical lineup has already been imported, when it is imported again, then the review proposes no changes.
- [x] #3 An exact band-name match with a different CSV ID does not produce a removal and addition.
- [x] #4 Capitalisation and whitespace differences are handled consistently with the approved identity rules.
- [x] #5 Confirmed aliases and potential identity matches are handled through the approved review workflow.
- [x] #6 Ambiguous matches never result in automatic identity merging.
- [x] #7 Only genuinely new bands are proposed as additions.
- [x] #8 Only genuinely absent lineup entries are proposed as removals.
- [x] #9 Canonical identities, metadata, music links, personal ratings, planning ratings, after-ratings and rating history are preserved.
- [x] #10 Importing and accepting no changes performs no destructive writes.
- [x] #11 The actual Summer Breeze 2027 CSV is included as a regression fixture.
- [x] #12 The README and CSV schema documentation accurately describe identity matching and ID requirements.
- [x] #13 A new unpublished GitHub draft release contains the signed 3.0.2/code47 APK, source and digest/signature evidence, with validation failures and pending owner/publication gates stated explicitly.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed diagnosis and red reproduction using the exact91-row Downloads CSV; committed fixture with normalized line endings and failing Abbie Falls regression before production code.
2. Implemented immutable explicit canonical identity proposals, cached aliases, reviewed name/reference resolution, deduplication and stale/forged-choice checks at the existing local application seam. Kept exact matching and all rating/history stores protected.
3. Implemented retained Android identity choices, unchecked row review, reload clearing choices and no-write Done for unchanged imports. Added application regression, actual fullCSV repeat-import test, executable BDD and native Room/TSV test; completed red→green cycles.
4. Updated README/workflow diagram, CSV schema, BR-034, ADR0019, test catalog and reviewed source mappings. Fresh independent review found no blocking issues. Independently reviewed the exact constructor fingerprint/scanner fact changes; final semantic gate and fixtures passed without new exceptions.
5. Completed final JVM/BDD/coverage/ArchUnit/debug+release Android unit/lint, reporting checks, focused native CSV suite, real creation gate and signed upgrade45→47. Full native125-test run has9 unwaived CriticalFlows failures; isolated candidate and unchanged baseline both reproduce the same2 detail/return failures. Broader release gate remains pending; no waiver or Done claim.
6. Built final signed3.0.2/code47 from clean d39f80445d6b6527d2c5561f5a18f86287cd3f9f; created and refreshed candidate report doc-9, pushed isolated branch and created the requested unpublished GitHub draft with APK and evidence. Downloaded draft APK and verified digest/signature. No tag or main merge.
Deviation: isolated checkout avoided unrelated pre-existing untracked test compilation errors in original workspace. One scanner-only type-inference warning was removed with equivalent option initialization; constructor/fact baseline update was reviewed before acceptance. Deferred minor: dedicated combined native identity-spinner rotation/reload test. Task stays In Progress because required broad native validation remains red, although the defect fix and requested draft are delivered.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Fixed misleading festival CSV replacement proposals by resolving explicit canonical choices before calculating lineup differences. Exact names ignore CSV-ID differences; case/internal-spacing variants, similar names and cached aliases require explicit selection. Ambiguous suggestions never auto-merge. Existing canonical metadata/links, uploaded lineup labels and scoped ratings/history/pending work remain protected. Local import does not write aliases or change group-wide creation. An unchanged effective lineup offers Done without writes.

Requested draft: https://github.com/DinoDeWaen/wacken/releases/tag/untagged-3a36a25a6a318ce463f0
Verified isDraft=true; target d39f80445d6b6527d2c5561f5a18f86287cd3f9f. No refs/tags/v3.0.2 exists remotely. Assets: signed app-release.apk, SHA256SUMS, release-validation.json, release-test-report.md, groma-validation.json and upgrade-evidence.zip. Source branch codex/task-282-release is pushed. No main merge or publication.

Final APK: app/build/outputs/apk/release/app-release.apk; version3.0.2/code47; package be.wacken.planner; minSdk23; v1/v2 verified. SHA256:1e2a3610bd49a081126518421ae1855a0e639157ea9bd9cc908daec3e1ad737a. Stable signer:ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Downloaded GitHub draft APK matches this digest and signature. Clean build record:d60f6570-b01b-4550-b29c-1b039d5aa7fc. Candidate:v3.0.2-task282-draft2; report doc-9; human acceptance Not accepted. Earlier draft1 report retained as doc-8.

## Acceptance criteria validation

AC1/11: actual reported Downloads file included, originalSHA25636bdaeaa12930036c9937e3934a70275fd3786ac76b3a597784bf81abcea6f03; fixtureSHA256f6336a6e9a763ae97fda940375f609cb5ff9ba5dfc92ff93996a9524aa6efacf (line endings only). Compared with prior63-band fixture,61 shared IDs have case-only name changes. Abbie keeps the same abbie-falls CSV ID, so generated-ID changes are not the cause. parse exact-name reuse and name-keyed preview caused the misleading ADD/REMOVE pair.
AC2-8: public review/resolve/apply tests cover repeated imports, changed IDs, whitespace, case, confirmed aliases, explicit no-match, ambiguity, stale/forged choices and companion references. Actual91-row update yields29 additions and removal of Regarde Les Hommes Tomber after explicit choices, including Fleshgod spelling review; repeated effective lineup has no changes. Distinct reviewed spellings selecting one band deduplicate only with identical effective metadata; malformed/duplicate/unresolved rows cannot imply removals.
AC9/10: native Room/TSV before/after preservation and rollback tests plus signed upgrade preserve canonical metadata, opinions, planning/after ratings, history, provenance and pending work. Empty acceptance and native no-change Done perform no writes. No live/device data was modified; isolated fixtures only.
AC12: README, CSV schema, BR-034 and ADR0019 updated to describe local identity choices and file-local IDs; internal canonical IDs are not required.
AC13: unpublished draft and downloaded signed artifact verified as above.

## How to test

### Automated tests

JDK21 and Android SDK required. Final command passed: ./gradlew :domain:test :application:test :application:qaTest :infrastructure:test :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug. Domain69, application190, infrastructure33 and executable BDD70 tests passed. Each Android unit variant executes325 definitions with16 opt-in integration skips and no failures. Both coverage gates and ArchUnit passed. Exact-source application record:98f50357-d167-48e5-976d-f7e60c2871e7 (190/190).
sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.LocalCsvImportReviewAndroidTest:7/7 passed, zero skipped; rerun after final option initialization refactor also passed.
sh scripts/verify-festival-creation.sh with JAVA_HOME/ANDROID_HOME: real PostgreSQL/PostgREST63-band creation, transaction/RLS/replay/collision gate passed with no skipped tests. First attempt stopped only because ANDROID_HOME was unset; configured rerun passed.
Pinned Bun1.4.3: groma-gate fixtures27/27 and40 assertions passed; verify-groma semantic gate passed with111 components,353 owned sources,14 flows,92 reviewed duplicate groups and two repeatable scans. Existing known scanner limitations remain labelled.
python3 -m unittest discover -s scripts/tests -p test_testing*.py:31/31 passed after installing pinned reporting dependencies and reviewing version-file mapping.
Signed probe/current-baseline upgrade from published3.0/code45 to signed3.0.2/code47 passed in fresh isolated API36 data directory. Old-version negative control and install-r preservation passed. Record:c153fd48-b174-4033-b7df-b3b69688ce11; evidence:/private/tmp/wacken282-upgrade-evidence/result.txt and attached zip.
Build: existing keychain-backed stable key, ./gradlew :app:clean :app:assembleRelease through candidate-build collector. No key rotation. Downloaded draft asset digest/signature verified.

Broad native failure retained: full API36 run125 tests,116 pass,9 fail,zero skipped. CriticalFlows failures: lineupSearchFilterAndDetailReturnRetainContextInBothAppearances; ratingFilteredRowKeepsNearbyContextAndResetStaysUnratedInBothAppearances; reviewBackRecreationAndLauncherReturnKeepTheSettingsDestination; detailBackReturnsToTheOriginalBandRowWithSyncAndFestivalActionsReachable; sharedDestinationsExposeSelectionAndReuseExistingActivities; returningAndRotationKeepSelectedFestivalScrollAndRejectArchivedPlanningEdits; detailAndOfflineExportSeparateEstablishedPlanningAndAfterWithCanonicalLinks; planningChoicesSupportAccessibilityAndKeyboardWithUnratedClear; pairedReleaseAuditAtDoubleFontPreservesStateAndExposesReachableControls. Isolated CriticalFlows comparison: candidate32 tests/30pass/2fail and unchanged baseline32/30pass/2fail reproduce the same returningAndRotation and detailAndOfflineExport failures. Seven full-run wait failures did not recur in isolated runs; no waiver or complete-native success. Task remains In Progress for this gate.

### Manual validation

No physical-device or human acceptance performed. Review steps: select actual Summer Breeze CSV in local import; choose each canonical match (including Abbie Falls and the Fleshgod spelling) before reviewing lineup changes; confirm no false Abbie removal/addition; accept only intended additions/removal; reopen and reimport to see no effective changes after required identity confirmation. Cancel and unchanged Done retain ratings/metadata. Automated native tests exercise actual controls, Room/TSV and retained ordinary row state. API23 and physical/outdoor/accessibility acceptance are not newly established by this draft.

## TDD / BDD / approval-test evidence

Red checkpoint2b467037: Abbie regression failed among15 local tests (14 passed) before production edits. A separate exact-name/new-ID/trim/no-write characterization already passed. Explicit alias+case dedup regression then failed among18 tests before dedup implementation. Native explicit-choice test failed for absent identities controls before UI implementation; after implementation all7 native local tests passed. Added three executable case/spacing/alias BDD examples. Actual91-row update and repeat regression pass through public use-case boundaries. Final fresh review found no blocking Spec/Standards issues.

## Architecture impact

Architecture-significant change: yes.
Approval received: after the concrete explicit-review extension and investigation checkpoint were explained, the owner requested please fix this on12 December2026. Implemented that described extension while preserving ADR0018 rules. No automatic fuzzy/case merge, new schema/backend/dependency or shared creation change.
ADR: updated0019 local review extension under ADR0016/0018.
Reviewed baseline change: same13 constructor-injection/null-check members; local review constructor gains Supplier<List<ConfirmedBandAlias>>. Fingerprint16e3432b5da5abc51a75e1e030e84e5b5e6092983d9e07670fea5a1236315e7e→cd1436423a3b55469cb90d3ca6adf2088a65c84dbafa9c479bdf6f30dc18c561. Independent token/signature review extended existing rationale. Semantic architecture/pins/exceptions unchanged; no missing sources or new exception. Informational method references250→254, missing external types5073→5105, unresolved calls11736→11917 reflect new Android widgets/callbacks/review streams. Coverage2891/1758/15209→2920/1764/15419 operations/tokenized/invocations. A new scanner-only ArrayList inference warning was diagnosed and removed via equivalent initialization; compiler-warning categories/counts return to baseline. External candidate reviewed before recording; no blanket suppression.
Harness bound to task in isolated checkout; CLI checkpoints maintained. Activation was not verified (no real observed hook events); no enforcement claim.

## README impact

README impact: updated local identity/row workflow, file-local ID semantics, no-change behavior, Mermaid flow and draft release link.

## Business requirements impact

Business requirements impact: updated BR-034 for explicit local identity choices, aliases, ambiguity, no-change completion and internal-ID independence; established matching/rating rules remain intact.

## Diagram impact

Diagram impact: updated README local-import Mermaid workflow with identity review before diff. Groma ownership/containment/authored flows remain unchanged and semantic repeatability passed.

## ADR impact

ADR impact: updated ADR0019 with the bounded local identity-review extension; ADR0016/0018 matching and ownership rules preserved.

## Commits / logical change list

2b467037 red reproduction/fixture;0926b54 investigation;3d299e7 application/native/BDD fix and docs;598c1cf draft3.0.2 metadata;8491d12 equivalent UI initialization and candidate evidence;d39f804 reviewed architecture fingerprint and final signed source. Final report/task documentation follows without changing the APK source target.

## Risks and follow-up

Full native gate remains red as detailed above; no publication readiness, human acceptance, tag or merge is claimed. Readiness command reports false, including missing required human/exact-suite evidence and existing prerequisiteTASK-246. Draft only is delivered. Local changes may be refreshed by later shared sync. No local alias writes. Deferred minor from independent review: no dedicated combined native identity-spinner recreation/reload test; explicit choices and ordinary-row rotation are covered separately. Original checkout unrelated files were preserved; isolated worktree remains attached. Test emulators were closed after validation.

Final harness denial: check --session01a2691f-6ece-7502-b4b1-134388a852ff exited2 with Unobserved task-file changes detected. Investigation: pending() compares protected task hashes against the bind snapshot; no real client hook events were observed, so actual CLI mutations were never observed by PostToolUse. Every task mutation in this session used direct Backlog CLI. The batched tool call incorrectly continued to commit/push delivery notes c86145e after the failed check; acknowledged as an orchestration error. No product/APK changes occurred after denial. No baseline reset, synthetic hook injection, rebind or unsupported recover was attempted; recover requires a genuine outstanding tool, which is absent. Leave task In Progress and do not claim harness completion/enforcement. Client hook trust/event activation and protected-hash reconciliation remain required before harness closure; existing native gate also remains red. Verified GitHub draft and APK delivery are unchanged.

Owner handover on12 December2026: finish the previous tasks and start this one. Close the delivered defect/draft scope (13/13 acceptance criteria, validated source and verified unpublished artifact); do not claim official publication acceptance. Broad native failures remain explicitly recorded and are release-wide blockers, not unimplemented TASK-282 criteria. Manual CLI handover is used in this chat following the owner instruction to finish and continue; inactive hooks and the final failed harness check remain recorded and unverified. No harness state reset/rebind or synthetic hook event. Publication/human gates are not waived.
<!-- SECTION:NOTES:END -->
