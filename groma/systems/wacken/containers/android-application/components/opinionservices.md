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
description: Binds own opinion services without creating a festival
---

OpinionServices binds the current authenticated member, Room editing store, public preference interface, v2 client and direct sync coordinator. Every store action rechecks the live session. Construction and view perform no network calls or festival initialization. Explicit refresh/sync and fresh conflict reconciliation preserve local pending work; model0 backends remain read-only when no direct work exists. TASK253/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | Assembles the published opinion editing service | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomOpinionEditingStore.java) | Binds durable storage to the live authenticated actor | Java composition |
| [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | [app/src/main/java/be/wacken/planner/OpinionSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionSync.java) | Coordinates explicit sync and fresh reconciliation | Java composition |
