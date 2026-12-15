---
type: C4 Component
title: Own cached opinion read adapters
status: stable
groma:
  id: roompersonalbandratingrepository
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java
      symbol: RoomPersonalBandRatingRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRating.java
      symbol: RoomPersonalBandRating
    - scanner: java
      file: app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java
      symbol: RoomOpinionExportSource
  group: Rating synchronization
description: Maps accepted values and own report facts
---

RoomPersonalBandRatingRepository/row map retained accepted values with typed provenance and revisions for member-scoped application callers. RoomOpinionExportSource additionally fences a complete cached report snapshot through actor-checked editing/journal stores in a Room transaction: verified canonical refs, own accepted metadata, retained direct events and proposal/decision context. It performs no network, writes or festival initialization. Explicit absent canonical IDs stay absent. TASK253/TASK256/doc-2/doc-3.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java) | [app/src/main/java/be/wacken/planner/persistence/RoomRatingStateDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomRatingStateDao.java) | Reads established rows | Java call |
| [app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java) | Maps retained provenance | Java call |
| [app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java) | [app/src/main/java/be/wacken/planner/OpinionReviewJournal.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewJournal.java) | Reads retained proposal outcomes | Java read seam |
| [app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java) | [app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java) | Reads verified own events | Java read seam |
| [app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionExportSource.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Reads one fenced cache snapshot | Room transaction |
