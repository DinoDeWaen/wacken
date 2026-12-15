---
type: C4 Component
title: Versioned own rating exports
status: stable
groma:
  id: exportratinglifecyclecsvusecase
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java
      symbol: ExportRatingLifecycleCsvUseCase
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java
      symbol: ExportRatingsWithProposalsCsvUseCase
  group: Pending rating recovery and export
description: Preserves v2 and adds explicit proposal-aware v3
---

ExportRatingLifecycleCsvUseCase preserves its exact22-column schema2 and encoding/sorting contract. ExportRatingsWithProposalsCsvUseCase reuses fresh structured lifecycle rows internally, retaining intent/performance/history/corrections and adding the approved8columns as schema3. Public own cached opinion facts supply typed accepted metadata, direct events and retained proposal outcomes. Accepted values remain OVERALL_BAND, proposals use a blank rating plus proposed_rating/status, and direct events retain sync state without pretending to be accepted. Unknown IDs/dates remain blank, same-name canonical IDs stay distinct and every private row is owner-filtered. JVM and5Cucumber export cases cover compatibility/escaping/provenance/privacy; no network or new mutation occurs. TASK256/doc-2/doc-3.

## Relationships

| Source | Target | Description | Technology |
| --- | --- | --- | --- |
| [application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java) | [domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/PersonalBandRatingRepository.java) | Exports established provenance | Java call |
| [application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java) | [domain/src/main/java/be/wacken/planner/domain/FestivalAfterRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/FestivalAfterRatingRepository.java) | Exports missing and reset state | Java call |
| [application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java) | [domain/src/main/java/be/wacken/planner/domain/FestivalPlanningRatingRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/FestivalPlanningRatingRepository.java) | Exports festival planning | Java call |
| [application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingLifecycleCsvUseCase.java) | [domain/src/main/java/be/wacken/planner/domain/RatingCorrectionRepository.java](../../../../../../domain/src/main/java/be/wacken/planner/domain/RatingCorrectionRepository.java) | Exports dated corrections | Java call |
| [application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java](../../../../../../application/src/main/java/be/wacken/planner/application/ExportRatingsWithProposalsCsvUseCase.java) | [application/src/main/java/be/wacken/planner/application/preferences/api/OpinionExportSource.java](../../../../../../application/src/main/java/be/wacken/planner/application/preferences/api/OpinionExportSource.java) | Reads own cached opinion facts | Published read port |
