---
type: C4 Component
title: Band detail and rating presentation
status: stable
groma:
  id: banddetailactivity
  parent: android-application
  code:
    - scanner: java
      file: app/src/main/java/be/wacken/planner/BandDetailActivity.java
      symbol: BandDetailActivity
    - scanner: java
      file: app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java
      symbol: ArchivedBandDetailActivity
    - scanner: java
      file: app/src/main/java/be/wacken/planner/BandDetailLayoutPolicy.java
      symbol: BandDetailLayoutPolicy
    - scanner: java
      file: app/src/main/java/be/wacken/planner/ExternalLinks.java
      symbol: ExternalLinks
    - scanner: java
      file: app/src/main/java/be/wacken/planner/RatingStarsView.java
    - scanner: java
      file: app/src/main/java/be/wacken/planner/BandDetailPresentation.java
      symbol: BandDetailPresentation
    - scanner: java
      file: app/src/main/java/be/wacken/planner/RatingValueText.java
      symbol: RatingValueText
  group: Android screens
description: Shows band ratings and confirmed link context
---

Active and archived detail retains independent overall accepted context, selected-festival planning and performance values. Question captions explain overall taste, desire to attend and performance quality; rating controls keep the roles separate. Shared native controls preserve min targets/theme/scrolling and disabled archive state. Direct overall editing remains a separate known-band entry; source/history dates remain intact. For the selected festival, the screen reads acknowledged imported-band links through AppRepositories and shows the imported spelling and canonical target on the canonical band detail.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/ShowBandDetailUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ShowBandDetailUseCase.java) | Loads band details | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [app/src/main/java/be/wacken/planner/BandImageLoader.java](../../../../../../app/src/main/java/be/wacken/planner/BandImageLoader.java) | Loads lifecycle-safe band images | Java call |
| [app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java) | [app/src/main/java/be/wacken/planner/BandImageLoader.java](../../../../../../app/src/main/java/be/wacken/planner/BandImageLoader.java) | Loads lifecycle-safe band images | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/FestivalPlanningRatingView.java](../../../../../../application/src/main/java/be/wacken/planner/application/FestivalPlanningRatingView.java) | Pins selected planning scope | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/FestivalAfterRatingView.java](../../../../../../application/src/main/java/be/wacken/planner/application/FestivalAfterRatingView.java) | Pins selected after-state | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/RecordFestivalAfterRatingUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/RecordFestivalAfterRatingUseCase.java) | Records explicit after-rating | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java) | Shows own rating context | Java call |
| [app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/FestivalAfterRatingView.java](../../../../../../application/src/main/java/be/wacken/planner/application/FestivalAfterRatingView.java) | Reads selected archive | Java call |
| [app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ViewBandRatingContextUseCase.java) | Shows archived rating context | Java call |
| [app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java) | [app/src/main/java/be/wacken/planner/ArchivedRatingCorrectionDialog.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedRatingCorrectionDialog.java) | Reviews own correction | Java call |
| [app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/ArchivedBandDetailActivity.java) | [domain/src/main/java/be/wacken/planner/domain/RatingCorrectionRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/RatingCorrectionRepository.java) | Shows own correction history | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [application/src/main/java/be/wacken/planner/application/RateBandUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/RateBandUseCase.java) | Saves planning choice | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java](../../../../../../app/src/main/java/be/wacken/planner/MusicLinksReviewActivity.java) | Opens one band lookup | Android Intent |
| [app/src/main/java/be/wacken/planner/RatingStarsView.java](../../../../../../app/src/main/java/be/wacken/planner/RatingStarsView.java) | [app/src/main/java/be/wacken/planner/WackenTheme.java](../../../../../../app/src/main/java/be/wacken/planner/WackenTheme.java) | Styles native rating choices | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailPresentation.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailPresentation.java) | [app/src/main/java/be/wacken/planner/WackenTheme.java](../../../../../../app/src/main/java/be/wacken/planner/WackenTheme.java) | Styles band information | Java call |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [app/src/main/java/be/wacken/planner/BandOpinionsActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandOpinionsActivity.java) | Opens independent overall opinion for a verified canonical band or name search | Android Intent |
| [app/src/main/java/be/wacken/planner/BandDetailActivity.java](../../../../../../app/src/main/java/be/wacken/planner/BandDetailActivity.java) | [app/src/main/java/be/wacken/planner/AppRepositories.java](../../../../../../app/src/main/java/be/wacken/planner/AppRepositories.java) | Reads confirmed link state | Java call |
