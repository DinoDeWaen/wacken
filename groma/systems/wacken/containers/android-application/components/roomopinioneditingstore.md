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
description: Own canonical queue and Room13 review storage
---

Actor-checked Room editing/sync store freezes attempted direct requests, coalesces only unsent drafts, binds successor revisions atomically and merges current accepted snapshots monotonically. Room13 canonical references, direct operations, proposal cache and retained review-batch entities share the opinion DAO. The separate pure review journal and thin Room adapter own review state transitions; ordinary pulls preserve direct drafts and decided-proposal tombstones. Real frozen Room12 upgrade/rollback tests preserve prior work. TASK253–255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Persists queue and cache together with transactional actor checks | Room transaction |
