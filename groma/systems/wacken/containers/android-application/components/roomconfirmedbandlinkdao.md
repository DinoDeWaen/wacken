---
type: C4 Component
title: RoomConfirmedBandLinkDao
status: stable
groma:
  id: roomconfirmedbandlinkdao
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/persistence/RoomConfirmedBandLinkDao.java
      symbol: RoomConfirmedBandLinkDao
description: Local confirmation storage
---

Reads and writes pending and confirmed per-band link records through Room, including transactional lineup acknowledgement.
