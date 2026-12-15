---
type: C4 Component
title: Shared schedule generation
status: stable
groma:
  id: generatesharedscheduleusecase
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java
      symbol: GenerateSharedScheduleUseCase
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/SharedSchedule.java
      symbol: SharedSchedule
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/SharedScheduleStatus.java
      symbol: SharedScheduleStatus
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/ScheduleDay.java
      symbol: ScheduleDay
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/TimelineSlot.java
      symbol: TimelineSlot
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/ScheduleDecisionCandidate.java
      symbol: ScheduleDecisionCandidate
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/planning/api/GroupPlanning.java
      symbol: GroupPlanning
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java
  group: Application workflows
description: Owns Group Planning generation from festival intent
---

Reads performances, group ratings, and stage distances, applies domain conflict decisions, and returns day and slot projections for the calendar.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java) | [application/src/main/java/be/wacken/planner/application/festival/api/FestivalPlanningData.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/api/FestivalPlanningData.java) | Reads festival planning facts | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java) | [application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/api/PlanningStars.java) | Projects scoped member stars | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java) | [application/src/main/java/be/wacken/planner/application/planning/api/GroupPlanning.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/api/GroupPlanning.java) | Delegates schedule generation | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/GenerateSharedScheduleUseCase.java) | [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | Requests context assembly | Java factory call |
| [application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java) | [domain/src/main/java/be/wacken/planner/domain/PerformanceConflictResolver.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PerformanceConflictResolver.java) | Resolves performance conflicts | Java call |
| [application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java) | [domain/src/main/java/be/wacken/planner/domain/Performance.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/Performance.java) | Builds performance timeline | Java call |
