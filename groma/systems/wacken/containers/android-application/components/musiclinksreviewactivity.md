---
type: C4 Component
title: Verified music link review screen
status: stable
groma:
  id: musiclinksreviewactivity
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/MusicLinksReviewContent.java
      symbol: MusicLinksReviewContent
  group: Verified music discovery
description: Reviews missing links before explicit save
---

Settings supplies active festival ID or BandDetailActivity supplies one canonical band name. Retained worker/session preserves completed reviews, terms and approval choices across rotation; cancellation interrupts unfinished lookup. Paired48dp inputs/choices and wrapping source buttons expose canonical URLs and identity rationale. Editing terms immediately removes stale evidence/approval controls without rebuilding the input, never renames bands and requires a fresh search. Only verified selected identity plus explicit acknowledgement enables save. Search may be public, while save uses the captured account-bound shared repository; no claim is made that an account switch automatically cancels public lookup.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java) | [application/src/main/java/be/wacken/planner/application/FindBandMusicLinksUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/FindBandMusicLinksUseCase.java) | Searches and approves missing links | Java call |
| [app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java) | [app/src/main/java/be/wacken/planner/VerifiedMusicLinksProvider.java](../../../../../../app/src/main/java/be/wacken/planner/VerifiedMusicLinksProvider.java) | Composes evidence collector | Java call |
| [app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java) | [app/src/main/java/be/wacken/planner/AuthSessionStore.java](../../../../../../app/src/main/java/be/wacken/planner/AuthSessionStore.java) | Checks signed-in session | Java call |
| [app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java) | [app/src/main/java/be/wacken/planner/WackenTheme.java](../../../../../../app/src/main/java/be/wacken/planner/WackenTheme.java) | Styles native review controls | Android Views |
