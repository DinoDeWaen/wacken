---
type: C4 Component
title: Authenticated correction gateway
status: stable
groma:
  id: supabasearchivedratingcorrectiongateway
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java
  group: Festival archive and correction
description: Confirms audited source-aware corrections
---

Resolves a unique canonical band, checks own actor, captures pending state and submits the reviewed revision/stable operation to correct_archived_rating_v2 after model2 capability validation. Validates immutable audit, reloads current target and own snapshots before cache publication. Only an unchanged qualifying derived source can change accepted opinion; direct/newer opinions are protected and corrected latest-source candidates reconcile deterministically. Original event dates and correction time remain distinct; local direct drafts prevent competing publication. No legacy mutation fallback exists. TASK254/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java) | [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | Runs reviewed correction RPC | Composed Java request callback |
| [app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java) | [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | Fetches own post-correction state | Composed Java remote dispatch |
| [app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseArchivedRatingCorrectionGateway.java) | [app/src/main/java/be/wacken/planner/RoomArchivedRatingCorrectionCache.java](../../../../../../app/src/main/java/be/wacken/planner/RoomArchivedRatingCorrectionCache.java) | Publishes acknowledged correction | Composed Java cache dispatch |
