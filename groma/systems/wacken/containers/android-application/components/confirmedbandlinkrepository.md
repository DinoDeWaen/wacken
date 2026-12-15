---
type: C4 Component
title: ConfirmedBandLinkRepository
status: stable
groma:
  id: confirmedbandlinkrepository
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java
      symbol: ConfirmedBandLinkRepository
description: Confirmed-link application port
---

Defines the per-band confirmation and read contract used by the linking and unresolved-review use cases.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java](../../../../../../application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java) | [application/src/main/java/be/wacken/planner/application/ConfirmedBandLink.java](../../../../../../application/src/main/java/be/wacken/planner/application/ConfirmedBandLink.java) | Returns confirmed link result | Java |
| [application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java](../../../../../../application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkRepository.java) | [application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkCommand.java](../../../../../../application/src/main/java/be/wacken/planner/application/ConfirmedBandLinkCommand.java) | Accepts explicit link request | Java |
