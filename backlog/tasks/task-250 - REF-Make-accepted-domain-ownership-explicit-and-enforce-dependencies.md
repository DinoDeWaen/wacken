---
id: TASK-250
title: 'REF: Make accepted domain ownership explicit and enforce dependencies'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 20:04'
labels:
  - ddd
  - architecture
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-248
references:
  - importfestivalcsvusecase
  - viewbandratingcontextusecase
  - addfestivalusecase
  - generatesharedscheduleusecase
  - catalogoperations
  - storedbandopinions
  - memberratingprojection
  - repositoryplanningdata
  - contextservices
  - reviewfestivalbandsusecase
  - archivedratingcorrectionusecase
modified_files:
  - backlog/decisions/0028-incremental-application-context-boundaries.md
  - >-
    application/src/test/java/be/wacken/planner/application/BandRatingContextTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/catalog/api/BandCatalog.java
  - >-
    application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java
  - >-
    application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java
  - >-
    application/src/main/java/be/wacken/planner/application/ImportInitialBandListUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinions.java
  - >-
    application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java
  - >-
    application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/FestivalLifecycleOperations.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/AddFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ShowFestivalStartUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ArchiveActiveFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/ArchivedRatingCorrectionUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/AddFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ShowFestivalStartUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ArchiveActiveFestivalUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/ArchivedRatingCorrectionUseCase.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/FestivalPlanningData.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java
  - >-
    application/src/main/java/be/wacken/planner/application/festival/internal/PlanningStarsProjection.java
  - >-
    application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/api/GroupPlanning.java
  - >-
    application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java
  - >-
    application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java
  - >-
    infrastructure/src/test/java/be/wacken/planner/architecture/HexagonalArchitectureTest.java
  - >-
    groma/systems/wacken/containers/android-application/components/generatesharedscheduleusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/festivalplanningdata.md
  - >-
    groma/systems/wacken/containers/android-application/components/groupplanning.md
  - >-
    groma/systems/wacken/containers/android-application/components/internal-addfestivalusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/planningstars.md
  - >-
    groma/systems/wacken/containers/android-application/components/planningstarsprojection.md
  - >-
    groma/systems/wacken/containers/android-application/components/storedbandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/repositoryplanningdata.md
  - >-
    groma/systems/wacken/containers/android-application/components/catalogoperations.md
  - >-
    groma/systems/wacken/containers/android-application/components/contextservices.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandopinions.md
  - >-
    groma/systems/wacken/containers/android-application/components/sharedschedulegenerator.md
  - >-
    groma/systems/wacken/containers/android-application/components/internal-archivedratingcorrectionusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/archiveactivefestivalusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/festivallifecycleoperations.md
  - >-
    groma/systems/wacken/containers/android-application/components/showfestivalstartusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/bandcatalog.md
  - testing/test-map.json
  - README.md
  - backlog/docs/business-requirements.md
  - >-
    groma/systems/wacken/containers/android-application/components/addfestivalusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/memberratingprojection.md
  - >-
    groma/systems/wacken/containers/android-application/components/importfestivalcsvusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/viewbandratingcontextusecase.md
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalBandsUseCase.java
  - >-
    groma/systems/wacken/containers/android-application/components/reviewfestivalbandsusecase.md
  - >-
    groma/systems/wacken/containers/android-application/components/archivedratingcorrectionusecase.md
  - tools/groma/architecture-baseline.json
  - backlog/docs/groma-domain-ownership-review-2026-12-05.md
priority: medium
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a maintainer, I want business ownership visible in code so changes stay local and context boundaries can be checked. Apply only the accepted design from the domain decision in small moves. Do not turn every subdomain into a service or move all domain classes in one unreviewable change.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given the approved context map, representative catalog, opinion, festival and planning workflows have explicit owning packages/modules and small published interfaces within the existing architecture.
- [x] #2 Existing observable outputs and atomic creation/archive/correction behavior are characterized before structural moves; no new business behavior is introduced by this refactor.
- [x] #3 Given attempted access to another context through internal implementation or repositories, architecture checks fail; supported public contracts and inward dependencies pass with positive and negative fixtures.
- [x] #4 Context ownership is reflected in the curated Groma map through its CLI; no unrelated framework, service, schema or deployment split is introduced.
- [x] #5 Package/boundary changes receive explicit approval and an ADR before coding.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Completed the approved standard-depth ownership extraction in existing modules. Recorded owner standard approval and accepted ADR0028 before coding. Characterized independent3/5/4 context and ran existing catalog, atomic creation/archive/correction and scheduling suites before moves. Extracted catalog, opinion reads, festival operations/facts and planning generation behind api/internal contracts; root constructors remain compatibility delegates, with immutable shared values inventoried. Catalog imports and canonical snapshot reads use separate narrow capabilities; no invented empty snapshot provider. Added compiled actual-main, positive call/result-access, foreign internal/repository and new unowned-client controls; exact legacy caller/port pairs replace a blanket exemption. Independent review reproduced and fixed three findings. Curated ownership/combines via pinned Groma CLI and reconciled obsolete file-level endpoint claims with a bounded source correction after prior AGENTS instructions were revoked. Reviewed all seven changed duplicate identities, inherited UI drift, scanner deltas and unchanged pins/exceptions; recorded the semantic baseline and passed its ordinary disposable-checkout gate. Inspected the exported map and catalog detail in headless Chrome after the in-app helper was unavailable. Final combined JVM/BDD, Android unit, lint and release build passed. Reporting25 and semantic-gate27 controls passed. Reconciled README, requirements, test inventory, ADR and complete validation notes. Worktree is /Users/dino/Documents/backlog/wacken/.local/domain-release-quality; original work preserved. No new product rating behavior, schema, wire contract, service, deployment, signed candidate or publication. Relevant native/system/upgrade execution remains with the milestone product/release tasks because this increment changes no UI or persisted/wire behavior.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Implemented the approved representative application ownership boundaries under ADR0027/0028. Catalog imports and canonical snapshots, accepted opinion reads, festival lifecycle/facts and schedule generation now have explicit published contracts and hidden implementations. Existing callers keep source-compatible constructors. Scheduling outcomes and atomic creation/archive/correction semantics are unchanged.

## Acceptance criteria validation

1: catalog/preferences/festival/planning api+internal packages and explicit assembly are implemented; remaining flat-package seams are inventoried in README.
2: new independent3/5/4 characterization plus existing import, atomic lifecycle/correction and generation suites passed before moves, and after each extraction.
3: compiled main-output enforcement plus positive/negative controls cover inward/public API access, foreign internals/repositories, immutable snapshot results and new unowned callers. Exact legacy caller/port pairs preserve existing clients without a blanket exemption.
4: curated Groma owns315 Java sources in100 components, preserving one system/three runtime-storage containers and13 flows. The two pre-existing TASK228 stale-row exceptions remain unchanged; no new exception.
5: owner standard approval of the concrete plan was recorded on2026-12-05; accepted ADR0028 preceded production edits.
6: README, requirements, diagrams/test inventory and ADR impacts reconciled below.
7: final validation and independent review completed as detailed here. This is a refactor completion, not delivery of the later opinion/proposal features or candidate acceptance.

## How to test

### Automated tests

Final command: ./gradlew :application:test :domain:test :application:qaTest :infrastructure:test :app:testDebugUnitTest :app:lintDebug :app:assembleRelease -Dorg.gradle.java.home=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
BUILD SUCCESSFUL,28 seconds,94 actionable tasks (81 executed,13 up-to-date).
Domain63/63; application164/164; infrastructure33/33. BDD31 reported,26 executed and5 excluded controls/system cases. Android unit273 reported,257 passed and16 fixture-dependent cases skipped. No failures/errors. Skips are not counted as executed backend/native evidence.
Initial focused application assertions passed but the project-wide coverage finalizer failed due to subset coverage; full application runs restored the required passing gate. JVM compilation uses JDK21; the system Java25 launcher emits its native-access warning without affecting the selected JDK21 daemon.

python3 -m unittest discover -s scripts/tests -p test_testing*.py:25 passed. Initial2 failures were missing pinned reporting packages in the new checkout; npm ci --prefix tools/testing --ignore-scripts restored them and the full run passed. The existing locked graph reports10 audit findings (9 moderate/1 high); no blind audit fix or release-readiness claim was made.

Pinned Bun1.4.3/Backlog1.53.0 via npm exec, bun test scripts/tests/groma-gate.test.ts:27 passed. Ordinary bun scripts/architecture/verify-groma.mjs:0 errors,100 components/315 sources/13 flows/84 individually reviewed duplicate identities; both disposable scans created0 components. build/groma-validation.json retains the report and explicit known scanner/stale-row warnings. Tool/scanner/reader pins unchanged.

git diff --check passed. Reviewed source/map checkpoint:1f412b4. Subsequent baseline/evidence changes are documentation/tooling metadata, not product source.

### Manual validation

Exported the actual map with the pinned Groma CLI and inspected it in local headless Chrome. The top-level boundaries, four added responsibilities, catalog overview and incoming composition/import/review collaborations are visible. Screenshots are retained in .local/task250-map-overview.png and .local/task250-map-catalog.png. No fabricated human usability or physical-device result.

Reproducible behavior checks are existing public use-case tests: import exact duplicates, selected-member3/5/4 context, failed atomic archive remaining active, reviewed own corrections, schedule ties/cutoff/walking outputs and read-only projection. No native UI, SQL/API or signed-upgrade run is claimed here because this increment changes no UI, schema or wire transaction; these remain mandatory at their later changed boundaries and release gate.

## TDD / BDD / approval-test evidence

Pre-refactor characterization stayed green through structural moves. New context controls initially failed because foreign internals/repos were allowed, then passed with enforcement. Independent review added failing real call/result-access and new flat-client controls; exact snapshot data allowance and frozen legacy pairs made all controls green. Existing26 BDD scenarios still execute with unchanged outputs.

## Architecture impact

Architecture-significant change: approved incremental api/internal boundaries, composition and compiled access checks inside existing modules.
Approval received: owner standard on2026-12-05 for the concrete TASK250 plan, before code.
ADR: accepted0028, linked to0027. No service/schema/API wire split.
Independent read-only review found3 actionable issues; reproduced and corrected all3. No requested review scope was declined. The final ordinary semantic gate verifies source ownership and flow integrity separately from runtime behavior.

## README impact

README impact: updated with implemented interfaces, composition and exact remaining compatibility seams; later rating features remain explicitly pending.

## Business requirements impact

Business requirements impact: updated to distinguish implemented ownership refactor from future opinion/proposal behavior; deployed rating outcomes remain unchanged.

## Diagram impact

Diagram impact: updated curated ownership/collaborations and corrected obsolete direct-call endpoints. Exact review/dispositions are in backlog/docs/groma-domain-ownership-review-2026-12-05.md. Structural changes used CLI; current-row retarget/delete is unsupported by the pinned CLI, so the disclosed bounded evidence patch was used after prior AGENTS restrictions were revoked.

## ADR impact

ADR impact: created accepted0028 with dated explicit approval, scope, alternatives and compatibility consequences.

## Commits / logical change list

1f412b4: representative context extraction, compatibility delegates, characterization and compiled controls, reviewed mappings, curated map and prerequisite accepted milestone documents.
Follow-up checkpoint records the reviewed semantic baseline, exact dispositions and final task validation. Nothing merged to main or published.

## Risks and follow-up

Direct opinions, archive suggestions, bulk review and their compatible authenticated persistence remain TASK253-255. Stable reference and manual-choice slices remain TASK251/252. Native/system/upgrade evidence, dependency audit disposition, a real signed candidate and explicit owner review remain necessary for the full milestone. The original checkout and unfinished TASK246 test were preserved; active branch is codex/domain-release-quality in the ignored isolated worktree. Prior AGENTS instructions were revoked by the owner during work; task scope, accepted design and truthful validation remain intact.

Final unsigned local APK SHA-256: f08bb724e086077da1ed925ebd2e3423808fd151c61132ae89d4528664879861 at app/build/outputs/apk/release/app-release-unsigned.apk. It is build evidence only, not a signed release candidate. Reviewed semantic baseline and disposition document are linked in modified files.
<!-- SECTION:NOTES:END -->
