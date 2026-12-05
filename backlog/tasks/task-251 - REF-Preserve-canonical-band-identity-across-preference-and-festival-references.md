---
id: TASK-251
title: >-
  REF: Preserve canonical band identity across preference and festival
  references
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
labels:
  - ddd
  - band-identity
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-250
priority: medium
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want my ratings to stay attached to the same band when metadata changes. Migrate one end-to-end workflow to stable identity and record remaining seams; avoid a big-bang replacement of all names, keys or schemas.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given one canonical band, changing biography/image/music metadata does not change identity or detach opinions, lineup membership or performance assessments.
- [ ] #2 Given reviewed aliases and uploaded spellings, references resolve to the approved canonical identity without an automatic merge or cross-member history overwrite.
- [ ] #3 An initial complete rating-to-lineup read/write workflow uses explicit canonical identity and festival/member scope; remaining compatibility/name-based seams are inventoried rather than silently claimed migrated.
- [ ] #4 Existing exact-name creation clients, persisted data and pending edits remain compatible; characterization tests precede reference changes.
- [ ] #5 Any identifier contract/schema migration receives explicit approval, an ADR and non-destructive upgrade evidence before rollout.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->
