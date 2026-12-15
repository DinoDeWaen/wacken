# TASK-250 architecture evidence review

Reviewed source: `1f412b4`; 5 December 2026. Standard architecture approved by the owner before implementation in ADR0028.

## Ownership and collaboration

- Retain one system, the existing three runtime/storage containers and all existing responsibility IDs. Add catalog operations, accepted-opinion reads, festival planning facts and explicit context composition:96→100 components,299→315 owned Java sources. No source disappears or has multiple owners.
- Combine API/implementation details under their actual existing responsibilities through the CLI. Keep archived correction with its original correction owner rather than collapsing it into lifecycle.
- Preserve root compatibility constructors while recording real implementation-source calls. Retarget ten old direct-call rows, move performance repository access to the festival fact adapter, and remove the replaced opinion/projection endpoint rows. Add published API and assembly collaborations. Existing flow adjacency still resolves; the semantic validator checks all13 flows.
- The pinned CLI cannot retarget/delete current authored file rows. After the owner revoked prior AGENTS instructions, a bounded source correction reconciled those evidence endpoints; no stale claim was relabelled a current call or hidden behind a new exception.
- Independent review found and led to fixes for new-client storage bypass, immutable snapshot access and those stale file endpoints. Compiled controls reproduce the access defects before the fix; final application/infrastructure suites pass.

## Exact duplicate dispositions

### 1f3e817e8ff2e6d4ead7ef80d6bc723aa5bcb7b5a5214a19f498dd62e11baa13

Five tiny detachable notifyUi callbacks retain independent screen-owned observer lifecycles. The added BandLink PendingLink callback predates TASK250 in f206584; this task changes no UI. Do not introduce an event bus for these callbacks.

- `app/src/main/java/be/wacken/planner/BandLinkReviewActivity.java` — `notifyUi()`
- `app/src/main/java/be/wacken/planner/BandMetadataReviewActivity.java` — `notifyUi()`
- `app/src/main/java/be/wacken/planner/LocalCsvImportReviewDialog.java` — `notifyUi()`
- `app/src/main/java/be/wacken/planner/LoginActivity.java` — `notifyUi()`
- `app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java` — `notifyUi()`

### 2af5495e2ac5a2d39a34ada1309f6f99f09f7f1bd3719deacc60155886f58127

Exact replacement of 2f9bf54dfcef: initial-import repository validation moved unchanged into CatalogOperations. Metadata application and enrichment constructors remain distinct port assignments, not duplicated business rules.

- `application/src/main/java/be/wacken/planner/application/ApplyBandMetadataProposalsUseCase.java` — `ApplyBandMetadataProposalsUseCase(BandRepository)`
- `application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java` — `CatalogOperations(BandRepository)`
- `application/src/main/java/be/wacken/planner/application/EnrichBandMetadataFromCatalogUseCase.java` — `EnrichBandMetadataFromCatalogUseCase(BandRepository)`

### 31efe9c589ef962b92e14fca53b5a8cb3cbf6d1b47e13a2b5c72f69a9f9e3c12

Band-link and metadata scroll-column layouts remain separate state/approval workflows. The link progress skeleton predates TASK250 in f206584; shared style primitives remain reused and no unrelated screen extraction is justified.

- `app/src/main/java/be/wacken/planner/BandLinkReviewActivity.java` — `content()`
- `app/src/main/java/be/wacken/planner/BandMetadataReviewActivity.java` — `content()`

### 6478fb433bf07f91c34ca38b83112feef466b88edc30694df378a04ad06a0490

Exact replacement of 6885b3afc327: ShowFestivalStart repository validation moved unchanged to festival.internal. Rename and start remain different operations with simple constructor binding.

- `application/src/main/java/be/wacken/planner/application/festival/internal/ShowFestivalStartUseCase.java` — `ShowFestivalStartUseCase(FestivalRepository)`
- `application/src/main/java/be/wacken/planner/application/RenameActiveFestivalUseCase.java` — `RenameActiveFestivalUseCase(FestivalRepository)`

### 6ff799b319d17cebba9eafc10f073ab8c96f74dce0dbe00f3a37f2086ef94f06

Query half of prior 843140cf0610 cluster. Room, filesystem and festival-bound projections read distinct tables/scopes and retain separate semantics. No new duplicate rule logic was added.

- `app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupRepository.java` — `findByFestival(java.lang.String)`
- `app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupRepository.java` — `findAll()`
- `app/src/main/java/be/wacken/planner/persistence/RoomRealRatingRepository.java` — `findAll()`
- `application/src/main/java/be/wacken/planner/application/FestivalAfterRatingView.java` — `findAll()`
- `application/src/main/java/be/wacken/planner/application/FestivalPlanningRatingView.java` — `findAll()`
- `infrastructure/src/main/java/be/wacken/planner/infrastructure/FileBackedRatingRepository.java` — `findAll()`

### 9d778d82801419a8da40df9a86beea2c79c7df360c310c7ceff92bd057ba8b14

Replacement/projection half of prior 843140cf0610 cluster. Storage replacement transactions and conversion of scoped planning values are distinct responsibilities. MemberRatingProjection now delegates its one projection instead of copying it.

- `app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupRepository.java` — `saveAllForFestival(java.lang.String,java.util.List<FestivalLineupEntry>)`
- `app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupRepository.java` — `replaceAll(java.util.List<FestivalLineupEntry>)`
- `app/src/main/java/be/wacken/planner/persistence/RoomFoodOptionRepository.java` — `replaceAll(java.util.List<FoodOption>)`
- `app/src/main/java/be/wacken/planner/persistence/RoomStageRepository.java` — `replaceAll(java.util.List<Stage>)`
- `application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java` — `forFestivalBand(java.util.List<SavedFestivalPlanningRating>,Band)`

### a90c20d844becd6174382592ff4c8fd64db59ac197c7bedfe32e62a205040596

Replacement of 6e2b57f277d1 constructor cluster after generation owns fixed policy construction and the combined context wires its opinion API. Remaining constructors bind distinct ports; do not extract a business-independent universal constructor helper.

- `application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java` — `ExportRatingLifecycleCsvUseCase(BandRepository,FestivalRepository,FestivalLineupRepository,FestivalPlanningRatingRepository,FestivalAfterRatingRepository,PersonalBandRatingRepository,PersonalBandRatingHistoryRepository,RatingCorrectionRepository)`
- `application/src/main/java/be/wacken/planner/application/ExportRatingsCsvUseCase.java` — `ExportRatingsCsvUseCase(BandRepository,PerformanceRepository,RatingRepository,RealRatingRepository)`
- `application/src/main/java/be/wacken/planner/application/LinkImportedBandUseCase.java` — `LinkImportedBandUseCase(FestivalRepository,FestivalLineupRepository,BandRepository)`
- `application/src/main/java/be/wacken/planner/application/ListActiveFestivalBandsUseCase.java` — `ListActiveFestivalBandsUseCase(FestivalRepository,FestivalLineupRepository,PerformanceRepository,RatingRepository,java.lang.String)`
- `application/src/main/java/be/wacken/planner/application/ListArchivedFestivalBandsUseCase.java` — `ListArchivedFestivalBandsUseCase(FestivalLineupRepository,FestivalPlanningRatingRepository,PersonalBandRatingHistoryRepository,RealRatingRepository,PerformanceRepository)`
- `application/src/main/java/be/wacken/planner/application/ListBandsUseCase.java` — `ListBandsUseCase(BandRepository,PerformanceRepository,RatingRepository,java.lang.String)`
- `application/src/main/java/be/wacken/planner/application/RecordFestivalAfterRatingUseCase.java` — `RecordFestivalAfterRatingUseCase(FestivalRepository,FestivalLineupRepository,FestivalAfterRatingRepository,java.time.Clock)`
- `application/src/main/java/be/wacken/planner/application/RecordPersonalBandRatingUseCase.java` — `RecordPersonalBandRatingUseCase(FestivalRepository,PersonalBandRatingHistoryRepository,RealRatingRepository,java.time.Clock)`
- `application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java` — `ReviewFestivalCsvUseCase(BandRepository,StageRepository,PerformanceRepository,StageDistanceRepository,FoodOptionRepository,FestivalRepository,FestivalLineupRepository,java.util.function.Consumer<java.lang.Runnable>)`
- `application/src/main/java/be/wacken/planner/application/ReviewImportedBandLinksUseCase.java` — `ReviewImportedBandLinksUseCase(FestivalRepository,FestivalLineupRepository,BandRepository)`
- `application/src/main/java/be/wacken/planner/application/ShowBandDetailUseCase.java` — `ShowBandDetailUseCase(BandRepository,RatingRepository,RealRatingRepository,FestivalRepository,PersonalBandRatingHistoryRepository)`
- `application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java` — `ViewBandRatingContextUseCase(BandRepository,FestivalRepository,FestivalLineupRepository,FestivalPlanningRatingRepository,FestivalAfterRatingRepository,PersonalBandRatingRepository)`

## Scanner diagnostics and pins

- Tool commit, patch, verified reader diff, Bun1.4.3, scanner-java0.2.2 and Backlog1.53.0 are byte-for-byte unchanged. The two exact historical TASK228 exceptions remain unchanged; no exception is added.
- Operations2457→2498; tokenized bodies1515→1549; invocations12580→12633. Source coverage increases by the16 new application files.
- No new diagnostic category: override-stub warnings259→262, missing project/generated references4470→4545, method-reference facts228→229 and unresolved invocation facts9620→9651. Other warning counts stay identical. These are scanner/source-set resolution limits for the extra interfaces, delegates and one snapshot method reference, not suppressed compiler failures. Actual JDK21 JVM/Android compilation, units, BDD and Android lint pass separately.
- Six old duplicate IDs are replaced by the seven explicitly classified identities above; the total83→84 is not used as an acceptance threshold.

## Validation

- Pinned semantic-gate controls:27 passed. Disposable clean checkout scans create no components, keep ownership/collaborations/flows stable, and produce an external review candidate.
- Rendered export inspected through a local headless browser; top-level runtime/storage boundaries and100 responsibilities remain visible. Source inspection and UI review are separate from human release acceptance.
- Candidate baseline is recorded only after this review. Run the ordinary pinned semantic validator again against that recorded baseline; retain its exact report in build/groma-validation.json.
