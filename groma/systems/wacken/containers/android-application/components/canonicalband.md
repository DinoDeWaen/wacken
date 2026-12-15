---
type: C4 Component
title: Reviewed canonical band identity
status: stable
groma:
  id: canonicalband
  parent: android-application
  code:
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/CanonicalBand.java
      symbol: CanonicalBand
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/ConfirmedBandAlias.java
      symbol: ConfirmedBandAlias
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/ReviewedFestivalBand.java
      symbol: ReviewedFestivalBand
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/FestivalRatingReference.java
      symbol: FestivalRatingReference
    - scanner: java
      file: domain/src/main/java/be/wacken/planner/domain/ReferencedFestivalRating.java
      symbol: ReferencedFestivalRating
  group: Festival creation and identity
description: Protects explicit canonical selections
---

Defines stable catalog ID/metadata snapshots, confirmed alias provenance and reviewed uploaded-name selection. FestivalRatingReference separates member/festival/canonical ID equality from metadata snapshot equality; ReferencedFestivalRating rejects mismatched assessment scope. Alias keys fold ASCII case and spacing only. References support explicit selection and the production rating-sync session; persisted name keys and canonical renaming remain compatibility seams.
