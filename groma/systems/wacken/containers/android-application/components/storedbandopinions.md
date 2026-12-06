---
type: C4 Component
title: Accepted band opinions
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
description: Own accepted opinions and durable direct-edit contract
---

Band Preferences publishes accepted-opinion reads and the independent own opinion editing interface. StoredOpinionEditing validates positive 1–5 choices and delegates atomic queue persistence through OpinionEditingStore. Typed snapshots and pending operations distinguish accepted state, immutable attempted requests, successor revisions and conflicts. The assembly supplies actor scope and time; viewing or recreating a screen never creates an edit. TASK253 and approved doc-2/ADR0030 extend the prior read seam without coupling it to festival intent or performance quality.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java) | Reads accepted member opinions | Repository port |
| [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredOpinionEditing.java) | [application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/api/OpinionEditingStore.java) | Atomically retains explicit direct choices | Published store port |
