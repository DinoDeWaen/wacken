---
id: TASK-250
title: 'REF: Make accepted domain ownership explicit and enforce dependencies'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 19:42'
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
priority: medium
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a maintainer, I want business ownership visible in code so changes stay local and context boundaries can be checked. Apply only the accepted design from the domain decision in small moves. Do not turn every subdomain into a service or move all domain classes in one unreviewable change.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given the approved context map, representative catalog, opinion, festival and planning workflows have explicit owning packages/modules and small published interfaces within the existing architecture.
- [ ] #2 Existing observable outputs and atomic creation/archive/correction behavior are characterized before structural moves; no new business behavior is introduced by this refactor.
- [ ] #3 Given attempted access to another context through internal implementation or repositories, architecture checks fail; supported public contracts and inward dependencies pass with positive and negative fixtures.
- [ ] #4 Context ownership is reflected in the curated Groma map through its CLI; no unrelated framework, service, schema or deployment split is introduced.
- [ ] #5 Package/boundary changes receive explicit approval and an ADR before coding.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
## TASK250 concrete standard boundary plan

Standard-depth behavior-preserving refactor under ADR0027, within the existing domain/application/infrastructure/app modules. No framework, service, schema, wire contract or deployment split.

### Packages and contracts

Under application/src/main/java/be/wacken/planner/application add:
- catalog.api.BandCatalog and catalog.internal: existing canonical snapshot reads and catalog imports. Move ImportInitialBandListUseCase implementation here; preserve exact-name reuse and duplicate counts.
- preferences.api.BandOpinions and preferences.internal: accepted own opinion by member/band and own opinion list, adapting PersonalBandRatingRepository. ViewBandRatingContextUseCase consumes this contract for its opinion leg; combined context output stays unchanged. Direct editing/proposals remain TASK253-255.
- festival.api.FestivalLifecycleOperations and festival.internal: start/create/archive/reviewed-correction operations. Move ShowFestivalStartUseCase, AddFestivalUseCase, ArchiveActiveFestivalUseCase and ArchivedRatingCorrectionUseCase implementations. Keep existing whole-transaction outbound gateways, current promotion behavior and result contracts.
- festival.api.FestivalPlanningData: performances, festival-scoped planning ratings and stage-distance facts from a festival.internal repository adapter. Preserve scope and read cadence.
- planning.api.GroupPlanning and planning.internal: SharedSchedule generate(). Move GenerateSharedScheduleUseCase implementation, consuming FestivalPlanningData rather than foreign repositories. Preserve policies, cutoff, conflict ordering, candidates and generated evidence; manual-choice extraction remains TASK252.
- assembly.ContextServices: sole application composition entry constructing internal implementations from existing ports/data, never injected domain policies.

Keep existing root public constructors/methods as thin source-compatible delegates where needed; inventory these exact compatibility entry points. Shared current immutable result/value types stay in place in this increment. Shared MemberRatingProjection stays single-owned behind a narrow read-only projection contract, without copied logic.

### Dependency checks

Extend existing infrastructure/src/test/java/be/wacken/planner/architecture checks using pinned ArchUnit1.5.1/JUnit5; no added dependency. Import all actual main outputs; missing/empty imports still fail.
Owned contexts use their own internals, shared immutable legacy values, inward domain values and named published APIs. Foreign *.internal access fails; only explicit assembly may construct/wire implementations.
Foreign repository access fails: BandRepository belongs to catalog; PersonalBandRatingRepository to preferences; lifecycle/lineup/planning/after/history ports to festival. Planning consumes FestivalPlanningData. Gateway access stays with owning implementation/bootstrap/adapters. Inventory unrelated legacy flat-package code rather than claiming it migrated or blanket-exempting new clients.
Compiled positive/negative fixtures cover public calls, inward dependencies, allowed composition, foreign internals and foreign repositories. Callers/fixtures provide business facts, never rule/updater/policy objects.

### Execution and verification

1. Preserve original checkout and unrelated TASK246 work. It currently fails application test compilation because untracked AtomicBandLinkingUseCaseTest references absent ImportedBandLinkGateway and four-argument FestivalLineupEntry.
2. Use managed worktree /Users/dino/.codex/worktrees/domain-release-quality/wacken on codex/domain-release-quality, based on f206584264a99f395bc0faee610b99f66df9fc69 with accepted milestone documentation/task state copied. Domain/application/infrastructure/BDD baseline passed here:16 tasks executed,12 seconds.
3. Before moves, add/verify characterization through current public seams for exact catalog duplicate output, selected3/5/4 context, atomic creation/archive/correction outcomes and schedule outputs. Preserve current unconditional archive promotion during this refactor.
4. After explicit approval, record accepted implementation ADR0028 and extract one context at a time; run affected characterization after each. Add failing architecture fixtures before enforcement; prove actual production classes plus positive/negative controls.
5. Update affected Android/bootstrap/QA imports/wiring only. Run combined JVM/BDD, Android units/build/lint and appropriate native checks. Reconcile test-level inventory after reviewing changed tests.
6. Maintain Groma through CLI only, review exact changed identities/collaborations, rendered map and external proposed semantic baseline before intentional baseline update. Run gate fixtures and pinned semantic validation against committed task changes.
7. Update README/package/compatibility map, business-requirement no-behavior-change note, diagrams and ADR impact with canonical delivery notes. Run required fresh release APK build and independent review. Complete validation and commit TASK250 before unrelated task work. No main merge/publication on incomplete evidence.

### Architecture approval request

Task: TASK250 - Make accepted domain ownership explicit and enforce dependencies.

Proposed architectural change: named api/internal application packages and business interfaces above, explicit assembly construction and compiled context-access checks. Existing domain values and database/wire contracts stay compatible.
Why: make accepted ownership enforceable in representative catalog/opinion/festival/planning paths without a big-bang migration.

Alternatives:
1. Minimal: documentation/annotations only; insufficient foreign-internal/repository protection.
2. Standard: named incremental contexts and narrow interfaces, coordinated transactions retained; recommended.
3. Maximum: move every class or split services/databases; excessive and outside task scope.

Impact:
- Domain model: existing values/policies and rating behavior preserved.
- Application layer: four api/internal boundaries, thin composition, inventoried compatibility delegates.
- Ports/adapters: narrow business contracts; atomic outbound gateway semantics unchanged.
- Infrastructure: existing adapters/ArchUnit dependency; no schema/live service change.
- Tests: pre-move characterization, dependency fixtures, BDD/JVM/native/build/lint and semantic-map gates.
- README: package/interface/compatibility map.
- Diagrams: curated Groma source ownership and rendered collaboration review through CLI.
- ADR: implementation ADR0028 before coding, linked to accepted ADR0027.

Approval needed: approve this concrete TASK250 standard boundary plan before production moves. This does not approve unspecified future schema/RPC changes or final release acceptance. Milestone work remains active after the decision; later tasks stay within explicitly approved scope.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Milestone continuation preflight — 2026-12-05

Owner requested completion of the full milestone; remaining tasks will be executed sequentially in dependency order. TASK250 is the only active implementation task. Accepted ADR0027 remains the design source; its explicit limitation requires approval of the concrete TASK250 package/interface plan before production moves.

Original checkout baseline: application test compilation fails on pre-existing untracked AtomicBandLinkingUseCaseTest (TASK246), which expects ImportedBandLinkGateway and four-argument FestivalLineupEntry not present in the committed implementation. Preserved that work unchanged.

Created managed worktree /Users/dino/.codex/worktrees/domain-release-quality/wacken on codex/domain-release-quality from f206584264a99f395bc0faee610b99f66df9fc69. Copied only current governing instructions, accepted TASK248 documents and milestone task definitions/state. Original checkout retained. Native attachment is the active milestone workspace.

Baseline command: ANDROID_HOME=/Users/dino/Library/Android/sdk JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :domain:test :application:test :infrastructure:test :application:qaTest
Result: BUILD SUCCESSFUL,12 seconds,16 tasks executed. XML: domain63/63, application163/163, infrastructure29/29; BDD31 reported,26 executed and5 skipped/excluded. No failures/errors. Excluded control/system cases are not claimed as executed SQL/API evidence. Baseline tests are under each module build/test-results.

Concrete api/internal packages, public contracts, composition rule, compatibility inventory and ArchUnit fixtures are specified in the CLI plan. No production code, schema, live database, curated map or release changed. Architecture approval question presented to owner; no acceptance checkbox inferred from silence.

Environment gaps for later gates: adb currently reports no device; Docker daemon socket absent. These are preparation requirements, not completed native/database validation. TASK266 still requires a genuine signed candidate, human cases and explicit exact-candidate owner acceptance; milestone completion cannot be claimed now.

Owner replied standard on 2026-12-05 to the concrete TASK250 boundary plan. Approval covers the named api/internal packages, narrow contracts, composition and compiled access checks; unchanged behavior and atomic gateways. Continuing in the isolated worktree. No later schema/RPC change or release accepted.

Ruling: split the approved catalog API into import operations and a narrow nested Snapshots read capability, wiring the existing identity-review workflow to the latter. This avoids an invented empty snapshot provider in the legacy import-only constructor and grants review no catalog writes. Same approved ownership and unchanged outputs; no new architecture scope. Cost if wrong: review/catalog behavior regressions are covered by existing public tests. Worktree relocated with Git and reattached at /Users/dino/Documents/backlog/wacken/.local/domain-release-quality inside the permitted ignored root; old attachment removed, original checkout preserved.

Independent review identified three issues: unowned application clients could bypass storage ownership, the immutable catalog Snapshot was rejected for a supported festival API caller, and authored Groma file rows still named pre-extraction direct calls. Reproduced rule failures, then fixed them with frozen exact legacy caller/port pairs, an exact immutable-result allowance and a real method-call/result-access positive fixture. Complete application/infrastructure suites now pass. Retargeted the obsolete file-level map evidence to the actual implementation/adapter files and removed redundant replaced projection/opinion rows. Groma CLI lacks a current-row retarget/delete operation, so this bounded evidence correction used a source patch after the owner revoked prior AGENTS restrictions; structural ownership/combines remain CLI-maintained. The original shared-calendar flow adjacency remains valid. Refreshed the reviewed architecture-test mapping. No product rating behavior changed.
<!-- SECTION:NOTES:END -->
