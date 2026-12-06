---
type: C4 Component
title: Independent opinion assembly
status: stable
groma:
  id: opinionservices
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionServices.java
      symbol: OpinionServices
description: Binds own editing and review without creating a festival
---

Binds the captured authenticated member to public preference editing/review services, Room queue/journal ports and authenticated model2 transports. Live actor checks fence cache and durable operations. Construction/view perform no network or festival initialization. Explicit direct sync also refreshes review data read-only; ordinary sync never resends review decisions. Explicit review submission/retry sends only retained batches; snapshot rendering keeps original receipts and current opinions distinct. TASK253–255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | Assembles the published opinion editing service | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java) | Binds durable storage to the live authenticated actor | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/OpinionSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionSync.java) | Coordinates explicit sync and fresh reconciliation | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReview.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReview.java) | Prepares reviewed choices | Published preference interface |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/OpinionReviewJournal.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewJournal.java) | Supplies durable reviewed storage | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/OpinionReviewSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewSync.java) | Submits or refreshes review | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java) | Binds authenticated review transport | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java) | Assembles versioned export | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java) | Binds own report facts | Java composition |
