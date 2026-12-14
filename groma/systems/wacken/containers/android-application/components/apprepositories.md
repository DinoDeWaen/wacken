---
type: C4 Component
title: Android composition root
status: stable
groma:
  id: apprepositories
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/AppRepositories.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/PendingSyncSummary.java
      symbol: PendingSyncSummary
    - scanner: java
      file: app/src/main/java/be/wacken/planner/LifecycleSyncDecision.java
      symbol: LifecycleSyncDecision
  group: Storage and synchronization
description: Composes cached repositories and confirmed link persistence
---

Constructs Room adapters and chooses Supabase or explicit TSV fallback sources; exposes repositories and pending-sync state to Android entry points. In signed-in Supabase mode it composes the dedicated confirmed-band-link adapter over Room and the authenticated master-data client, and refreshes acknowledged links alongside festival lineup data.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Opens local cache | Room |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | Wires remote catalog | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [infrastructure/src/main/java/be/wacken/planner/infrastructure/SyncedBandRepository.java](../../../../../../infrastructure/src/main/java/be/wacken/planner/infrastructure/SyncedBandRepository.java) | Wires cached sources | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [infrastructure/src/main/java/be/wacken/planner/infrastructure/FileBackedBandRepository.java](../../../../../../infrastructure/src/main/java/be/wacken/planner/infrastructure/FileBackedBandRepository.java) | Selects TSV fallback | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SyncingFestivalRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SyncingFestivalRepository.java) | Wires change sync | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseFestivalBandCatalog.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalBandCatalog.java) | Supplies fresh review catalog | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseFestivalCreationGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalCreationGateway.java) | Supplies group creation adapter | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/RoomFestivalCreationCache.java](../../../../../../app/src/main/java/be/wacken/planner/RoomFestivalCreationCache.java) | Binds creation cache callback | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java) | Supplies local import scope | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [infrastructure/src/main/java/be/wacken/planner/infrastructure/TsvImportTransaction.java](../../../../../../infrastructure/src/main/java/be/wacken/planner/infrastructure/TsvImportTransaction.java) | Binds rollback and Room transaction | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [application/src/main/java/be/wacken/planner/application/DeleteFestivalUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/DeleteFestivalUseCase.java) | Supplies deletion workflow | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/persistence/RoomFestivalDeletion.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomFestivalDeletion.java) | Binds deletion cache callback | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/FestivalScopedPerformanceRepository.java](../../../../../../app/src/main/java/be/wacken/planner/FestivalScopedPerformanceRepository.java) | Supplies selected festival view | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [application/src/main/java/be/wacken/planner/application/ActiveFestivalAfterRatingRepository.java](../../../../../../application/src/main/java/be/wacken/planner/application/ActiveFestivalAfterRatingRepository.java) | Builds compatibility reader | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/RatingStateSync.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStateSync.java) | Synchronizes own rating state | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | Composes authenticated client | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java) | Composes offline cache | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java) | Composes opinion reader | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java) | Archives after pending sync | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java) | Composes owner-bound correction | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [application/src/main/java/be/wacken/planner/application/RecoverPendingPlanningRatingUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/RecoverPendingPlanningRatingUseCase.java) | Recovers reviewed pending rating | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | Includes durable overall edits in global rating synchronization | Java call |
| [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | [app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java) | Wires confirmed-link adapter | Java |
