---
type: C4 Component
title: Supabase master data adapters
status: stable
groma:
  id: supabasemasterdataclient
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java
      symbol: SupabaseMasterDataClient
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseBandRepository.java
      symbol: SupabaseBandRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseStageRepository.java
      symbol: SupabaseStageRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabasePerformanceRepository.java
      symbol: SupabasePerformanceRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseStageDistanceRepository.java
      symbol: SupabaseStageDistanceRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseFoodOptionRepository.java
      symbol: SupabaseFoodOptionRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseFestivalRepository.java
      symbol: SupabaseFestivalRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseFestivalLineupRepository.java
      symbol: SupabaseFestivalLineupRepository
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseReviewedCsvCommit.java
      symbol: SupabaseReviewedCsvCommit
  group: Storage and synchronization
description: Reads shared records and invokes atomic linking
---

Uses authenticated Supabase PostgREST for shared band, stage, performance, festival and lineup records. It invokes the per-band confirmation RPC and reads durable confirmed-link receipts; the database enforces membership, atomic lineup change, conflict handling and replay.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | [supabase](../../../../../externals/supabase.md) | Syncs festival records | HTTPS/PostgREST |
| [app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseMasterDataClient.java) | [app/src/main/java/be/wacken/planner/SupabaseAuthenticatedRequest.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseAuthenticatedRequest.java) | Sends authenticated requests | Java call |
