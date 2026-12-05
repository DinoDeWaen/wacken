---
type: C4 Component
title: Authenticated rating state client
status: stable
groma:
  id: supabaseratingstateclient
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java
      symbol: SupabaseRatingStateClient
  group: Rating synchronization
description: Saves operations and reads own state
---

Implements canonical and compatibility rating sync through authenticated requests. Complete owner-scoped snapshots retain band_id separately from metadata; production sync reuses those references for subsequent edits within the same session. Existing unresolved persisted edits uniquely resolve exact names before the unchanged RPC. Confirmation and operation identity are validated; malformed snapshots and foreign owners fail safely. Room keys and pending payloads remain unchanged.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | Runs authenticated requests | Composed Java request callback |
| [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | [domain/src/main/java/be/wacken/planner/domain/FestivalAfterRating.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/FestivalAfterRating.java) | Decodes own after-state | Java call |
| [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java) | Decodes established provenance | Java call |
| [app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseRatingStateClient.java) | [domain/src/main/java/be/wacken/planner/domain/FestivalRatingReference.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/FestivalRatingReference.java) | Decodes existing canonical server IDs with member and festival scope | Java call |
