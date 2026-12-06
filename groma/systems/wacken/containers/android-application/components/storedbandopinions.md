---
type: C4 Component
title: Band Preferences services
status: stable
groma:
  id: storedbandopinions
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java
      symbol: StoredBandOpinions
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinions.java
      symbol: BandOpinions
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java
      symbol: StoredOpinionEditing
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditing.java
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java
      symbol: OpinionEditingStore
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/PendingOpinionOperation.java
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/BandOpinionSnapshot.java
      symbol: BandOpinionSnapshot
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionProposal.java
      symbol: OpinionProposal
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReview.java
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewBatch.java
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionReviewStore.java
      symbol: OpinionReviewStore
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionReview.java
      symbol: StoredOpinionReview
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/preferences/api/OpinionExportSource.java
description: Own accepted opinions and explicit reviewed choices
---

Band Preferences publishes accepted-opinion reads, independent1–5 direct editing and explicit Accept/Keep/Accept-all preparation. StoredOpinionEditing delegates atomic own queue persistence; StoredOpinionReview validates the whole reviewed own snapshot and partitions eligible choices into immutable batches of at most200. Typed opinion/proposal/batch values preserve distinct accepted, pending and proposed meanings. Published store ports are supplied by fixed assembly, never caller-selected rule policies. Viewing, recreation and refresh create no decision. TASK253–255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java) | Reads accepted member opinions | Repository port |
| [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java) | [application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java) | Atomically retains explicit direct choices | Published store port |
