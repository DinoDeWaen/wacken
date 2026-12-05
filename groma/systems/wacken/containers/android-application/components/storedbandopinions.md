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
description: Reads accepted member-owned opinions
---

Band Preferences owns the accepted-opinion read contract. The selected-festival context uses this public interface instead of reaching into opinion storage. It returns established values and provenance; this refactor adds no direct edits or archive proposals. The repository is wired only by application assembly and remains internal to this context.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java) | Reads accepted member opinions | Repository port |
