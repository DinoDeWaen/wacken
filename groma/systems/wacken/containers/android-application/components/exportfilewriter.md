---
type: C4 Component
title: Immutable export artifacts
status: stable
groma:
  id: exportfilewriter
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/ExportFileWriter.java
      symbol: ExportFileWriter
  group: Android helpers
description: Owns unique cached files for Android share grants
---

ExportFileWriter writes each explicit export to a fresh UUID directory under the FileProvider exports root while retaining a readable filename. An already-granted URI cannot address a later export or another signed-in member’s data. It has no network or domain policy; Settings delegates all CSV handoffs here. JVM tests verify separate stable paths and retained contents. TASK266 final review.
