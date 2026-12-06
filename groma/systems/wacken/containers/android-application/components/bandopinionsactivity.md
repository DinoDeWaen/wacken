---
type: C4 Component
title: Own overall opinion editor
status: stable
groma:
  id: bandopinionsactivity
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/BandOpinionsActivity.java
description: Accessible festival-independent accepted and pending opinions
---

The signed-in member opens Band opinions from Settings or band detail. Search and paging expose real cached canonical bands. The expanded band separates accepted value and typed source from pending, confirmed-awaiting-refresh or conflicting local edits. Five native 48dp wrapping choices set overall1–5 without touching festival intent or performance quality. Only explicit actions enqueue, sync or reconcile; theme changes and recreation retain member-scoped context and never replay an edit. TASK253/doc-2; native normal/double-font offline and account-switch tests cover lifecycle boundaries.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/BandOpinionsActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandOpinionsActivity.java) | [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | Views, edits and explicitly synchronizes own opinions | Java call |
| [app/src/main/java/be/wacken/planner/BandOpinionsActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandOpinionsActivity.java) | [app/src/main/java/be/wacken/planner/OpinionReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewActivity.java) | Opens proposed changes | Android Intent |
