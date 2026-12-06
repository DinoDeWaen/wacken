---
type: C4 Component
title: Durable own opinion queue and cache
status: stable
groma:
  id: roomopinioneditingstore
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java
      symbol: RoomOpinionEditingStore
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomCanonicalBandReference.java
      symbol: RoomCanonicalBandReference
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomPendingOpinionOperation.java
      symbol: RoomPendingOpinionOperation
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomCachedOpinionProposal.java
      symbol: RoomCachedOpinionProposal
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomOpinionReviewBatch.java
      symbol: RoomOpinionReviewBatch
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java
      symbol: RoomOpinionDao
description: Own canonical queue, accepted snapshots and Room13 review storage
---

RoomOpinionEditingStore implements the published preference editing and synchronization stores. Actor checks surround transactions; real catalog IDs prevent guessed identities. Unattempted drafts coalesce, attempted UUID payloads remain immutable, successors bind to acknowledged revisions, and current snapshots publish monotonically without deleting newer accepted or pending work. Room13 adds proposal and retained review-batch tables for the approved review continuation; review execution is not yet wired. Frozen Room12 native upgrade and rollback tests preserve existing data. TASK253/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Persists queue and cache together with transactional actor checks | Room transaction |
