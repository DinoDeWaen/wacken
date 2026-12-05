---
type: C4 Component
title: Festival planning facts
status: stable
groma:
  id: repositoryplanningdata
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java
      symbol: RepositoryPlanningData
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/festival/api/FestivalPlanningData.java
      symbol: FestivalPlanningData
description: Publishes scoped planning inputs
---

Festival Experience supplies the existing scoped performances, planning ratings and stage-distance facts to Group Planning. Its internal adapter retains the previous repository read cadence. The published contract exposes facts rather than repositories, overall opinions or performance assessments. Candidate and scheduling policy stay in Group Planning.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java) | [domain/src/main/java/be/wacken/planner/domain/PerformanceRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PerformanceRepository.java) | Reads scoped performances | Repository port |
