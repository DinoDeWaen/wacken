---
type: C4 Component
title: Durable own review journal
status: stable
groma:
  id: opinionreviewjournal
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionReviewJournal.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionReviewPersistence.java
      symbol: OpinionReviewPersistence
    - scanner: java
      file: app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java
      symbol: RoomOpinionReviewStorage
description: Retains immutable decisions, receipts and recovery state
---

The Java review journal validates the whole explicit reviewed snapshot and durably retains immutable chunk UUID/request/source context before any network call. READY first attempts recheck competing direct drafts transactionally; UNCERTAIN operations retain exact replay even if local work arrives later. Receipts commit before current reads and accepted canonical revision thresholds, without requiring the historical display name to match renamed current metadata. Local applied/kept receipts permanently tombstone those proposal IDs. Confirmed outcomes stay retained until fresh reconciliation and explicit dismissal. Storage supplies transactions; no Android or network policy lives here. TASK255/doc-2/TASK266.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Persists review transactions | Room transaction |
| [app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java) | [app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java) | Maps retained review rows | Room DAO |
