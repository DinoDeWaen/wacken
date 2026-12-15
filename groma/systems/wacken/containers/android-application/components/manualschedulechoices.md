---
type: C4 Component
title: Manual schedule choices
status: stable
groma:
  id: manualschedulechoices
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/planning/api/ManualScheduleChoices.java
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/planning/internal/ManualScheduleChoiceState.java
      symbol: ManualScheduleChoiceState
  group: Application workflows
description: Owns festival-scoped candidate eligibility and choice state
---

Group Planning owns candidate identity, eligibility and select/clear behavior through a festival-bound published API and internal state. Existing band|stage|start|end and sorted conflict keys remain compatible. State rejects foreign festivals and candidates, resolves selected facts from generated inputs and falls back for stale persisted keys. Android owns labels and rendering; Room/Supabase continue to own pending and confirmed persistence. Overall/performance opinions are not scheduling inputs.
