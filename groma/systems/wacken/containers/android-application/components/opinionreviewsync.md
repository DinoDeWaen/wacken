---
type: C4 Component
title: Explicit retained review synchronization
status: stable
groma:
  id: opinionreviewsync
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionReviewSync.java
description: Sends captured batches only on explicit action
---

OpinionReviewSync sends only retained READY/UNCERTAIN batches after explicit submission or Retry. Confirmed chunks are skipped, later arrivals are never added, and each validated receipt is retained before current catalog/opinion/proposal reads. Refresh and construction send no decisions. A member-scoped process lock serializes complete decision/pull/publication sequences across separate OpinionServices instances so an older proposal read cannot overwrite a newer completed read. Own snapshots publish atomically through the journal; local direct work and current revision thresholds keep confirmed outcomes available for reconciliation. TASK255/doc-2/TASK266 final review.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/OpinionReviewSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewSync.java) | [app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java](../../../../../../app/src/main/java/be/wacken/planner/SupabaseOpinionReviewClient.java) | Confirms exact reviewed batches | Java interface |
| [app/src/main/java/be/wacken/planner/OpinionReviewSync.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewSync.java) | [app/src/main/java/be/wacken/planner/OpinionReviewJournal.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewJournal.java) | Retains confirmations before refresh | Durable store port |
