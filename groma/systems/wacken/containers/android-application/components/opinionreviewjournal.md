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

OpinionReviewJournal owns pure Java retained-review state transitions over a transactional storage port. OpinionReviewPersistence validates exact request/source context and receipts; RoomOpinionReviewStorage maps existing Room13 tables and supplies actual transactions. Complete own eligible snapshots are captured before send; local direct drafts prevent competing decisions. Attempted UUID payloads remain immutable. Confirmed receipts persist before fresh reads, cannot masquerade as current opinions, and remain until explicit refreshed reconciliation/dismissal. Accepted/kept proposal identities remain tombstoned against delayed pulls. JVM tests cover policy/rollback/actor cases; one real Room adapter smoke verifies wiring. TASK255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java) | [app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/WackenDatabase.java) | Persists review transactions | Room transaction |
| [app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java](../../../../../../app/src/main/java/be/wacken/planner/RoomOpinionReviewStorage.java) | [app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionDao.java) | Maps retained review rows | Room DAO |
