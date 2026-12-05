---
type: C4 Component
title: Application context composition
status: stable
groma:
  id: contextservices
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java
      symbol: ContextServices
description: Wires published contexts to internal implementations
---

The explicit application assembly composes catalog, accepted opinion reads, festival operations and planning generation from existing ports. Source-compatible entry points request fixed services here; no caller supplies interchangeable domain policies. Compiled context checks permit implementation construction here and reject foreign direct access. This is Java wiring inside the existing Android runtime, not an additional service or deployable container.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java](../../../../../../application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java) | Composes catalog operations | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/internal/StoredBandOpinions.java) | Composes opinion reads | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/festival/internal/AddFestivalUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/internal/AddFestivalUseCase.java) | Composes festival operations | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/internal/RepositoryPlanningData.java) | Composes planning facts | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/SharedScheduleGenerator.java) | Composes schedule generation | Java interface/composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/festival/internal/ArchivedRatingCorrectionUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/festival/internal/ArchivedRatingCorrectionUseCase.java) | Composes audited correction operations | Java composition |
| [application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java](../../../../../../application/src/main/java/be/wacken/planner/application/assembly/ContextServices.java) | [application/src/main/java/be/wacken/planner/application/planning/internal/ManualScheduleChoiceState.java](../../../../../../application/src/main/java/be/wacken/planner/application/planning/internal/ManualScheduleChoiceState.java) | Constructs the festival-bound Group Planning manual choice capability | Java factory call |
