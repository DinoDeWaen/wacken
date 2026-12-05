---
id: TASK-251
title: >-
  REF: Preserve canonical band identity across preference and festival
  references
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-05 20:19'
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
- [x] #1 Given one canonical band, changing biography/image/music metadata does not change identity or detach opinions, lineup membership or performance assessments.
- [x] #2 Given reviewed aliases and uploaded spellings, references resolve to the approved canonical identity without an automatic merge or cross-member history overwrite.
- [x] #3 An initial complete rating-to-lineup read/write workflow uses explicit canonical identity and festival/member scope; remaining compatibility/name-based seams are inventoried rather than silently claimed migrated.
- [x] #4 Existing exact-name creation clients, persisted data and pending edits remain compatible; characterization tests precede reference changes.
- [x] #5 Any identifier contract/schema migration receives explicit approval, an ADR and non-destructive upgrade evidence before rollout.
- [x] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Use existing canonical server IDs and unchanged member/festival scope for one complete rating-state adapter workflow. First characterize metadata-independent server IDs, existing exact-name lookup, alias selection and pending-operation replay. Add plain identity/reference values that separate a canonical key from reviewed metadata; retain CanonicalBand snapshot equality so metadata review is not weakened. Route current after-rating push and pull through explicit member/festival/canonical references, bridging to existing name-keyed Room/sync contracts. Include band_id in existing snapshot selects; do not change RPC signatures, grants, tables, Room keys or persisted pending payloads. Add focused domain and adapter regressions for metadata changes, same-name/different-ID separation, scope mismatch and round-trip IDs. Preserve unique exact-name lookup and explicit aliases; inventory remaining name-based compatibility seams in README. Run JVM/Android unit and existing real rating-state API gates, reconcile source ownership/test mappings and record truthful validation. Identifier/wire/schema migration: none; existing ID values and persistence contracts remain unchanged, so conditional AC5 needs no migration approval. Full offline canonical-ID persistence and canonical renaming are outside this initial slice.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Implementation summary: production canonical pull/edit/push session now retains member/festival/band IDs independently of metadata, with unchanged Room/pending and RPC contracts. Independent review found the initial adapter-only path was unused; fixed with CanonicalRemote and a real sync read/edit/write regression, then re-reviewed without important findings.
Acceptance evidence: domain66/66, application164/164, infrastructure33/33, BDD26 executed/5 excluded, Android262 passed/16 fixture skips; lint passed. Disposable SQL/RLS/PostgREST gate passed aliases, metadata/rating preservation, member isolation, replay, reset, archive and correction lifecycle.25 reporting/inventory controls passed. Pinned clean-checkout Groma gate passed100 components317sources13flows83reviewedduplicates, two scans created zero components; no pin/exception changes and no new duplicate groups.
Architecture impact: additive scoped values and production sync seam within existing app/domain modules. No new deployment, identifier/wire/schema/Room migration. Existing server canonical IDs are retained. Conditional migration AC5: no migration proposed. ADR impact: none, existing ADR0018 and0027 remain applicable.
README impact: updated canonical session behavior, reproduction and remaining name/offline/renaming seams. Business requirements impact: none, metadata-independent identity and explicit aliases remain existing policy; no new rating policy introduced. Diagram impact: existing canonicalband co-owns two small values; sync/client descriptions and two source-backed collaboration rows updated. Validation package: backlog/docs/canonical-rating-reference-validation.md. Reproducible source-level manual check documented; no human device/release approval claimed.
Finalized plan: characterize; add metadata-free scope refs preserving reviewed snapshot equality; integrate production sync; preserve exact-name fallback/Room/pending; independent review/fix; units/lint/real API; map/test inventory reconciliation. Complete initial workflow only within a session after canonical pull. Durable offline identity, renaming and other name-keyed ports explicitly remain compatibility seams.
<!-- SECTION:NOTES:END -->
