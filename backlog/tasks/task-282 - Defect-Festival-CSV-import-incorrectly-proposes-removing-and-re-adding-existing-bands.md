---
id: TASK-282
title: >-
  Defect: Festival CSV import incorrectly proposes removing and re-adding
  existing bands
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-12 07:20'
updated_date: '2026-12-12 07:23'
labels:
  - bug
  - festival-csv-import
  - canonical-band-identity
dependencies: []
references:
  - reviewfestivalcsvusecase
modified_files:
  - application/src/test/resources/summer_breeze_2027_import.csv
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
## Problem

When importing the updated Summer Breeze 2027 bands CSV, the import review proposes both adding and removing existing bands, including Abbie Falls.

An updated lineup import should preserve existing canonical band identities and only propose genuine changes.

Type: Bug
Component: Festival CSV import / canonical band identity

## Investigation

- Reproduce using summer_breeze_2027_import.csv.
- Compare imported IDs and names against existing canonical band identities.
- Investigate case sensitivity, whitespace, generated IDs and confirmed aliases.
- Determine whether the issue originates in CSV generation, identity resolution or change detection.
- Verify compliance with ADR0016, ADR0018 and ADR0019.
- Check whether existing ratings, metadata and lineup relationships are at risk.

## Implementation constraints

- Follow AGENTS.md, the Backlog CLI workflow, Groma instructions and existing engineering skills.
- Follow red → green → refactor.
- Do not introduce a workaround requiring users to retrieve internal canonical IDs before creating a festival CSV.
- Do not change approved identity-matching rules without explicit approval.
- Distinguish local lineup updates from group-wide festival creation and verify both workflows where affected.
- Assess architecture impact before implementation; obtain explicit human approval before any architecture-significant change and create or update an ADR if approved.
- Keep scope focused on this defect and preserving approved identity behavior.

## Delivery expectations

Complete the validation package in backlog/docs/delivery-governance.md before merge or Done, including automated tests, manual validation, TDD/BDD evidence, final implementation plan, risks, and canonical impact notes: README impact: updated ... or none, because ...; Business requirements impact: updated ... or none, because ...; Diagram impact: updated ... or none, because ...; ADR impact: created ..., updated ... or none, because ....
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Root cause is reproduced, documented and covered by a failing regression test before implementation.
- [ ] #2 Given an identical lineup has already been imported, when it is imported again, then the review proposes no changes.
- [ ] #3 An exact band-name match with a different CSV ID does not produce a removal and addition.
- [ ] #4 Capitalisation and whitespace differences are handled consistently with the approved identity rules.
- [ ] #5 Confirmed aliases and potential identity matches are handled through the approved review workflow.
- [ ] #6 Ambiguous matches never result in automatic identity merging.
- [ ] #7 Only genuinely new bands are proposed as additions.
- [ ] #8 Only genuinely absent lineup entries are proposed as removals.
- [ ] #9 Canonical identities, metadata, music links, personal ratings, planning ratings, after-ratings and rating history are preserved.
- [ ] #10 Importing and accepting no changes performs no destructive writes.
- [ ] #11 The actual Summer Breeze 2027 CSV is included as a regression fixture.
- [ ] #12 The README and CSV schema documentation accurately describe identity matching and ID requirements.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Reproduce the uppercase Summer Breeze CSV against the checked-in canonical lineup at ReviewFestivalCsvUseCase.review; record name/ID/whitespace findings and add the actual CSV fixture plus a failing regression before production changes.
2. Obtain explicit approval for extending local CSV review with existing canonical identity proposals and explicit nonexact/alias choices. Preserve ADR0016/0018 rules, local-only updates and separate atomic group creation. Do not implement the extension before approval.
3. After approval, resolve chosen canonical names before diffing bands and performance references; protect metadata, existing lineup display names and all rating/history stores. Add focused regression and Cucumber scenarios for repeated imports, changed IDs, whitespace, aliases, ambiguity, genuine additions/removals, stale review and no-write cancellation.
4. Update README, CSV schema and relevant business requirements; add ADR for approved workflow extension. Review test inventory mappings and run JVM, QA, lint, real creation/API and applicable native/upgrade checks.
5. Commit only task-owned changes. Prepare the next patch version and signed APK from a clean checkout, verify version/signature/digest and create an unpublished GitHub draft release. Retain owner/publication gates and report any blockers.
Depth: standard at existing application and Android review boundaries; no dependency, backend, schema or rating-policy change. Initial work is read-only diagnosis and regression coverage; production architecture extension awaits approval. Risks: false positive matches, companion references, local/shared distinction, retained review state, unrelated dirty checkout, required release evidence.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Architecture-significant change: no for the current diagnosis/regression-only phase. Production workflow extension is architecture-significant and awaiting explicit human approval. Root cause evidence: Downloads/summer_breeze_2027_import.csv contains ABBIE FALLS whereas data/summer-breeze-2027/bands.csv contains Abbie Falls. ReviewFestivalCsvUseCase.parse matches exact names and preview uses canonical name as persisted identity; CSV band_id is only validated/referenced. ADR0018 requires explicit nonexact/alias choices; ADR0019 currently has no local identity-choice flow. Proposed standard option: reuse existing identity review before local diff, requiring explicit choices for case/spacing/aliases/ambiguous suggestions and preserving exact matching. Minimal alternative: block nonexact candidate rows with no resolution flow; insufficient for the requested usable import. Maximum alternative: new generalized shared import service; unnecessary and out of scope. Recommended option changes application review and Android orchestration only, preserves domain policies/ports/persistence and group creation, requires README/schema/business documentation and ADR update after approval.

Added the actual Downloads Summer Breeze 2027 import CSV as a regression fixture. Harness bind succeeded, but doctor reports observedEvents empty and activationVerified false; the real empty patch was rejected by the patch tool, not by a harness hook. No enforcement activation is claimed.

Regression seam: existing public ReviewFestivalCsvUseCase.review/apply, as approved and covered by ADR0019 and its existing application tests. Added reported-uppercase fixture regression and characterization that exact names with changed generated IDs/surrounding whitespace already produce no changes and no writes. Fixture preserves CSV values with normalized line endings.
<!-- SECTION:NOTES:END -->
