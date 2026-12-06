---
type: C4 Component
title: Authenticated proposal review transport
status: stable
groma:
  id: supabaseopinionreviewclient
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java
description: Validates own proposals and complete decision receipts
---

Reads own pending proposals and sends exact reviewed operation UUID/items to model2 RPCs. Strict ownership, canonical text identity, numeric/source and row count/order/decision/revision validation rejects partial or malformed replies. Every row reports Accepted, Kept or Conflict independently; immutable receipts confirm actions but never replace current opinion reads. Shared SupabaseMasterDataClient owns HTTP/session enforcement. TASK255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java) | [supabase](../../../../../externals/supabase.md) | Decides own reviewed proposals | Authenticated PostgREST RPC |
