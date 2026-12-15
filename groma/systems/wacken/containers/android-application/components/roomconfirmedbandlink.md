---
type: C4 Component
title: RoomConfirmedBandLink
status: stable
groma:
  id: roomconfirmedbandlink
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLink.java
      symbol: RoomConfirmedBandLink
description: Local confirmation record
---

Stores the confirmed target and source spelling in Room so linked status survives screen and process restarts.
