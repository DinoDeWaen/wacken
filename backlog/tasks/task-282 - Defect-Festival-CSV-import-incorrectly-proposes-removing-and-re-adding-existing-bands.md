---
id: TASK-282
title: >-
  Defect: Festival CSV import incorrectly proposes removing and re-adding
  existing bands
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-12 07:20'
updated_date: '2026-12-12 09:09'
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
- [ ] #2 Given an identical lineup has already been imported, when it is imported again, then the review proposes no changes.
- [ ] #3 An exact band-name match with a different CSV ID does not produce a removal and addition.
- [ ] #4 Capitalisation and whitespace differences are handled consistently with the approved identity rules.
- [ ] #5 Confirmed aliases and potential identity matches are handled through the approved review workflow.
- [ ] #6 Ambiguous matches never result in automatic identity merging.
- [ ] #7 Only genuinely new bands are proposed as additions.
- [ ] #8 Only genuinely absent lineup entries are proposed as removals.
- [ ] #9 Canonical identities, metadata, music links, personal ratings, planning ratings, after-ratings and rating history are preserved.
- [ ] #10 Importing and accepting no changes performs no destructive writes.
- [x] #11 The actual Summer Breeze 2027 CSV is included as a regression fixture.
- [ ] #12 The README and CSV schema documentation accurately describe identity matching and ID requirements.
- [ ] #13 A new unpublished GitHub draft release contains the signed 3.0.2/code47 APK, source and digest/signature evidence, with validation failures and pending owner/publication gates stated explicitly.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Resume committed red regression in isolated codex/task-282-release worktree; bind session and record renewed fix instruction and exact approval scope.
2. At ReviewFestivalCsvUseCase.review/apply, stage existing canonical suggestions for nonexact/alias names and suppress premature band additions/removals. Resolve explicit choices against immutable review state before diffing, including performance references; reject stale/forged choices and block unresolved applies. Keep exact matches and genuinely new unchecked row additions, all metadata and ratings.
3. Extend LocalCsvImportReviewDialog with retained explicit identity choices and a no-changes completion; wire cached aliases through AppRepositories. Add application and native regressions before each slice, plus executable BDD. Group-wide creation remains unchanged.
4. Document identity/CSV-ID semantics, business workflow and ADR; review test inventory. Run full JVM/QA/lint, native preservation and real festival creation gates; inspect final diff.
5. Finalize task validation package and commits. Prepare v3.0.2/code47 signed APK and requested unpublished GitHub draft from clean source, retaining publication/owner gates. Report exact validation limits rather than claiming unpublished draft acceptance.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no for the current diagnosis/regression-only phase. Production workflow extension is architecture-significant and awaiting explicit human approval. Root cause evidence: Downloads/summer_breeze_2027_import.csv contains ABBIE FALLS whereas data/summer-breeze-2027/bands.csv contains Abbie Falls. ReviewFestivalCsvUseCase.parse matches exact names and preview uses canonical name as persisted identity; CSV band_id is only validated/referenced. ADR0018 requires explicit nonexact/alias choices; ADR0019 currently has no local identity-choice flow. Proposed standard option: reuse existing identity review before local diff, requiring explicit choices for case/spacing/aliases/ambiguous suggestions and preserving exact matching. Minimal alternative: block nonexact candidate rows with no resolution flow; insufficient for the requested usable import. Maximum alternative: new generalized shared import service; unnecessary and out of scope. Recommended option changes application review and Android orchestration only, preserves domain policies/ports/persistence and group creation, requires README/schema/business documentation and ADR update after approval.

Added the actual Downloads Summer Breeze 2027 import CSV as a regression fixture. Harness bind succeeded, but doctor reports observedEvents empty and activationVerified false; the real empty patch was rejected by the patch tool, not by a harness hook. No enforcement activation is claimed.

Regression seam: existing public ReviewFestivalCsvUseCase.review/apply, as approved and covered by ADR0019 and its existing application tests. Added reported-uppercase fixture regression and characterization that exact names with changed generated IDs/surrounding whitespace already produce no changes and no writes. Fixture preserves CSV values with normalized line endings.

## Investigation checkpoint — 12 December 2026

Owner decision: Keep investigating; do not extend the workflow yet. No production workflow or matching-policy change is authorized by this decision. The subsequent supplied file path confirms the exact Downloads CSV already used.

## Reproduction and root cause

Actual input: /Users/dino/Downloads/summer_breeze_2027_import.csv, SHA-256 36bdaeaa12930036c9937e3934a70275fd3786ac76b3a597784bf81abcea6f03. Regression fixture contains identical CSV values with normalized line endings (SHA-256 f6336a6e9a763ae97fda940375f609cb5ff9ba5dfc92ff93996a9524aa6efacf).

Compared with the checked-in 63-band Summer Breeze baseline, the input has 91 rows, 17 columns and no duplicate IDs. There are 61 shared IDs; all 61 names differ only in capitalisation. Abbie Falls and ABBIE FALLS have the same abbie-falls CSV ID. Thirty IDs occur only in the new file and two prior IDs are absent. One apparent replacement is the spelling difference Fleshgod Apocalypse versus FLESHGOD APOCALPYSE; Regarde Les Hommes Tomber is absent. These are source comparisons, not assertions about the current device or live canonical catalog.

ReviewFestivalCsvUseCase.parse uses exact Band.name equality for metadata reuse. preview keys local persisted identity by name. A case difference therefore becomes a separate ADD plus REMOVE. CSV IDs resolve companion references and are not persisted canonical IDs. Changing only a CSV ID already causes no change. FestivalCsvReader trims surrounding whitespace; internal spacing/case remain nonexact. The input file uppercases prior names; the local review lacks an explicit identity-resolution stage. Both facts contribute; there is no evidence that regenerated IDs cause this reproduction.

ADR0016 preserves canonical metadata and scoped opinions. ADR0018 permits exact automatic reuse and requires explicit nonexact/alias choices. ADR0019 deliberately uses natural local identities with no fuzzy inference. Automatically lowercasing matches would change approved rules. Existing ReviewFestivalBandsUseCase can propose fuzzy/alias candidates without selecting them, but it is currently used for group creation, not the local five-file import. Local imports have no alias input and cannot honor confirmed aliases through that workflow today.

## Risk assessment

Inspection of publish, RoomBandRepository and RoomFestivalLineupRepository shows that accepted removals keep the canonical catalog and replace only the active lineup scope. The importer has no rating repository or remote write port. Accepting the uppercase addition/removal can therefore leave ratings, metadata and history under the original name while the active lineup points at a new uppercase name with missing metadata/ratings. This is apparent disconnection, not demonstrated deletion of rating/history rows. Existing nonempty metadata survives on the original band. Empty accepted choices return before any transaction/write. No device/live data was modified. Native preservation and real-service creation gates have not been rerun for a fix because no production fix is authorized yet.

## Test evidence

Original checkout regression attempt failed compilation in the pre-existing unrelated AtomicBandLinkingUseCaseTest (missing ImportedBandLinkGateway and incompatible FestivalLineupEntry constructor); those files were preserved.

Isolated checkout: /Users/dino/.codex/worktrees/task-282/wacken, branch codex/task-282-release, source checkpoint 2b467037. JAVA_HOME is Temurin21. Command: ./gradlew :application:test --tests *ReviewFestivalCsvUseCaseTest -x :application:jacocoTestCoverageVerification. Result: 15 executed, 14 passed, reported uppercase regression FAILED at line43 as expected. This is intentional red evidence, not successful validation or release readiness. Coverage gate omitted for focused runs only.

Focused characterization command: ./gradlew :application:test --tests *ReviewFestivalBandsUseCaseTest --tests *AddFestivalUseCaseTest --tests *ReviewFestivalCsvUseCaseTest.exactNameWithDifferentCsvIdAndSurroundingWhitespaceIsAlreadyUnchanged -x :application:jacocoTestCoverageVerification. Result: BUILD SUCCESSFUL, 9 tests, zero skipped/failures. This proves existing exact matching/no-write behavior and controlled application creation contracts, not actual Android/SQL execution.

## Scope and next decision

Remain In Progress at red. Production source unchanged. Proposed fix still requires approval to extend local review with explicit canonical choices before diffing, preserving the existing rules. No automatic fuzzy/case merge, new service/schema/dependency, or requirement for users to retrieve internal IDs. Existing post-import linking does not satisfy avoiding the misleading proposal before import. Once an approach is approved, resume green/refactor, BDD and native/data-preservation validation, documentation and release packaging.

## Draft release

GitHub currently has unpublished v3.0.1 plus published v3.0. The proposed next patch draft is v3.0.2; no version metadata, APK, tag or GitHub draft was created for TASK-282. A failing unresolved defect checkpoint is not a release candidate. Keep the requested new draft release pending until the approved fix and required checks exist.

README impact: none, because this checkpoint adds reproduction evidence only; implementation documentation remains required by AC12.
Business requirements impact: none, because approved matching rules and public behavior have not changed.
Diagram impact: none, because no production responsibility or collaboration changed.
ADR impact: none, because the proposed workflow extension was not approved or implemented.

Harness: source edits were checkpointed through CLI; binding succeeded, doctor reported no observed events and activationVerified false. Do not claim active hook enforcement. Reproduction commit contains only task-owned test/fixture/task state; unrelated original checkout files remain intact.

Architecture-significant change: yes. Approval received: after the diagnosed root cause, explicit-review proposal and investigation-only checkpoint were explained, the owner requested please fix this on 12 December 2026. Proceed with that described explicit identity-review extension; retain exact matching and require explicit choices for nonexact/alias suggestions. This does not authorize automatic case/fuzzy merging, schema/backend changes or publication. Implementation will add immutable pending identity proposals to local review, resolve explicit choices before diffing and preserve retained Android decisions. Local alias proposals come from the existing Room cache; no new aliases are written by local import. README/business/schema/ADR documentation and regression/native checks are in scope.

First green slice: nonexact candidate rows require explicit identity choices; pending rows cannot imply lineup removals. Added immutable proposals, stale/forged choice checks, cached-alias suggestions and canonical companion-reference translation. Empty acceptance remains write-free.

RED: explicit alias and case variants resolving to one canonical identity produced duplicate invalid rows. GREEN change deduplicates distinct explicitly resolved spellings only when their effective metadata is identical; unreviewed duplicate rows and conflicting proposals stay invalid.

Native RED confirmed: actual dialog lacked identity controls (NoSuchFieldException identities). Added retained, unchecked per-band choices, worker resolution, reload clearing choices and Done for no-change imports; no local alias writes.

Reviewed mapping boundaries: modified JVM tests remain application-component with controlled repositories; native Room/UI test remains native-device; new Gherkin examples remain controlled application-component cases. Updated only these reviewed source digests.

Fresh read-only reviewer found no Critical/Important Spec or Standards issues. Deferred minor: dedicated native spinner-choice recreation/reload test; existing ordinary-row rotation and new explicit-choice tests pass separately. Identity choices are in retained state; process loss still requires reselection.

Validation: full JVM/application QA/coverage/ArchUnit/Android unit/lintDebug command passed. Real PostgreSQL/PostgREST creation gate passed after adding ANDROID_HOME (first attempt stopped for missing SDK configuration). Seven focused native local CSV tests passed including new explicit-choice/no-write regression. Full native API36 suite executed125:116 passed,9 failed, all in CriticalFlowsAndroidTest (navigation/activity waits, two old detail assertions and accessibility waits). Baseline comparison is running; no full-native success, owner acceptance or publication readiness is claimed. Groma fixtures ran; semantic gate requires committing the reviewed source first. A new draft remains unpublished and must expose these limits.

Signed clean-source draft1 built from598c1cf, record5e8f44de-1501-4a13-9db0-b0e260acd0b4. APK SHA256 ac3a7af427911a92e59b74bc9cb85ae5c7560e511671efda0d7a8caa36323a32, version3.0.2/code47, package be.wacken.planner, minSdk23, v1/v2 signatures verified, stable signer ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. Candidate report doc-8 generated with human acceptance Not accepted. Original baseline CriticalFlows32 tests:30 pass, same two detail/return assertions fail; remaining seven full-suite wait failures are not yet proven baseline failures.

Reviewed app/build.gradle inventory change: only versionName3.0.2/versionCode47 changed; lintDebug static contract is unchanged. Updated its reviewed digest. Reporting tests had two dependency failures before npm ci, then only this expected stale version-file mapping; rerun follows.

Scanner investigation: the only added compiler diagnostic is LocalCsvImportReviewDialog line134 inferring ArrayList(List.of(...)) under the source-only scanner. Replaced that initialization with explicit adds while preserving options and ordinary javac behavior. The changed duplicate group is the same previously reviewed constructor-injection/null-check group, with only the local review constructor gaining its cached-alias supplier; no new shared policy or component. Original product baseline Groma gate passes. Exact additional deferred/external-call facts are under review; no baseline accepted yet.

Architecture baseline review completed independently:111 components/353 owned sources/14 flows and pins/exceptions/semantic architecture unchanged; no missing sources. Existing constructor duplicate group16e3432b5da5abc51a75e1e030e84e5b5e6092983d9e07670fea5a1236315e7e rekeys to cd1436423a3b55469cb90d3ca6adf2088a65c84dbafa9c479bdf6f30dc18c561 solely because ReviewFestivalCsvUseCase gains Supplier<List<ConfirmedBandAlias>>. Same13 constructor members and assignment/null-check tokens; existing independent-responsibility rationale extended to cached alias supplier. Compiler warning categories/counts match baseline after UI initialization refinement. Informational method references250→254, missing external types5073→5105, unresolved calls11736→11917 reflect new Android widgets/callbacks/review streams. Coverage rises2891/1758/15209→2920/1764/15419 operations/tokenized/invocations. External candidate inspected before recording; no new exception, no dropped coverage, no blanket suppression. Native final local suite7/7 passed again. CriticalFlows isolated candidate32/30pass/2fail matches baseline32/30pass/2fail exactly; full-run seven additional waits remain order/timing evidence, not waived.
<!-- SECTION:NOTES:END -->
