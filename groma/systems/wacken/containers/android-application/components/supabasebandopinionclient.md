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

Authenticated model2 direct opinions and strict own typed snapshots use verified canonical text IDs and retained immutable requests. Capability guard protects all direct/archive/correction mutations; no writer falls back to retired unconditional semantics. Receipts confirm operations without replacing current snapshots. SupabaseOpinionReviewClient separately owns explicit proposal decisions over the same shared authenticated HTTP/session transport. TASK253–255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseBandOpinionClient.java) | [supabase](../../../../../externals/supabase.md) | Reads own v2 snapshots and confirms direct opinion operations | Authenticated PostgREST RPC |
