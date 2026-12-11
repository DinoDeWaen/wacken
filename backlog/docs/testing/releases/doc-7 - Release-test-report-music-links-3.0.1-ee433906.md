---
id: doc-7
title: Release test report music-links-3.0.1-ee433906
type: other
created_date: '2026-12-11T08:30:00Z'
updated_date: '2026-12-11 08:51'
---
# Release test report — music-links-3.0.1-ee433906

<!-- testing:auto:start -->
## Candidate identity and automated evidence

| Field | Value |
| --- | --- |
| Candidate | music-links-3.0.1-ee433906 |
| Source SHA | ee433906c8018ad8e3a4b63f773f0328ded327ad |
| APK SHA256 | a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55 |
| Package/version | be.wacken.planner / 3.0.1 / code 46 |
| Signer SHA256 | ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f |
| Baseline | 3.0 / code 45 / 814de8e72a4e9552f569dd0f19ff9f3e485166976c7b033e7015b265d2cd12fb |
| Installable artifact | [Download candidate](http://127.0.0.1:18765/releases/music-links-3.0.1-ee433906.apk) — verify digest after download |
| Source binding | Clean build record 527e10aa-5154-44f7-92c6-06dd35570cad and matching APK digest |

Only exact-source clean runs count below. Older/mismatched/dirty evidence is excluded.

| Required suite | Outcome | Evidence |
| --- | --- | --- |
| Domain JVM | passed | d40fed21-ad36-4923-8128-f5dbdcf8c39e; 69 observed cases/stages |
| Application JVM | passed | 1852e45c-b29f-4fa5-8c54-c34c7c98105b; 184 observed cases/stages |
| Infrastructure JVM / ArchUnit | passed | 8050ec9e-ac1b-4a80-804d-c23bb4b9354c; 33 observed cases/stages |
| Android JVM debug | passed | d9691245-caf2-44e3-99e8-6db652417ae3; 325 observed cases/stages |
| Android JVM release | passed | 9b51c6b8-856f-4cc9-9b5d-f2289eb41af3; 325 observed cases/stages |
| Executable Cucumber | passed | 4de6d36d-bf30-4fb5-8f84-b3e99b761064; 67 observed cases/stages |
| Festival creation API / SQL | passed | 07cea191-77c0-4d13-bf4b-acb7d3ad34f8; 16 observed cases/stages |
| Rating lifecycle API / SQL | passed | 90a843d6-26de-4b20-ac52-01edd0106e6e; 1 observed cases/stages |
| Android native API23 | Missing | No attributable evidence |
| Android native API36 | Missing | No attributable evidence |
| Groma semantic architecture | passed | ecba3c34-0267-4b88-85de-e471f6ddbe8b; 1 observed cases/stages |
| Domain JaCoCo | passed | 181f7266-526f-46d5-80f8-fd1bd9e5820f; 1 observed cases/stages |
| Application JaCoCo | passed | 265dcb6a-a4be-4aa3-bfe3-6a84091eedb2; 1 observed cases/stages |
| Android lint | passed | 136fbdd0-9c82-45a0-a793-29d4cd155bb3; 1 observed cases/stages |
| Signed upgrade | passed | 16b916e9-f6da-4385-a4c5-9e5b3a4a4fec; 1 observed cases/stages |
| Runner safety controls | passed | 75e4f811-8085-4583-ba62-0bbacbe03b47; 1 observed cases/stages |

Dashboard: [case/run evidence](http://127.0.0.1:8765). Stage-only checks and unavailable operands remain labelled in that evidence.

Known risk: missing, failed or skipped required evidence blocks readiness. A report does not itself approve publication.
<!-- testing:auto:end -->

## Human checklist

Use safe test data and the exact candidate above. These cases start Not run; automation does not fill human results.

### manual-case-list-rate — Saved planning rating appears on the reopened list

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A saved planning rating appears when the band list is reopened
- Expected: List changes from unrated 0 to stored 5

### manual-case-invalid-rating — Invalid rating leaves the list unrated

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Invalid input leaves the existing rating unchanged
- Expected: Rating 6 is rejected; displayed value remains 0

### manual-case-archive-start — Archive returns a read-only start state

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Archiving the active festival shows the archived start state
- Expected: No active festival; archive listed; add festival available

### manual-case-band-without-time — An imported band without a performance remains available for rating

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An imported band without a performance remains available for rating
- Expected: the uploaded band is visible with unrated 0 and not-scheduled context

### manual-case-detail-unknown-links — Unknown music metadata does not invent links

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Unknown music metadata does not invent links
- Expected: both music links are absent and the original biography is readable

### manual-case-list-detail-rating — List and detail show the same saved planning rating

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: List and detail show the same saved planning rating
- Expected: both views show explicit planning rating 5

### manual-case-after-isolation — Recording an after-rating preserves other members and festivals

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Recording an after-rating preserves other members and festivals
- Expected: the active after-rating is 3 while the old festival stays 4 and the friend stays 5

### manual-case-after-reset — Resetting an after-rating records an explicit new operation

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Resetting an after-rating records an explicit new operation
- Expected: the reset has value 0 with a new operation and the controlled timestamp

### manual-case-after-archive-rejected — Normal after-rating edits cannot change an archive

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Normal after-rating edits cannot change an archive
- Expected: the rating is rejected and all stored after-ratings are unchanged

### manual-case-after-outside-lineup — A band outside the selected lineup cannot receive an after-rating

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A band outside the selected lineup cannot receive an after-rating
- Expected: the rating is rejected and all stored after-ratings are unchanged

### manual-case-planning-scope — Editing festival planning cannot change established or after-ratings

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Editing festival planning cannot change established or after-ratings
- Expected: planning is 5 only in that festival while established is 4 and after is 3

### manual-case-archive-failure — A failed archive transaction cannot claim status-only success

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A failed archive transaction cannot claim status-only success
- Expected: the failure is surfaced and the festival remains active

### manual-case-archive-absent — An archive request without an active festival does not reach persistence

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An archive request without an active festival does not reach persistence
- Expected: the request is rejected before the archive gateway

### manual-case-creation-name — A blank festival name cannot reach creation persistence

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A blank festival name cannot reach creation persistence
- Expected: creation is rejected without calling the gateway

### manual-case-creation-exact-names — Creation preserves exact distinct names for authoritative identity review

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Creation preserves exact distinct names for authoritative identity review
- Expected: one gateway request contains two exact distinct names and the trimmed festival name

### manual-case-creation-conflict — A server-side active-festival conflict is not shown as success

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A server-side active-festival conflict is not shown as success
- Expected: the returned creation result retains the conflict

### manual-case-archive-history — Archived history keeps its context and is read-only by default

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Archived history keeps its context and is read-only by default
- Expected: the archive is read-only and shows the retained planning rating and festival name

### manual-case-link-no-match — Choosing no match keeps the uploaded band separate

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Choosing no match keeps the uploaded band separate
- Expected: the uploaded lineup identity and metadata stay unchanged

### manual-case-link-confirmed — Confirmed linking reuses the selected existing metadata

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Confirmed linking reuses the selected existing metadata
- Expected: the lineup retains its uploaded display name and uses the existing catalog band

### manual-case-metadata-missing-only — Catalog enrichment fills missing fields and preserves a nonempty biography

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Catalog enrichment fills missing fields and preserves a nonempty biography
- Expected: the original biography remains and missing music links are filled

### manual-case-csv-invalid — Invalid CSV review does not silently remove existing data

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Invalid CSV review does not silently remove existing data
- Expected: no removal is proposed and no master data has been written

### manual-case-csv-stale — A changed import baseline requires a fresh review

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A changed import baseline requires a fresh review
- Expected: applying the earlier review is rejected without replacing bands

### manual-case-csv-selective — Accepting an addition preserves a rejected removal and existing metadata

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Accepting an addition preserves a rejected removal and existing metadata
- Expected: both uploaded and catalog bands remain with their existing metadata

### manual-case-export-separate-values — Export keeps established, planning and after-ratings separate

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Export keeps established, planning and after-ratings separate
- Expected: the CSV has separate typed rows with exact values and member scope

### manual-case-correction-member — Another member's archived review cannot be submitted

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Another member's archived review cannot be submitted
- Expected: the correction is rejected before the correction gateway

### manual-case-correction-active — Active festival edits cannot enter archived correction mode

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Active festival edits cannot enter archived correction mode
- Expected: the correction is rejected before the correction gateway

### manual-case-api-creation — Real creation preserves canonical reuse, own seeding, rollback and replay

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Real creation preserves canonical reuse, own seeding, rollback and replay
- Expected: Unchanged real SQL and HTTP assertion suites complete with exit 0 and their success marker.

### manual-case-api-rating — Real archive and corrections preserve the delivered four-five-three lifecycle

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Real archive and corrections preserve the delivered four-five-three lifecycle
- Expected: Unchanged real SQL and HTTP assertion suites complete with exit 0 and their success marker.

### manual-case-opinion-archive-matrix — Archive and explicit decisions produce exact independent values

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Archive and explicit decisions produce exact independent values
- Expected: Exact values and invariants from fresh named SQL/HTTP observations; every original gate assertion also passes.

### manual-case-opinion-all-fresh — Accept all applies both eligible reviewed rows exactly once

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Accept all applies both eligible reviewed rows exactly once
- Expected: Exact values and invariants from fresh named SQL/HTTP observations; every original gate assertion also passes.

### manual-case-opinion-once-seed — New festival intent uses accepted opinions once

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: New festival intent uses accepted opinions once
- Expected: Exact values and invariants from fresh named SQL/HTTP observations; every original gate assertion also passes.

### manual-case-opinion-recovery — Real failures and races preserve deterministic recovery invariants

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Real failures and races preserve deterministic recovery invariants
- Expected: Exact values and invariants from fresh named SQL/HTTP observations; every original gate assertion also passes.

### manual-case-group-preferences — Exact member preferences determine single-performance selection

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Exact member preferences determine single-performance selection
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-group-conflicts — Timed alternatives retain current winners and ties

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Timed alternatives retain current winners and ties
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-group-walking — Walking is visible context between consecutive selected acts

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Walking is visible context between consecutive selected acts
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-group-day-cutoff — Two AM is the festival-day boundary

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Two AM is the festival-day boundary
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-manual-choice-recovery — Manual alternative survives offline reopen and clear restores generation

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Manual alternative survives offline reopen and clear restores generation
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-planning-role-isolation — Overall and performance edits cannot change a festival schedule

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Overall and performance edits cannot change a festival schedule
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-identity-search — Searching candidates never silently changes identity

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Searching candidates never silently changes identity
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-identity-choice — An explicit candidate or no-match controls the lineup

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An explicit candidate or no-match controls the lineup
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-metadata-evidence — Metadata evidence is proposed before explicit acceptance

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Metadata evidence is proposed before explicit acceptance
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-metadata-stale-link-protected — An accepted stale metadata proposal cannot overwrite an existing link

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An accepted stale metadata proposal cannot overwrite an existing link
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-import-known-new — Accepting a new lineup band preserves rejected removal and canonical metadata

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Accepting a new lineup band preserves rejected removal and canonical metadata
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-import-rejection — Rejected or invalid import rows preserve existing data

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Rejected or invalid import rows preserve existing data
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-import-persistence-failure — A failed import transaction cannot report success

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A failed import transaction cannot report success
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-stable-reference-rename — Metadata and festival renaming preserve canonical rating references

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Metadata and festival renaming preserve canonical rating references
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-case-verified-music-evidence — Corroborated artist evidence and approval govern missing music links

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Corroborated artist evidence and approval govern missing music links
- Expected: Exact outcomes specified in the executable examples; current production policy executes through public application interfaces.

### manual-startup — Install and open cached application

- Preconditions: Use the exact signed candidate APK and disposable/explicitly backed-up test data
- Environment: API23/API36; dark/light
- Steps: Install candidate, launch, inspect cached bands/schedule/settings, close and reopen
- Expected: No crash; correct selected festival and cached values; no lost pending work

### manual-offline — Offline and recovery

- Preconditions: Isolated test device with known cached fixture/session and pending edit
- Environment: API23/API36; dark/light
- Steps: Disable connectivity manually, reopen cached views, edit a fixture rating, restore connectivity and review sync
- Expected: Cached work remains usable; pending edit survives; acknowledged data converges without duplication

### manual-upgrade — Supported signed upgrade

- Preconditions: Isolated device with verified same-signer baseline and safe cached/pending fixtures; never uninstall to force update
- Environment: Supported baseline/API; both appearances
- Steps: Install the higher-versionCode candidate over the baseline and inspect retained session, preferences, festivals and pending work
- Expected: Compatible update preserves data and launches normally; signed upgrade automation remains required

## Human outcomes

| Case | Result | Tester | UTC date | Environment | Actual outcome | Evidence | Defect | Retest of |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| manual-case-list-rate | Not run | | | | | | | |
| manual-case-invalid-rating | Not run | | | | | | | |
| manual-case-archive-start | Not run | | | | | | | |
| manual-case-band-without-time | Not run | | | | | | | |
| manual-case-detail-unknown-links | Not run | | | | | | | |
| manual-case-list-detail-rating | Not run | | | | | | | |
| manual-case-after-isolation | Not run | | | | | | | |
| manual-case-after-reset | Not run | | | | | | | |
| manual-case-after-archive-rejected | Not run | | | | | | | |
| manual-case-after-outside-lineup | Not run | | | | | | | |
| manual-case-planning-scope | Not run | | | | | | | |
| manual-case-archive-failure | Not run | | | | | | | |
| manual-case-archive-absent | Not run | | | | | | | |
| manual-case-creation-name | Not run | | | | | | | |
| manual-case-creation-exact-names | Not run | | | | | | | |
| manual-case-creation-conflict | Not run | | | | | | | |
| manual-case-archive-history | Not run | | | | | | | |
| manual-case-link-no-match | Not run | | | | | | | |
| manual-case-link-confirmed | Not run | | | | | | | |
| manual-case-metadata-missing-only | Not run | | | | | | | |
| manual-case-csv-invalid | Not run | | | | | | | |
| manual-case-csv-stale | Not run | | | | | | | |
| manual-case-csv-selective | Not run | | | | | | | |
| manual-case-export-separate-values | Not run | | | | | | | |
| manual-case-correction-member | Not run | | | | | | | |
| manual-case-correction-active | Not run | | | | | | | |
| manual-case-api-creation | Not run | | | | | | | |
| manual-case-api-rating | Not run | | | | | | | |
| manual-case-opinion-archive-matrix | Not run | | | | | | | |
| manual-case-opinion-all-fresh | Not run | | | | | | | |
| manual-case-opinion-once-seed | Not run | | | | | | | |
| manual-case-opinion-recovery | Not run | | | | | | | |
| manual-case-group-preferences | Not run | | | | | | | |
| manual-case-group-conflicts | Not run | | | | | | | |
| manual-case-group-walking | Not run | | | | | | | |
| manual-case-group-day-cutoff | Not run | | | | | | | |
| manual-case-manual-choice-recovery | Not run | | | | | | | |
| manual-case-planning-role-isolation | Not run | | | | | | | |
| manual-case-identity-search | Not run | | | | | | | |
| manual-case-identity-choice | Not run | | | | | | | |
| manual-case-metadata-evidence | Not run | | | | | | | |
| manual-case-metadata-stale-link-protected | Not run | | | | | | | |
| manual-case-import-known-new | Not run | | | | | | | |
| manual-case-import-rejection | Not run | | | | | | | |
| manual-case-import-persistence-failure | Not run | | | | | | | |
| manual-case-stable-reference-rename | Not run | | | | | | | |
| manual-case-verified-music-evidence | Not run | | | | | | | |
| manual-startup | Not run | | | | | | | |
| manual-offline | Not run | | | | | | | |
| manual-upgrade | Not run | | | | | | | |

## Owner acceptance

Initial status: Not accepted. Only a valid explicit owner decision for this exact source/APK/report supersedes this default. Record it after required evidence and retests are complete.

## Defects, retests and named deferrals

None recorded. No exception or human execution is inferred.


## Hotfix validation context

TASK-276, TASK-277 and TASK-278 were closed after code review, lower-level regressions and the twelve-case native music-review suite. Their original owner screenshots were not attributed to an exact installed APK. Owner-device retests on this candidate remain Not run; automated control activation is not a physical touch study.

The production APK is unchanged at source ee433906c8018ad8e3a4b63f773f0328ded327ad and SHA256 a7c864618da755114229c2c3f29c90b47fb97b2f4809d4e3c2ccdbdef5b54f55. The signed upgrade uses a separately identified probe from f6b69557c291c78078e68fa5fb996e4839a56938, SHA256 3e5a352fe28eadec4864ebf1b689d86bd762ac759799b2809bfde3bae7978c1e. That probe repairs only the stale expected target schema from12 to13, retaining the published Room12 seed, old-version rejection and all data-preservation assertions. The first failed attempt remains in the evidence archive; the corrected upgrade passes for the same APK bytes.

Evidence: .local/release/upgrade-probe-3.0.1.json and .local/release/upgrade-3.0.1-room13/. Native and JVM records are in .local/music-links-3.0.1-release/.local/testing-evidence/. Initial ordinary JVM runs skipped16 opt-in API cases; subsequent full debug/release runs executed all325 cases each with real local fixtures and zero skips. Creation has16 real SQL/API passes; rating SQL/HTTP contracts pass. Original skipped attempts remain recorded. Scoped native review is a distinct suite from full artifact-level API23/API36 release acceptance.

This report does not authorize publication or close TASK-266. TASK-246 remains an unresolved prerequisite; required human outcomes, broader artifact evidence and exact owner acceptance must remain visible. Release task: TASK-281.


