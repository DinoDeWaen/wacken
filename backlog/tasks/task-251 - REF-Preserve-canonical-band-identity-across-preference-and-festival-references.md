---
id: TASK-251
title: >-
  REF: Preserve canonical band identity across preference and festival
  references
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:54'
updated_date: '2026-12-08 13:45'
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
## Implementation summary

Preserves canonical band references, member/festival scope and ambiguity rejection through production rating synchronization.

## Acceptance criteria validation

All 7 acceptance criteria are checked in the canonical Backlog CLI. The original task-specific validation and any limitations are preserved verbatim below. This reconciliation changes note structure only; it checks no additional criterion and records no human acceptance.

## How to test

The approved implementation was fast-forwarded into main from30c1422 to256958b on8December2026. A clean checkout of that merged commit passed domain/application/infrastructure JVM suites, Android JVM debug/release suites, ordinary Cucumber BDD, coverage gates and lintDebug. All23 opt-in real SQL/HTTP BDD examples passed after starting the local Docker engine; the creation gate executed16 HTTP regressions without skips, including Summer Breeze63-band import. Ordinary Android JVM fixture skips remain skips. Groma passed with111components,352owned sources,14flows and92reviewed duplicate groups. Reporting31/31 and harness34/34 controls passed. Reproduce with the README commands and JDK21/installed Android SDK; use disposable SQL fixtures. The clean validation checkout excludes preserved unrelated TASK246 WIP. Prior native evidence remains as recorded below; this audit adds no emulator or human execution.

## TDD / BDD / approval-test evidence

Existing red-to-green and characterization evidence is preserved below. The merge/audit changes no runtime policy and needed no new implementation test. Relevant checks were rerun on merged source256958b. Assertions and exact example inputs remain in the committed tests, including their failure controls; no skipped gate is represented as passing.

## Architecture impact

Architecture-significant change: yes for the original task. Accepted ADR0027 and incremental application context boundaries. Canonical reference validation is documented in backlog/docs/canonical-rating-reference-validation.md.
Approval received: owner approved the standard design in this chat; doc-2 records the concrete approved scope. No new design was introduced by this merge audit.

The merge/audit itself introduces no new architecture, API, schema or dependency design. ADR impact: none, because integration adds no architectural decision beyond the already-approved implementation; original ADR evidence remains below.

## README impact

README impact: updated with the merged implementation, documenting the implemented domain boundaries, rating roles, relevant BDD commands and evidence limits. This note-format reconciliation requires no additional README change because public behavior/setup are unchanged.

## Business requirements impact

Business requirements impact: updated through the current rating requirements in doc-3 and linked from the README; original task-specific rule impacts remain below. The merge audit changes no business rule and does not restore superseded unconditional-promotion expectations.

## Diagram impact

Diagram impact: none, because this merge audit and note formatting change no architecture semantics. The merged approved Groma model passed its fresh two-scan gate.

## Commits / logical change list

Implementation history and per-task logical changes are preserved below and are now included in main at256958b. The integration fast-forward retained the preceding TASK275 changes. This audit used the Backlog CLI from /Users/dino/Documents/backlog/wacken for all task metadata updates.

## Risks and follow-up

TASK266 remains In Progress with genuine human/report acceptance and exact-artifact device/upgrade requirements open. TASK246 remains an independent nondeferrable release blocker. No shared backend rollout, publication or owner acceptance was performed. Earlier explicit limitations and deferred findings remain in the original evidence ledger below. Current main's reporting dependency audit has3moderate findings and0high/critical; no automatic dependency upgrade or risk acceptance was applied. Original note text is retained for chronology, not as a claim that older artifacts certify the new build.

## Original implementation ledger (preserved verbatim)

Implementation summary: production canonical pull/edit/push session now retains member/festival/band IDs independently of metadata, with unchanged Room/pending and RPC contracts. Independent review found the initial adapter-only path was unused; fixed with CanonicalRemote and a real sync read/edit/write regression, then re-reviewed without important findings.
Acceptance evidence: domain66/66, application164/164, infrastructure33/33, BDD26 executed/5 excluded, Android262 passed/16 fixture skips; lint passed. Disposable SQL/RLS/PostgREST gate passed aliases, metadata/rating preservation, member isolation, replay, reset, archive and correction lifecycle.25 reporting/inventory controls passed. Pinned clean-checkout Groma gate passed100 components317sources13flows83reviewedduplicates, two scans created zero components; no pin/exception changes and no new duplicate groups.
Architecture impact: additive scoped values and production sync seam within existing app/domain modules. No new deployment, identifier/wire/schema/Room migration. Existing server canonical IDs are retained. Conditional migration AC5: no migration proposed. ADR impact: none, existing ADR0018 and0027 remain applicable.
README impact: updated canonical session behavior, reproduction and remaining name/offline/renaming seams. Business requirements impact: none, metadata-independent identity and explicit aliases remain existing policy; no new rating policy introduced. Diagram impact: existing canonicalband co-owns two small values; sync/client descriptions and two source-backed collaboration rows updated. Validation package: backlog/docs/canonical-rating-reference-validation.md. Reproducible source-level manual check documented; no human device/release approval claimed.
Finalized plan: characterize; add metadata-free scope refs preserving reviewed snapshot equality; integrate production sync; preserve exact-name fallback/Room/pending; independent review/fix; units/lint/real API; map/test inventory reconciliation. Complete initial workflow only within a session after canonical pull. Durable offline identity, renaming and other name-keyed ports explicitly remain compatibility seams.
<!-- SECTION:NOTES:END -->
