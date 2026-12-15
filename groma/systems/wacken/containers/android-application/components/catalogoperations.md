---
type: C4 Component
title: Band Catalog operations
status: stable
groma:
  id: catalogoperations
  parent: android-application
  code:
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/catalog/internal/CatalogOperations.java
      symbol: CatalogOperations
    - scanner: java
      file: application/src/main/java/be/wacken/planner/application/catalog/api/BandCatalog.java
      symbol: BandCatalog
description: Owns catalog imports and canonical snapshots
---

Band Catalog owns exact-name catalog imports and canonical snapshot reads through its published api contract. The source-compatible initial-import entry delegates here; member opinions and festival writes remain outside this responsibility. The assembly wires existing repository and canonical snapshot ports without selecting business policies.
