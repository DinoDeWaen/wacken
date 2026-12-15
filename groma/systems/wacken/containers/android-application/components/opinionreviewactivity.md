---
type: C4 Component
title: Own overall opinion review
status: stable
groma:
  id: opinionreviewactivity
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionReviewActivity.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/OpinionReviewPresentation.java
description: Presents explicit Accept, Keep and retained recovery
---

OpinionReviewActivity renders a virtualized native own review list using the pure OpinionReviewPresentation model. Current accepted value, local pending draft, proposed value, performance quality and source festival stay separate. Per-row Accept/Keep and Accept-all retain reviewed context before explicit send; original partial outcomes remain readable until refresh/reconciliation and explicit close. Back, theme changes and recreation send no decisions, while member-bound saved context prevents cross-account restoration. JVM tests own eligibility/recovery combinations; one offline200-percent font native smoke verifies controls/theme/recreation. TASK255/doc-2.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/OpinionReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionReviewActivity.java) | [app/src/main/java/be/wacken/planner/OpinionServices.java](../../../../../../app/src/main/java/be/wacken/planner/OpinionServices.java) | Retains explicit review actions | Java call |
