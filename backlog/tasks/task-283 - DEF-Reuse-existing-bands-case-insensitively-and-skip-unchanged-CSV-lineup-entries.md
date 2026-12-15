---
id: TASK-283
title: >-
  DEF: Reuse existing bands case-insensitively and skip unchanged CSV lineup
  entries
status: Done
assignee:
  - '@codex'
created_date: '2026-12-12 10:13'
updated_date: '2026-12-12 19:48'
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
- [x] #1 Given exactly one existing canonical band named Abbie Falls, when a CSV contains ABBIE FALLS or abbie falls, then the existing identity is reused automatically without a manual linking prompt, independently of CSV ID.
- [x] #2 Given a case-insensitively matched band is already in the active lineup and has no genuine data changes, when it is reimported, then it is skipped with no addition, removal, identity-choice row or other change requiring acceptance.
- [x] #3 Given a matching canonical band exists outside the target lineup, when it is imported, then only the genuinely new lineup entry is proposed and no duplicate canonical band is created.
- [x] #4 Importing an identical effective lineup twice yields no changes; accepting an unchanged review performs no persistence writes.
- [x] #5 The actual Summer Breeze 2027 CSV regression proves that existing case-only matches require no individual links; only genuinely new or absent lineup entries and non-case identity questions remain for review.
- [x] #6 Canonical stored names and identities, metadata, music links, personal ratings, planning ratings, after-ratings, history and existing lineup labels are preserved.
- [x] #7 Matching is deterministic across device locales, keeps existing surrounding-whitespace handling and exact-match precedence, and never silently chooses between multiple case-insensitive canonical candidates or merges existing records.
- [x] #8 Genuine spelling differences and alias-only matches continue through the existing explicit review workflow; this defect does not introduce automatic fuzzy matching.
- [x] #9 Affected local CSV update and group-wide festival creation workflows use the approved case-insensitive reuse behavior while preserving their separate local/shared write and transaction boundaries.
- [x] #10 A failing regression is recorded before implementation, and application/BDD plus relevant adapter/native tests verify automatic reuse, skipping, ambiguity, preservation and no-write behavior.
- [x] #11 README, CSV schema, affected business requirements and ADR0018/ADR0019 accurately document automatic case-insensitive reuse, skipping existing lineup entries, file-local CSV IDs and the remaining explicit-review cases; diagram/ADR impact and validation evidence are recorded.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed: closed delivered TASK-282 implementation/draft scope and recorded handover; preserved release-wide gates and rejected harness state. Continued in this chat with documented manual CLI checkpoints; no active-hook enforcement claim.
2. RED→GREEN: shared automatic-case regression failed5tests/1failure before matcher change; local no-choice/no-write skip regression failed before automatic canonical-name carry-through. Unique locale-independent equalsIgnoreCase matching now reuses canonical identity, with exact spelling precedence.
3. Completed: application tests cover catalog-only additions, canonical metadata/performance references, ASCII ambiguity, Turkish locale, all61 case-only matches in the actual91-row CSV and repeat imports. Genuine alias/internal-spacing/spelling reviews remain. Native local and group review tests plus executable BDD verify no individual case-only links.
4. Review fix completed: independent review found non-ASCII case candidates disappearing through fuzzy normalization. Shared/local regressions both failed before explicitly including all case-insensitive candidates in suggestions; full relevant suite then passed. No Critical or Minor findings remain.
5. Completed docs and reviewed test mappings: README/Mermaid workflow, CSV schema, BR034/091/092, ADR0018/0019. Independently reviewed bounded Groma informational fact/coverage deltas; no architecture/ownership/pins/duplicates/exceptions/compiler-warning changes. Semantic gate and27 fixtures passed.
6. Completed serial verification: domain69, application197, infrastructure33, BDD70, Android unit325 (16 opt-in integration skips), lint/coverage/ArchUnit, reporting31, native13/13 and real PostgreSQL/PostgREST creation with no skips. Earlier parallel build-output collision recovered with a clean serial rebuild. Existing signed emulator installation preserved; final native run used fresh explicit data/cache images.
7. Completed fresh signed local APK build from clean2ea0ed025accaa1cd96ddf9db639fedd5327d15b after deleting previous local build output via :app:clean; signatures/package/version/minSdk/digest verified. Source branch pushed. Final Backlog evidence/Done metadata will be committed. No release publication, tag, existing-draft replacement or merge is part of this task.
Depth: minimal application-policy fix at existing seams. No new ports/schema/API/dependencies or rating-policy change. Owner approval covers automatic case-only reuse and skipping; genuine ambiguity and aliases still require review. Existing broad native/publication limits from TASK-282 remain separate, not waived. Manual CLI handover does not repair or reset the earlier inactive-hook harness.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Unique case-insensitive canonical-name matches now reuse the existing band automatically. Entries already present in the active lineup with no genuine data changes produce no linking questions, changes or writes. Exact spelling takes precedence. Ambiguous case collisions, internal-spacing differences, genuine spelling changes and aliases retain explicit review; canonical records are never merged. Canonical stored names, metadata/music links, existing lineup labels, scoped ratings and history remain intact.

The existing shared review supplies canonical IDs to group-wide reviewed creation without per-band casing prompts; final festival confirmation remains. Local CSV preview carries the selected canonical name into band rows and companion performance references. Local/shared transaction boundaries and the published legacy exact-name RPC are unchanged.

Source branch: codex/task-283-case-insensitive-import. Product commit cf7b5a2; reviewed architecture evidence2ea0ed025accaa1cd96ddf9db639fedd5327d15b. TASK-282 delivered fix/draft scope closed separately in0dacda9 and pushed to its existing delivery branch; publication/human gates remain separate.

## Acceptance criteria validation

AC1-4: shared/public local review tests cover uppercase/lowercase, different file-local IDs, trimming, already-present no-op entries, catalog-only reuse with one lineup addition, repeat imports and no-write acceptance. Existing metadata and labels retained.
AC5: actual Summer Breeze91-row fixture has61 shared case-only names, all now excluded from individual identity choices. After reviewing genuine spelling/new-match questions, expected29 additions and removal of Regarde Les Hommes Tomber remain; reimport produces no effective changes. Abbie Falls is never replaced because of casing.
AC6: native Room/TSV before/after checks cover opinion/planning/after/history/pending metadata/lineup state and write-free completion. Existing rollback/cancellation tests remain passing. No rating repository was added to the importer.
AC7/8: exact spelling wins; ambiguous ASCII/Cyrillic and Turkish-locale collisions remain unselected with both candidates visible. Device locale does not select identity. Confirmed aliases/internal spacing still require explicit choices. No automatic fuzzy matching or alias writes.
AC9: actual local dialog and group creation dialog tests prove automatic casing reuse; real PostgreSQL/PostgREST creation gate retains canonical/new/reviewed-alias/atomicity/RLS/replay/collision behavior. No backend migration/API change.
AC10: shared and local RED evidence precedes implementation; review-finding RED precedes its fix. Public application, BDD and native tests pass.
AC11: README, CSV schema, current business rules and ADR0018/0019 updated consistently; reviewed catalog/source mappings retained.

## How to test

### Automated tests

JDK21 and Android SDK configured. Passed final command: ./gradlew :domain:test :application:test :application:qaTest :infrastructure:test :app:testDebugUnitTest :app:lintDebug. Domain69/69, application197/197, infrastructure33/33 and executable BDD70/70 passed. Android JVM325 definitions completed without failures, with16 existing opt-in integration skips. Coverage and ArchUnit passed. lintDebug and git diff --check passed.
Passed: sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.LocalCsvImportReviewAndroidTest,be.wacken.planner.FestivalBandReviewAndroidTest.13/13 native API36 tests, zero skips; actual local no-choice/no-write skip, explicit alias review, rollback/cancel/retained rows and group final summary without individual casing links.
Passed serially: sh scripts/verify-festival-creation.sh with JAVA_HOME/ANDROID_HOME. Real PostgreSQL/PostgREST creation gate passed with no skipped tests.
Passed: python3 -m unittest discover -s scripts/tests -p test_testing*.py:31/31. Reviewed source hashes and dedicated case-local-csv-case-skip acceptance mapping.
Passed pinned Bun1.4.3: groma-gate fixtures27/27,40 assertions; verify-groma semantic gate passed111 components/353 owned sources/14 flows/92 duplicate groups with two repeatable scans. Existing labelled scanner limitations remain; no new exceptions.
Fresh signed local build passed: ./gradlew :app:clean :app:assembleRelease via collector record45109b74-e402-4eda-999e-21336061b598, clean source2ea0ed025accaa1cd96ddf9db639fedd5327d15b. APK app/build/outputs/apk/release/app-release.apk; package be.wacken.planner; version3.0.2/code47; minSdk23. SHA2563f44cd91d53707c0b03229019e7975a260a895724e47d21c9204f1aaea7ad339. apksigner verifies v1/v2 and existing signer ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f. This is a local validation APK, not a new official release; existing GitHub draft was not replaced.

### Manual validation

No physical-device or human acceptance performed. Steps: open the active festival local CSV import, choose actual Summer Breeze CSV and review. Existing uniquely matched uppercase/lowercase names such as ABBIE FALLS must be skipped without linking prompts. Review only genuine spelling/alias/ambiguous questions and real lineup changes. Reimport unchanged effective lineup and use Done; metadata/ratings remain unchanged. In Add Festival, case-only canonical matches go directly to the final summary, which still requires confirmation. Automated native tests exercise both actual dialog paths and local Room/TSV state.

## TDD / BDD / approval-test evidence

Initial shared regression uniqueCaseOnlyNamesReuseCanonicalIdentityWithoutIndividualChoices failed at line18 (5 tests,1failure) before automatic matching. Initial local caseOnlyExistingLineupEntryIsSkippedWithoutIdentityChoicesOrWrites failed at line34 before canonical-name translation. Both became green.
Independent final review found one Important Spec issue: ambiguous non-ASCII case candidates could disappear via the ASCII fuzzy matcher. New shared/local non-ASCII collision tests failed2/2 (lines46/156), then explicit inclusion of every equalsIgnoreCase candidate made them pass with the whole relevant suite. No Critical or Minor findings. Separate source/diagnostic validation review approved only bounded scanner facts, not a broader exception. Existing explicit alias/spelling tests and BDD retained; case-only BDD now asserts automatic skip.

## Architecture impact

Architecture-significant change: yes for the explicitly requested matching-policy amendment; existing boundaries unchanged.
Approval received: owner explicitly requested Link case insensitive and if they are there just skip, then instructed Start work and finish the previous tasks and start this one. Implemented only that rule at the existing framework-free review seam. No new module/port/schema/API-signature/dependency or shared rating-policy change.
ADR: updated0018/0019 for exact precedence, unique case-insensitive reuse, skipping and remaining ambiguity/alias review.
Groma review: external candidate inspected against baseline. Architecture, ownership, pins, duplicates, dispositions, exceptions, compiler warnings and method refs254 unchanged. Informational external-type facts5105→5107 and unsupported calls11917→11937 reflect existing application case matching/canonical translation. Coverage2920/1764/15419→2921/1764/15439. Independent review recorded exact cf7b5a2 deltas before acceptance, no new exception/suppression or coverage decrease. Gate passed afterward.
Workflow handover: continued by owner instruction using direct Backlog CLI checkpoints. The earlier TASK-282 harness denial/inactive hook history remains intact; no reset, rebind, synthetic events or active-hook enforcement claim. Manual completion is documented, not a claim that the rejected harness state was repaired.

## README impact

README impact: updated automatic casing reuse/skipping for local and reviewed group creation, with remaining explicit cases and the Mermaid import workflow.

## Business requirements impact

Business requirements impact: updated BR-034,BR-091,BR-092 to the owner-approved automatic case-only rule; aliases/fuzzy ambiguity remain explicit and legacy API compatibility remains intact.

## Diagram impact

Diagram impact: updated README Mermaid flow to distinguish automatic case-insensitive reuse from remaining review. Groma ownership/containment/flows unchanged and repeatability verified.

## ADR impact

ADR impact: updated ADR0018 and ADR0019 with the bounded owner-approved case-only amendment. No persistence/API decision required.

## Commits / logical change list

0dacda9 closes delivered TASK-282 scope before new work. cf7b5a2 implements/tests/documents automatic reuse and the non-ASCII review correction.2ea0ed0 records reviewed architecture evidence. Final task validation/Done metadata follows without product changes. Both implementation branches pushed; no main merge.

## Risks and follow-up

No publication/tag or existing-draft replacement. Local APK keeps3.0.2/code47 for validation only and has a different digest from the existing draft. Broad native/publication/human gates recorded under TASK-282 remain unresolved and unwaived; the full125-test release suite was not rerun for this bounded policy change. No new API23 or physical/outdoor acceptance. Local import can still be refreshed by shared sync.
Initial parallel verification scripts collided in shared Android generated-class outputs; missing-type/delete/nestmate errors were eliminated by clean serial rerun, not source changes. One native attempt executed0 tests because the existing installation had a different signer; it was preserved, and final13/13 run used fresh explicit data/cache image files. No user app was uninstalled or wiped. Existing workflow/harness limitations remain visible.
<!-- SECTION:NOTES:END -->
