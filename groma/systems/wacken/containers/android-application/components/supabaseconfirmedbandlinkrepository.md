---
type: C4 Component
title: SupabaseConfirmedBandLinkRepository
status: stable
groma:
  id: supabaseconfirmedbandlinkrepository
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java
      symbol: SupabaseConfirmedBandLinkRepository
description: Acknowledged link adapter
---

Persists a retryable operation before calling the authenticated atomic RPC, then updates Room only after the server returns a matching confirmation.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java) | [application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java](../../../../../../application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java) | Implements confirmation port | Java |
| [app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java) | [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | Calls atomic confirmation RPC | Supabase REST |
| [app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java) | [app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLinkDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLinkDao.java) | Persists retry and receipt | Room |
| [app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseConfirmedBandLinkRepository.java) | [app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupEntryDao.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomFestivalLineupEntryDao.java) | Acknowledges lineup update | Room transaction |
