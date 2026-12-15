---
id: TASK-288
title: 'REL: Finalize and merge signed 3.0.3 release'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-14 16:15'
updated_date: '2026-12-15 16:29'
labels:
  - release
  - android
dependencies: []
references:
  - wackentheme
modified_files:
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/DeliveredWorkflowSteps.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ConfirmedBandLinksFixture.java
  - >-
    application/src/qaTest/java/be/wacken/planner/application/RatingExportSteps.java
  - application/src/qaTest/resources/features/delivered-workflows.feature
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - application/src/qaTest/resources/features/rating-export-v3.feature
  - testing/catalog.json
  - testing/test-map.json
  - scripts/tests/test_bdd_runner.py
  - app/src/androidTest/java/be/wacken/planner/CriticalFlowsAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/persistence/BandOpinionDatabaseTest.java
  - app/src/androidTest/java/be/wacken/planner/SignedUpgradeInstrumentation.java
  - scripts/verify-signed-upgrade.sh
  - >-
    backlog/docs/testing/releases/doc-11 -
    Release-test-report-v3.0.3-final-1664918.md
  - >-
    backlog/docs/testing/releases/doc-12 -
    Release-test-report-v3.0.3-final-9f0e068.md
  - >-
    backlog/docs/testing/releases/doc-13 -
    Release-test-report-v3.0.3-final-a0178bd.md
  - app/src/main/java/be/wacken/planner/AppearanceController.java
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - app/src/androidTest/java/be/wacken/planner/SupportedJavaApisAndroidTest.java
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want the signed 3.0.3 release fully validated and merged to main so that the completed case-insensitive CSV import fix reaches the supported release branch. Scope: diagnose and fix existing CI failures on codex/release-3.0.3-draft; rerun complete CI; complete candidate-bound automated and manual evidence, defect retests and owner acceptance; re-evaluate readiness; then merge through a green pull request. Preserve the existing 3.0.3 APK identity unless code changes require a fresh exact-source candidate. Do not waive skipped or failed gates, fabricate physical-device outcomes, or publish/tag until readiness passes. User explicitly authorized merge on 2026-12-14; this supersedes TASK-284's earlier no-merge scope, but not the release validation gates.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 The Cucumber failure-propagation CI check passes and its failure control is still proven by the negative-path test.
- [ ] #2 API 36 and API 23 instrumentation gates pass on the final source, with no unexplained failures or skipped required tests.
- [ ] #3 All full candidate-required suites and regression gates pass with exact source-bound evidence, including real API, signed upgrade, and required native checks.
- [ ] #4 The candidate report records required manual outcomes and blocking defect retests without unresolved blockers.
- [ ] #5 The named release owner explicitly accepts the exact source, APK, and report; publication-readiness exits successfully without override.
- [ ] #6 The release pull request targets main and all required CI checks pass before merge.
- [ ] #7 The merge to main is verified and the release task contains the complete validation package.
- [ ] #8 README impact: none, because this task completes validation and integration of the already-documented 3.0.3 release scope.
- [ ] #9 Business requirements impact: none, because this task does not change product behavior or scope.
- [ ] #10 Diagram impact: none, because this task changes no architecture or workflow boundaries.
- [ ] #11 ADR impact: none, because this task makes no architecture-significant decision.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Inspect the failed 3.0.3 CI run and retained artifacts for the Cucumber failure-propagation gate and API 23/36 native history/recreation regressions; compare exact source SHA and recent changes.
2. Build deterministic, red-capable reproductions at the narrowest real seams (Cucumber runner control and Android lifecycle/data persistence) before changing code.
3. Rank falsifiable root-cause hypotheses from the logs and reproduce each failure; identify the responsible component and preserve existing behavior with targeted regression tests.
4. Implement the smallest root-cause fixes, recording every changed file through Backlog CLI before editing; architecture impact is expected none unless evidence proves otherwise, in which case stop for approval.
5. Run targeted red/green tests, Cucumber positive and negative controls, API 23 and API 36 instrumentation, full CI and candidate-bound signed-upgrade/API/release gates. Regenerate exact-source evidence if APK/source changes.
6. Record remaining manual outcomes, owner acceptance and readiness; merge to main only when all required gates pass.
Depth: full release validation due Android persistence, Cucumber runner reliability, signing and publication gates. Preserve the existing architecture and release identity unless code changes require a fresh exact-source candidate. README, business requirements, diagram and ADR impact are expected none for fixes that preserve documented product behavior; reassess if scope changes. Risks: API23 local availability, environment-dependent failure collection and stale signed-candidate evidence.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Blocker diagnosis and local fix evidence

- CI Cucumber runner control itself passed its intentional undefined, pending, failure and empty-selection negative controls. The normal catalog comparison failed because the implemented rating-export-v3 scenarios were absent from the catalog. Added the five cases and split the multi-outcome outline into individually tagged scenarios. The runner now checks exact catalog IDs and explicit expected execution counts for existing outlines.
- The new confirmed-link port made four QA step definitions fail to compile; updated both step classes to use an in-memory acknowledged-link fixture. Updated their assertions to check the confirmed canonical target while preserving original uploaded lineup entries, matching TASK-246 behavior.
- API 36 detail assertion expected an obsolete deleted-source marker; corrected it to the current visible text. The recreation failure expected an internal festival ID in the visible label; corrected it to the current name-only label while retaining archived read-only and rating preservation assertions.
- Full API 36 run completed 130 tests with 129 passing and one Room 12 integration fixture failure: it registered migration 12->13 but omitted 13->14. Added the current migration and an assertion for the confirmed-link table. The focused real Room upgrade test then passed on API 36. Full API 36 rerun remains delegated to final CI.
- Local verification passed: `:application:qaTest`; the complete `scripts/tests/test_bdd_runner.py` including negative controls; both corrected CriticalFlows API 36 cases; and the focused actual Room 12->14 migration test. No API 23 result is claimed locally.

## Follow-up CI finding

PR CI run 49381846926 passed the Backlog harness, main test/build job, architecture/Groma gate, and both API 23 and API 36 instrumentation jobs. The dashboard job then rejected stale test-map hashes for the Android critical-flow tests, Room upgrade fixture, Cucumber runner, and two feature files. Refreshed all affected mapping hashes and rationales, and added a separate catalogued/tagged no-match BDD case so each linking outcome is attributable. Local retest: all31 `test_testing*.py` tests pass after installing the pinned reporting dependencies; `test_bdd_runner.py` passes with the four failure controls and declared example counts; inventory reports no changed/stale mappings or discovery issues; JSON and diff checks pass.

Follow-up release probe blocker: Room12 baseline candidate migrates to Room14 after TASK-246. Updated signed-upgrade instrumentation to assert schema 14 and confirmed_band_links, and aligned the script's red-control message. Refresh source mapping and rerun against the final signed candidate.

Final-source CI on a0178bda25ce6f79285bdf3aeb8fae3563b01fdb: both push run 49387587874 and PR run 49387608574 passed main tests/build, API23, API36, Backlog lifecycle, Groma, and dashboard. Earlier domain CI failure was Maven Central HTTP 429; the rerun passed. Candidate build record 322a4aed-c8f9-4a6f-8775-b9f8274008f1 binds signed APK SHA256 49679584b9537583ade5d10b30611caab6a82f43179ccf1915aeb891699700d9; exact asset staged on existing draft release. Candidate report doc-13 records source/APK identity. Readiness remains blocked: Android JVM debug/release suites are skipped because fixture cases are policy-gated; API23/API36 evidence is source-bound but not candidate-APK-bound; signed-upgrade instrumentation itself reached PASS once, but evidence collection rejected a reused report directory, and clean retry was disrupted by emulator startup/service failures. Owner manual checklist and exact candidate acceptance remain Not run/Not accepted. Do not merge until candidate-bound automation, passing signed-upgrade evidence, actual owner outcomes, and explicit owner acceptance satisfy readiness.

Correction to the previous status: the clean signed-upgrade gate passed on the exact candidate source a0178bda25ce6f79285bdf3aeb8fae3563b01fdb and exact candidate APK SHA256 49679584b9537583ade5d10b30611caab6a82f43179ccf1915aeb891699700d9. Evidence a5fc2012-4f72-4d5a-80d7-4090644bfdce includes fresh report files and the Room12-to-14 preservation result. CI reruns on d9bef51f45ffcf52a193aef64fac3b780e682a62 all passed, including both native API matrices. Candidate readiness still blocks on candidate-bound native API23/API36 evidence, intentionally skipped Android JVM cases, 56 unrecorded human cases, and missing exact-candidate owner acceptance.

Exact candidate-bound signed-upgrade validation is now green on source a0178bda25ce6f79285bdf3aeb8fae3563b01fdb: the report-directory freshness issue was fixed by passing the runner a fresh '*.txt' file glob. Passing evidence is a5fc2012-4f72-4d5a-80d7-4090644bfdce; it binds APK SHA256 49679584b9537583ade5d10b30611caab6a82f43179ccf1915aeb891699700d9 and verifies versionCode 45->48, Room12->14 state preservation and confirmed_band_links. Candidate report doc-13 has been refreshed. Latest CI at d9bef51 is green on both push and PR workflows. Readiness remains blocked by 2 skipped JVM suites, candidate-bound native API23/API36 evidence, all 56 human checklist rows, and exact candidate owner acceptance.

Candidate-bound API36 instrumentation was attempted against the exact release APK and same-signer release-variant test APK. The app launches standalone, but under instrumentation the test/classloader run fails with desugared-library NoSuchMethodError (j$.util.Map569XlEL.computeIfAbsent and j$.nio.file.Files.walk) plus dependent Activity timeouts. Debug API36 CI remains green; release-variant candidate API36 is recorded failed in doc-13 and readiness. API23 candidate-bound native evidence is unavailable locally; source-bound CI passes. Do not mask these results or mark the candidate native gate passed until the test harness can validate the actual APK or the release owner supplies an approved disposition.

Follow-up candidate API36 gate: the native suite was run against the exact release APK and same-signer release-variant instrumentation, including through Gradle connectedReleaseAndroidTest. It fails before assertions because the instrumentation classloader supplies a desugared j$ library missing Map569XlEL.computeIfAbsent; the debug API36 CI suite passes and the release APK launches standalone. Evidence d42f693f-8dbe-4470-bac8-bbdac4f61993 is retained as failed. This is an unresolved release-test harness compatibility blocker, not evidence that the standalone candidate crashes. API23 candidate-bound suite is still missing, both Android JVM suite records remain skipped under their declared API gate policy, and 58 human rows plus owner acceptance are still outstanding.

Candidate API36 root-cause follow-up: the release instrumentation process loads a partial j$ helper from the test APK, which shadows target APK desugared methods. The exact candidate launch failed at AppearanceController.bind(Map.computeIfAbsent); file-backed test teardown also failed at Files.walk. Reproduced that placing the full desugar library on androidTestImplementation is invalid for minSdk 23 (D8 MethodHandle errors), so that probe was not retained. Replaced the UI binding map default call with equivalent explicit get/put and changed only test-directory cleanup to java.io.File recursion. Debug androidTest Java compilation passes after these edits. Exact signed release instrumentation and a fresh candidate build are still required; source changes will require new candidate evidence and owner acceptance. Owner has confirmed availability of manual results but has not yet supplied the recorded rows or exact-candidate acceptance.

The first signed API36 rerun verified the AppearanceAndroidTest launch path after the temporary get/put change, but broader tests still failed because the instrumentation APK shadows additional desugared helpers used by app and Room code (Optional.map and DesugarCollections.synchronizedMap). The temporary production change will be removed; the compatibility fix is being narrowed to instrumentation test API coverage and teardown, preserving the release app behavior.

The final direction is test-only: SupportedJavaApisAndroidTest now directly executes Optional.map, Map.computeIfAbsent and Collections.synchronizedMap so the Android instrumentation APK contains the desugar helper methods used by app/Room code. Candidate app logic is restored unchanged. API36 release instrumentation must confirm these helpers resolve and all 130 tests pass before this can count as a fix.

Test-map review: updated SupportedJavaApisAndroidTest source hash and rationale after reading the changed test. Its new native test intentionally exercises the three Java desugaring helpers that the candidate app and Room invoke, in the same instrumentation process.

Exact candidate API36 release-variant run record 9a2b0acf-8d36-4bb1-bab8-7d1a0eb6910d bound source 78cd0e6c08f9b66eb256ae8d07f7739a588792fc and APK SHA256 15d9e7a18f96dd592485d1243813bea8c7ac04d65766928e5de6e50db7bea515. The run initially failed to install because the Gradle invocation lacked release signing credentials; after loading the release key without printing secrets, a signed same-source rerun started 131 tests and failed 116 due one additional missing desugared API, Optional.filter. Map.computeIfAbsent and Collections.synchronizedMap no longer appear as failures. Added Optional.filter to the native compatibility test; update its reviewed hash and rerun.

Test-map review: updated SupportedJavaApisAndroidTest source SHA256 to 35c507b3cf40f7b3c4aa972c7bfd4f39eda5d1a1364aa30bb4bebea42e9e8790 after reviewing its additional Optional.filter assertion. Its purpose remains native API compatibility; no product behavior changed.

Final API36 candidate harness follow-up: expanded SupportedJavaApisAndroidTest to exercise app/Room desugared helpers across Optional, ConcurrentMap, Collectors/Comparator, java.time, and NIO. Full API36 release instrumentation passed 131 tests on the signed APK (evidence 608a7456-7fcb-487a-b2fb-6d39b1a1d98d); this run used source 2fcfc24 with the test-only fixture/map changes uncommitted. A clean committed-source/candidate-bound rerun is still required. Test-map hash matches fixture SHA256 80b39dda781e5f938b48f4adda2ecbbf1a731f661dec42a296ec25b89c3df640. Owner approval received for source 2fcfc24 and APK SHA256 57c8e61ba1c06f01d87bb41fadecfbeb977665f95d7adbdd6f9b82f3c955e092; a new source commit/candidate requires exact-source acceptance. Manual checklist still has 58 rows with no supplied owner observations. API23 candidate-bound native evidence also remains outstanding.
<!-- SECTION:NOTES:END -->
