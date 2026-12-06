---
type: C4 Component
title: Atomic festival archive port
status: stable
groma:
  id: festivalarchivegateway
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java
      symbol: FestivalArchiveGateway
  group: Festival archive and correction
description: Commits archive and opinion proposals
---

Application output contract invoked by ArchiveActiveFestivalUseCase. Fixed composition synchronizes pending work and refuses unresolved edits before invoking model2 archive authority. Positive performance assessments initialize only missing opinions; differing existing opinions become proposals and equal/missing/reset values preserve accepted state. SQL V020/V021 owns atomic authorization, lifecycle/opinion policy and immutable receipts. TASK254/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java](../../../../../../application/src/main/java/be/wacken/planner/application/FestivalArchiveGateway.java) | [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | Runs configured archive callback | Composed Java gateway lambda |
