---
type: C4 Component
title: Member planning-rating projection
status: stable
groma:
  id: memberratingprojection
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java
      symbol: MemberRatingProjection
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java
      symbol: PlanningStars
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/festival/internal/PlanningStarsProjection.java
      symbol: PlanningStarsProjection
  group: Application workflows
description: Projects scoped Festival Experience planning stars
---

Projects an already festival-scoped planning snapshot by exact canonical band name, retains positive values including veto stars and preserves stable case-insensitive member ordering. List, detail, schedule and CSV workflows reuse this read-only transformation. Repository selection, archive scope, decision rules and CSV formatting remain in their existing owners; after-ratings and established ratings are not substituted.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java](../../../../../../application/src/main/java/be/wacken/planner/application/MemberRatingProjection.java) | [application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java) | Projects scoped member stars | Java interface/composition |
