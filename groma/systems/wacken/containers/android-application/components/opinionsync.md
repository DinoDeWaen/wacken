---
type: C4 Component
title: Direct opinion synchronization
status: stable
groma:
  id: opinionsync
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionSync.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionSyncStore.java
      symbol: OpinionSyncStore
description: Retries immutable own edits before publishing current state
---

OpinionSync coordinates the member-bound durable OpinionSyncStore with authenticated model2 transport. It freezes and sends each queued direct request, validates its immutable receipt, acknowledges or records conflict, then atomically merges a complete own catalog/opinion read. Receipts never masquerade as current accepted snapshots. Explicit conflict recovery refreshes first and either uses server state or creates a new revision-bound local operation. It contains no festival selection and no automatic proposal decision. TASK253/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/OpinionSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionSync.java) | [app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java) | Sends immutable operations and reads current own state | Java interface |
| [app/src/main/java/be/wacken/planner/OpinionSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionSync.java) | [app/src/main/java/be/wacken/planner/OpinionSyncStore.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionSyncStore.java) | Freezes, acknowledges and atomically merges own work | Durable adapter port |
