---
type: C4 Component
title: Authenticated festival archive gateway
status: stable
groma:
  id: supabasefestivalarchivegateway
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java
  group: Festival archive and correction
description: Commits authoritative archive policy
---

Requires model2 capability and invokes archive_festival_v2 through the bound authenticated request callback. Validates festival/operation acknowledgement and fetches complete own after/accepted snapshots before Room publication. V020/V021 atomically initialize missing opinions and propose differences while preserving existing accepted values; immutable archive replay preserves later edits. No legacy mutation fallback exists. Remote commit followed by local failure is explicitly recoverable. TASK254/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java) | [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | Requests atomic archive | Composed Java request callback |
| [app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java) | [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | Fetches acknowledged own snapshots | Composed Java remote dispatch |
| [app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseFestivalArchiveGateway.java) | [app/src/main/java/be/wacken/planner/RoomFestivalArchiveCache.java](../../../../../../app/src/main/java/be/wacken/planner/RoomFestivalArchiveCache.java) | Publishes archive snapshot | Composed Java Consumer |
