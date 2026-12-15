---
type: C4 Component
title: Established personal band opinion contract
status: stable
groma:
  id: personalbandratingrepository
  parent: android-application
  code:
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java
      symbol: PersonalBandRatingRepository
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/PersonalBandRating.java
      symbol: PersonalBandRating
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/OpinionSource.java
  group: Festival rating context
description: Reads accepted opinions with typed direct or derived provenance
---

Domain read contract and PersonalBandRating values retain accepted member opinions separately from planning and assessments. OpinionSource distinguishes LEGACY, DIRECT and ARCHIVE: direct values retain real operation/date and no invented festival; derived values retain source snapshots/revisions. Legacy constructors remain source compatible. Additive backend v2 policy is being implemented under approved doc-2; Room and UI write integration is not yet complete.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java) | [app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java](../../../../../../app/src/main/java/be/wacken/planner/persistence/RoomPersonalBandRatingRepository.java) | Uses composed opinion reader | Composed Java port dispatch |
