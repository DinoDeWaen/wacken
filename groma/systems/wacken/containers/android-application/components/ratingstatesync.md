---
type: C4 Component
title: After-rating state synchronization
status: stable
groma:
  id: ratingstatesync
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/RatingStateSync.java
  group: Rating synchronization
description: Pushes pending and pulls own snapshots
---

Pushes and acknowledges explicit pending operations before complete owner-scoped pulls. Production canonical snapshots retain member/festival/band IDs in a session bridge and subsequent edits reuse them independently of metadata; conversion to legacy values occurs only at the Room boundary. Unresolved persisted edits retain the unique exact-name path. Recovered values require review; failed saves remain pending, foreign-owner and ambiguous canonical snapshots are rejected. No durable identifier migration.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/RatingStateSync.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStateSync.java) | [app/src/main/java/be/wacken/planner/RatingStateSyncStore.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStateSyncStore.java) | Acknowledges and merges own state | Java call |
| [app/src/main/java/be/wacken/planner/RatingStateSync.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStateSync.java) | [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | Pushes and fetches snapshots | Composed Java remote dispatch |
| [app/src/main/java/be/wacken/planner/RatingStateSync.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStateSync.java) | [domain/src/main/java/be/wacken/planner/domain/ReferencedFestivalRating.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/ReferencedFestivalRating.java) | Reuses scoped canonical references for later pending edits within this sync session | Java call |
