---
id: TASK-283
title: >-
  DEF: Reuse existing bands case-insensitively and skip unchanged CSV lineup
  entries
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-12 10:13'
updated_date: '2026-12-12 19:43'
labels:
  - bug
  - festival-csv-import
  - canonical-band-identity
dependencies: []
references:
  - reviewfestivalbandsusecase
  - reviewfestivalcsvusecase
  - localcsvimportreviewdialog
  - festivalbandreviewdialog
modified_files:
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalBandsUseCaseTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalBandsUseCase.java
  - >-
    application/src/test/java/be/wacken/planner/application/ReviewFestivalCsvUseCaseTest.java
  - >-
    application/src/main/java/be/wacken/planner/application/ReviewFestivalCsvUseCase.java
  - application/src/qaTest/resources/features/reviewed-identity-import.feature
  - >-
    application/src/qaTest/java/be/wacken/planner/application/ReviewedIdentityImportSteps.java
  - >-
    app/src/androidTest/java/be/wacken/planner/LocalCsvImportReviewAndroidTest.java
  - >-
    app/src/androidTest/java/be/wacken/planner/FestivalBandReviewAndroidTest.java
  - README.md
  - backlog/docs/festival-data-csv-schemas.md
  - backlog/decisions/0018-reviewed-canonical-band-aliases.md
  - backlog/docs/business-requirements.md
  - backlog/decisions/0019-reviewed-local-festival-csv-import.md
  - testing/catalog.json
  - testing/test-map.json
  - tools/groma/architecture-baseline.json
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
## Problem and business value

TASK-282 prevents false removal/addition pairs by asking for explicit identity choices, but the Summer Breeze 2027 CSV uppercases about 60 existing band names. Requiring a separate manual link for each case-only difference makes a routine lineup update unnecessarily laborious.

As a festival administrator, I want names that differ only in upper/lower case to reuse the existing canonical band automatically, so that importing an updated lineup skips bands already present and shows only genuine changes.

Example: ABBIE FALLS must reuse Abbie Falls without a per-band linking prompt, even if the CSV ID differs. If Abbie Falls is already in the active lineup and nothing else changes, skip it.

## Owner-approved matching direction

On 12 December 2026 the owner explicitly requested: Link case insensitive and if they are there just skip.

This changes the earlier explicit-review requirement for case-only differences recorded in TASK-282 and ADR0018/ADR0019. Implement automatic reuse for a unique case-insensitive canonical-name match; do not make users confirm around 60 predictable casing matches. Preserve the canonical stored name and identity.

Genuine spelling differences, aliases and ambiguous case-insensitive collisions retain safe review rather than automatic fuzzy merging. This request does not authorize merging existing canonical records, changing ratings, introducing new services/dependencies, or requiring users to retrieve internal IDs. Assess any additional architecture-significant changes separately under AGENTS.md.

## Scope and sources

- Follow-up to TASK-282 and the unpublished 3.0.2 draft.
- Current fix source is codex/task-282-release; signed source d39f80445d6b6527d2c5561f5a18f86287cd3f9f. Preserve the existing identity-review safety checks while removing case-only manual work.
- Reproduce with /Users/dino/Downloads/summer_breeze_2027_import.csv and its checked-in regression fixture. The previous checked-in lineup shares 61 IDs whose names differ only by case.
- Distinguish an existing catalog band from an already-present lineup entry: reuse the catalog identity in either case, and propose a lineup addition only when it is genuinely absent from that festival.
- Verify local lineup updates and group-wide festival creation wherever this matching change affects them. Local updates must remain local.
- Read ADR0016, ADR0018, ADR0019 and the relevant business requirements before implementation.
- Metadata enrichment beyond existing rules, internal-spacing normalization changes, broad fuzzy matching, alias-policy changes and release publication are outside this defect.

## Delivery expectations

Follow AGENTS.md, the Backlog CLI and Groma workflow. Prove the current excessive case-only review with a failing regression before implementation, then use red → green → refactor and executable BDD. Complete the delivery-governance validation package and record README impact, Business requirements impact, Diagram impact and ADR impact with canonical updated/none wording. Update the matching-rule documentation to reflect the owner-approved change; do not retain contradictory case-only manual-confirmation guidance.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given exactly one existing canonical band named Abbie Falls, when a CSV contains ABBIE FALLS or abbie falls, then the existing identity is reused automatically without a manual linking prompt, independently of CSV ID.
- [ ] #2 Given a case-insensitively matched band is already in the active lineup and has no genuine data changes, when it is reimported, then it is skipped with no addition, removal, identity-choice row or other change requiring acceptance.
- [ ] #3 Given a matching canonical band exists outside the target lineup, when it is imported, then only the genuinely new lineup entry is proposed and no duplicate canonical band is created.
- [ ] #4 Importing an identical effective lineup twice yields no changes; accepting an unchanged review performs no persistence writes.
- [ ] #5 The actual Summer Breeze 2027 CSV regression proves that existing case-only matches require no individual links; only genuinely new or absent lineup entries and non-case identity questions remain for review.
- [ ] #6 Canonical stored names and identities, metadata, music links, personal ratings, planning ratings, after-ratings, history and existing lineup labels are preserved.
- [ ] #7 Matching is deterministic across device locales, keeps existing surrounding-whitespace handling and exact-match precedence, and never silently chooses between multiple case-insensitive canonical candidates or merges existing records.
- [ ] #8 Genuine spelling differences and alias-only matches continue through the existing explicit review workflow; this defect does not introduce automatic fuzzy matching.
- [ ] #9 Affected local CSV update and group-wide festival creation workflows use the approved case-insensitive reuse behavior while preserving their separate local/shared write and transaction boundaries.
- [ ] #10 A failing regression is recorded before implementation, and application/BDD plus relevant adapter/native tests verify automatic reuse, skipping, ambiguity, preservation and no-write behavior.
- [ ] #11 README, CSV schema, affected business requirements and ADR0018/ADR0019 accurately document automatic case-insensitive reuse, skipping existing lineup entries, file-local CSV IDs and the remaining explicit-review cases; diagram/ADR impact and validation evidence are recorded.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Confirm current TASK-282 source and the actual91-row CSV; characterize the shared ReviewFestivalBandsUseCase.review and local ReviewFestivalCsvUseCase.review/apply seams. Resolve the real session/harness blocker before source edits; do not reset or rebind the rejected TASK-282 state.
2. RED: add a public application regression requiring a unique case-only match to resolve automatically and an already-present lineup band to produce no choices/changes/writes. Add ambiguity/exact-precedence/locale cases and preserve explicit spelling/alias tests.
3. GREEN: use unique locale-independent case-insensitive canonical-name matching in the existing application review. Carry automatically matched canonical names into local band diffing and companion references. Keep exact-name precedence, ambiguous review, canonical metadata/labels and scoped data intact. Reuse the existing reviewed creation request; no backend/schema/API migration is expected.
4. Extend actual Summer Breeze regression to require zero case-only choices and unchanged repeat-import skipping. Update BDD/native tests so genuine alias/spacing/spelling questions still require choices while casing does not. Verify group-wide reviewed creation with canonical IDs and local no-write behavior.
5. Update README, CSV schema, affected business requirements, ADR0018/0019 and reviewed test mappings. Run application/domain/BDD, affected Android unit/native and real creation checks; assess Groma semantic changes with exact evidence. Preserve known baseline native failures without claiming a waiver.
6. Finalize validation package and plan through CLI, check supported acceptance criteria, commit task-owned changes and rebuild a fresh signed local release APK after cleaning previous local output. This task does not authorize publishing a release or modifying the existing draft.
Depth: minimal application-policy fix using existing seams, with standard regression/persistence validation. Existing behavior characterized by TASK-282 tests; new behavior follows red→green→refactor. Risks: multiple canonical bands differing only by case, locale-sensitive normalization, companion references, duplicate uploaded spellings and mistakenly weakening genuine alias/spelling review. README/business/diagram/ADR impacts must reflect the new automatic case-only policy. Architecture-significant beyond the explicitly approved case-only rule change: none currently expected; reassess if new ports/contracts/persistence become necessary.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Started by explicit owner instruction Start work. Owner approval scope is the prior instruction Link case insensitive and if they are there just skip; this supersedes only case-only manual confirmation, not fuzzy/alias ambiguity safety. Architecture assessment: approved case-only matching-policy change within the existing application review, no new module/port/schema/dependency expected. Before source edits, resolve the actual harness/session blocker: this session is bound to TASK-282 and its final check rejected unobserved task-file changes because hooks were not observed. Do not reset/rebind or fabricate events. Asked owner whether to authorize manual CLI checkpoint workflow here or start a fresh hook-enabled session. In the meantime only task metadata and read-only diagnosis are being performed.

Owner instruction finish the previous tasks and start this one resolves the requested handover in this chat: TASK-282 delivered implementation/draft scope is closed with existing13/13 AC; release-wide failures and inactive hooks stay visible. Continue TASK-283 using direct Backlog CLI file checkpoints and manual validation evidence, with no claim of active hook enforcement. Do not reset/rebind TASK-282 harness state or manufacture events. Approval received for the product rule: Link case insensitive and if they are there just skip; subsequent Start work and finish/continue instructions authorize implementation. No additional persistence/API/boundary change expected.

RED: shared review case-only regression failed (5 tests,1 failure at line18). GREEN: exact canonical names retain precedence; a unique equalsIgnoreCase canonical match now supplies automatic reuse. Ambiguous case collisions remain without an automatic selection. Existing Proposal accessor retained for source compatibility; group creation UI already consumes it without per-band prompts.

RED local skip regression failed because canonical automatic selection was not carried into the local diff. GREEN: use automatically selected canonical names for both BAND parsing and supplied performance references before preview. Existing metadata/labels and no-write empty acceptance stay unchanged.

Reviewed mapping boundaries: modified public JVM tests are controlled application components; two actual dialog/Room instrumentation files remain native-device; case-only Gherkin has a dedicated task283 mapping. Updated only reviewed hashes. Build-output collision also left missing generated Room nestmate classes in the first native attempt; all Gradle writers have finished. Clean Android rebuild and subsequent checks will run serially.

Fresh independent review found one Important Spec issue: ambiguous case-insensitive non-ASCII candidates can disappear through ASCII-only fuzzy suggestions. Added a public shared regression for Cyrillic and Turkish-locale collisions before fixing it. No Critical or Minor findings. Will guarantee inclusion of all case-insensitive canonical candidates without selecting ambiguous matches.

Review-finding RED: both non-ASCII collision regressions failed (shared line46 and local line156). GREEN fix explicitly includes every equalsIgnoreCase canonical candidate in suggestions, independent of the existing fuzzy normalizer. Ambiguous case collisions remain unselected; no broad fuzzy/alias policy changed. This addresses the single Important review finding; no re-review requested.

Independent validation review of external candidate cf7b5a2: architecture/ownership/pins/duplicates/dispositions/exceptions and compiler-warning categories/counts unchanged; method-ref facts254 unchanged. External-type facts5105→5107, unsupported calls11917→11937 from existing application case matching/canonical translation; no new framework or source ownership. Coverage2920/1764/15419→2921/1764/15439; no decrease. Updated only reviewed informational facts/coverage/review metadata with TASK283, no new exception/suppression. Existing signed emulator installation was preserved after native signature-mismatch attempt (0 executed); switched to new explicit data/cache image files rather than uninstalling.
<!-- SECTION:NOTES:END -->
