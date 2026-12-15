---
type: C4 Component
title: Room festival after-rating cache
status: stable
groma:
  id: roomfestivalafterratingrepository
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java
      symbol: RoomFestivalAfterRatingRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRating.java
      symbol: RoomFestivalAfterRating
  group: Rating synchronization
description: Persists pending assessments and durable resets
---

Adapter and RoomFestivalAfterRating row form one cache responsibility. save writes PENDING after-state and a dated history fact only for nonzero values in one Room transaction. Merge preserves newer pending assessments; acknowledgement matches operation identity. Accepted own opinion snapshots use typed provenance and monotonic canonical-ID upserts: older/absent pulls cannot erase newer accepted state, and name/identity collisions reject publication. Direct opinion operations remain in their separate durable queue. TASK251/TASK253/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java) | [app/src/main/java/be/wacken/planner/persistence/RoomRatingStateDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomRatingStateDao.java) | Stores and merges assessments | Java call |
| [app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomFestivalAfterRatingRepository.java) | [domain/src/main/java/be/wacken/planner/domain/FestivalAfterRating.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/FestivalAfterRating.java) | Maps scoped operation | Java call |
