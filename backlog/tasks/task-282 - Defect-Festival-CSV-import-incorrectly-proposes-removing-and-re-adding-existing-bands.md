---
id: TASK-282
title: >-
  Defect: Festival CSV import incorrectly proposes removing and re-adding
  existing bands
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-12 07:20'
updated_date: '2026-12-12 07:28'
labels:
  - bug
  - festival-csv-import
  - canonical-band-identity
dependencies: []
references:
  - reviewfestivalcsvusecase
modified_files:
  - application/src/test/resources/summer_breeze_2027_import.csv
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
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
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed: located the exact reported 91-row CSV; compared it with the checked-in 63-band baseline; traced exact-name parsing, natural-key change detection, metadata retention and Room lineup writes. Recorded ADR0016/0018/0019 compliance and source/case/ID findings.
2. Completed red: committed the real CSV fixture and public review/apply regression at 2b467037; isolated execution reproduced the Abbie Falls ADD/REMOVE defect (14 existing tests passed, 1 regression failed). Nine focused exact-name/no-write and reviewed group-creation characterization tests passed.
3. Decision pending: owner instructed continued investigation without extending the workflow. No production changes. Standard proposal remains explicit canonical identity review before local diffs; automatic case/fuzzy merging would change approved rules. Obtain approval before the extension and document the accepted ADR impact.
4. After approval: implement the smallest green slice at existing application/Android seams, then refactor; cover explicit aliases/ambiguity, performance references, genuine additions/removals, stale reviews, repeated imports and native metadata/rating/history preservation. Update README, CSV schema, business requirements and reviewed test mappings; run applicable JVM/BDD/lint/native/API checks.
5. After validated fix: finalize delivery package and commit task-owned changes. Prepare v3.0.2/code47 from a clean checkout, build and verify signed APK, run applicable release/upgrade gates and create the requested unpublished GitHub draft. Do not tag/publish or claim release readiness while the regression is red.
Depth: standard, reusing existing domain/application rules and review concepts. No backend/schema/dependency change proposed. Deviation: original checkout has an unrelated untracked test that does not compile, so validation moved to attached clean worktree /Users/dino/.codex/worktrees/task-282/wacken. Production, README, business requirements, diagrams and ADRs remain unchanged at this investigation checkpoint. Native/real SQL/upgrade validation is pending the authorized fix.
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
<!-- SECTION:NOTES:END -->
