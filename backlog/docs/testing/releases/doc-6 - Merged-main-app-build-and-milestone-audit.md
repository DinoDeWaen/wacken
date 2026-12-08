---
id: doc-6
title: Merged main app build and milestone audit
type: other
created_date: '2026-12-08 14:15'
updated_date: '2026-12-08 14:15'
---
# Merged main app build and milestone audit — 8 December 2026

The owner explicitly requested merge, app build and verification of the canonical milestone. Main fast-forwarded from30c1422 to256958b; the domain implementation is now integrated, rather than confined to its worktree. This document records integration/build evidence; it does not record human release acceptance or publication.

## Signed app

- Source: 256958b194f9df23af9d61dc107d4cb0c1afd15b (merged main implementation).
- APK: /Users/dino/Documents/backlog/wacken/.local/release/domain-quality-main-256958b.apk.
- SHA256: 022a6834fca56c22db05caf37c19b672fecb1f3f6dd94310b33c6749d6e7011a.
- Package: be.wacken.planner; version 3.0; versionCode 45; minSdk 23.
- Signer SHA256: ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f.
- Clean-source build record: a1a7dfae-b643-4441-aabb-a281f4721e80 in .local/domain-release-main-validation/.local/merge-evidence.
- No new signing key, shared backend deployment, tag, push or publication was performed.

The app was built in a clean checkout of merged main so unrelated unfinished TASK246 tests/work were neither overwritten nor silently included. The signed artifact, checksum and source manifest are retained under the canonical repository's .local/release directory. Historical candidate doc-5 remains bound to its older source/APK; do not treat acceptance of that historical report as acceptance of this new artifact.

## Canonical milestone audit

Every task was read through the Backlog CLI from /Users/dino/Documents/backlog/wacken. Checked criteria, DoD, plan, notes and the harness closure-package validator were inspected. Nine older completed tasks had their existing notes structured under required headings through CLI while preserving their original evidence verbatim. Their acceptance checkboxes and status were not changed by note formatting.

| Task | Canonical status | Checked AC | Closure package |
| --- | --- | --- | --- |
| TASK-248 | Done | 8/8 | Verified |
| TASK-250 | Done | 7/7 | Verified |
| TASK-251 | Done | 7/7 | Verified |
| TASK-252 | Done | 7/7 | Verified |
| TASK-253 | Done | 8/8 | Verified |
| TASK-254 | Done | 8/8 | Verified |
| TASK-255 | Done | 8/8 | Verified |
| TASK-256 | Done | 7/7 | Verified |
| TASK-258 | Done | 7/7 | Verified |
| TASK-259 | Done | 7/7 | Verified |
| TASK-260 | Done | 7/7 | Verified |
| TASK-266 | In Progress | 6/8 | Open criteria5/8 |

Result:11of12tasks Done. TASK266 remains In Progress. Criterion5 requires the genuine first-candidate human/defect/retest workflow. Criterion8's complete delivery package remains open because exact-artifact device/upgrade and human acceptance requirements are not yet satisfied. No human execution or owner acceptance is fabricated.

## Fresh merged-source verification

- Domain69/69, application184/184 and infrastructure33/33 JVM tests passed.
- Android JVM debug/release gates passed. The ordinary release report contains317cases:301passed and16environment-gated fixture skips; skips remain skips. The creation API gate executed its16 HTTP regression tests without skips.
- Ordinary Cucumber:67executed,26excluded. Opt-in real SQL/HTTP Cucumber:23executed,70excluded,0failures/errors; includes staged rating upgrade/rollback/member/race/replay and Summer Breeze63-band creation.
- Coverage gates and lintDebug passed.
- Groma:111components,352owned sources,14flows,92reviewed duplicate groups; both clean scans created0components. Existing documented scanner/stale-row warnings remain visible.
- Reporting controls31/31; Backlog harness controls34/34 passed. These are tooling fixtures, not product/human acceptance.
- Initial API selection failed solely because Docker Desktop was stopped; its failed report is retained under /private/tmp/wacken-merge-20261208. After starting Docker, the unchanged tests passed. Ordinary Cucumber reports were restored afterward.
- Reporting dependency audit:3moderate findings,0high/critical, using the merged pinned dependencies. No blind audit fix or owner risk acceptance was applied.
- No emulator test, reboot, reset or device configuration change was added during integration.

## Preserved work and enforcement scope

Unrelated main-checkout WIP was hash-checked and preserved. Only overlapping older milestone drafts/prose were saved in named Git stash4b83f01b6080566c85955564eadfb72385db2cf3 and exact backup /private/tmp/wacken-merge-20261208; they are superseded by implemented/verified versions and were not reapplied over completed statuses. Task266's merge authorization and active plan were restored through CLI. The preceding TASK275 changes remain included in main.

Harness context was bound to TASK266. Doctor reports configuration present but no observed client hook events and activationVerified:false; no automatic enforcement claim is made. Backlog task mutations in this integration use the canonical CLI.

## Remaining release gate

TASK246 remains an independent nondeferrable release blocker. Exact-APK API23/API36 and signed baseline-upgrade checks, genuine human outcomes and explicit owner acceptance remain required before release readiness. Prior focused native evidence is not relabelled as fresh evidence for this APK. Deferred UI findings from the final source review remain recorded in TASK266: archive wording and local opinion-editor refresh on return. The milestone is not archived or declared complete merely because the implementation was merged and an APK built.

README impact: none, because integration adds no behavior beyond the merged documentation.
Business requirements impact: none, because the approved contracts and current doc-3 requirements are unchanged by this audit.
Diagram impact: none, because fresh validation confirms the already-approved map.
ADR impact: none, because no new architectural decision is introduced.
