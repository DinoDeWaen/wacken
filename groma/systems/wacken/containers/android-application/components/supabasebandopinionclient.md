---
type: C4 Component
title: Authenticated opinion model2 transport
status: stable
groma:
  id: supabasebandopinionclient
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java
description: Strict own snapshots, capabilities and immutable edit receipts
---

SupabaseBandOpinionClient reads canonical catalog IDs and typed own opinions, validates model2 capability before mutation and sends retained direct operations to set_band_opinion_v2. Strict owner, source, integer, operation and applied revision validation rejects partial or malformed data. Immutable operation receipts confirm writes but are never used as current snapshots. Archive and correction transports use the same capability guard and v2 authority; no mutation falls back to retired unconditional writers. TASK253–255/doc-2. Proposal review transport remains subsequent work.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java) | [supabase](../../../../../externals/supabase.md) | Reads own v2 snapshots and confirms direct opinion operations | Authenticated PostgREST RPC |
