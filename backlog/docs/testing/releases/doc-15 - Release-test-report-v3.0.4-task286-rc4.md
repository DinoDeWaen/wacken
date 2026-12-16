---
id: doc-15
title: Release test report v3.0.4-task286-rc4
type: other
created_date: '2026-12-16 06:04'
updated_date: '2026-12-16 06:04'
---
# Release test report — v3.0.4-task286-rc4

<!-- testing:auto:start -->
## Candidate identity and automated evidence

| Field | Value |
| --- | --- |
| Candidate | v3.0.4-task286-rc4 |
| Source SHA | 013f0cbcb207ad190a85e01a83eae404c46f9e76 |
| APK SHA256 | d1e69d875bab6a69a40726e4fef35a2c5fe9ef7d12a51b9b14d763d5578ca689 |
| Package/version | be.wacken.planner / 3.0.4 / code 49 |
| Signer SHA256 | ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f |
| Baseline | 3.0.3 / code 48 / b34f2f1fd83b48ad1bc4a87de6243c4dc7c58aefadd41bd8e05d50a9471d342f |
| Installable artifact | [Download candidate](https://github.com/DinoDeWaen/wacken/releases/download/untagged-311f62120c3b669aa845/app-release-v3.0.4-rc4.apk) — verify digest after download |
| Source binding | Clean build record 00b2d839-d73b-4014-8608-d1e238dd0638 and matching APK digest |

Only exact-source clean runs count below. Older/mismatched/dirty evidence is excluded.

| Required suite | Outcome | Evidence |
| --- | --- | --- |
| Domain JVM | passed | be09b76b-0dd8-4111-868d-db65259642dc; 69 observed cases/stages |
| Application JVM | passed | 7bcb6149-f960-43dc-9a85-5544c31bb8d8; 204 observed cases/stages |
| Infrastructure JVM / ArchUnit | passed | 0b7c3ec5-65d6-4d52-b4d6-9453df506af1; 33 observed cases/stages |
| Android JVM debug | skipped | b82de741-c42a-4c53-95b7-83e78286d3ea; 326 observed cases/stages |
| Android JVM release | skipped | f008e55f-b7be-41e2-9fe3-a8c094dae902; 326 observed cases/stages |
| Executable Cucumber | passed | b6f33375-5159-4aef-9113-348540360430; 72 observed cases/stages |
| Festival creation API / SQL | passed | ae657633-287f-444f-b286-ea0e5cccada9; 1 observed cases/stages |
| Rating lifecycle API / SQL | passed | 31aee924-0ea6-4dde-821b-e7822dc349c1; 1 observed cases/stages |
| Android native API23 | passed | 901aa7ff-4218-4541-9f3b-1872c257b015; 135 observed cases/stages |
| Android native API36 | passed | bd442333-62c2-4691-b082-2347a4f91be6; 135 observed cases/stages |
| Groma semantic architecture | passed | 6c5194a6-98c1-4150-b8a1-ab7cd3c7751a; 1 observed cases/stages |
| Domain JaCoCo | passed | b4f7e665-babe-45f0-a1e8-8c76fe2e6321; 1 observed cases/stages |
| Application JaCoCo | passed | bb72d278-bb17-475e-97a5-1e61d37f4b0c; 1 observed cases/stages |
| Android lint | passed | c7dd38eb-27b3-4270-a1e5-e97dcb0bb816; 1 observed cases/stages |
| Signed upgrade | Missing | No attributable evidence |
| Runner safety controls | passed | dc32d0d8-ebc6-4469-aeb8-ab032e7b4508; 1 observed cases/stages |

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

### manual-case-export-v3-pending — Pending proposal remains separate from accepted overall taste

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Pending proposal remains separate from accepted overall taste
- Expected: Schema 3 keeps pending proposal facts separate from accepted ratings and preserves lifecycle schema 2.

### manual-case-export-v3-kept — Kept proposal remains separate from accepted overall taste

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Kept proposal remains separate from accepted overall taste
- Expected: Schema 3 reports a kept proposal separately from accepted overall taste.

### manual-case-export-v3-accepted — Accepted proposal remains separately reported

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Accepted proposal remains separately reported
- Expected: Schema 3 reports the proposal outcome separately from the accepted opinion.

### manual-case-export-v3-conflict — Conflicting proposal remains separate from accepted overall taste

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Conflicting proposal remains separate from accepted overall taste
- Expected: Schema 3 reports conflict and accepted opinion as distinct facts.

### manual-case-export-v3-missing — Missing cached values never become accepted or proposed opinions

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Missing cached values never become accepted or proposed opinions
- Expected: Missing values remain blank and lifecycle schema 2 keeps its exact contract.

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

### manual-case-identity-choice — An explicit candidate confirms a canonical link without rewriting lineup facts

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An explicit candidate confirms a canonical link without rewriting lineup facts
- Expected: The confirmed canonical target is recorded while the uploaded lineup and opinions remain unchanged.

### manual-case-identity-no-match — No-match leaves the uploaded identity unresolved

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: No-match leaves the uploaded identity unresolved
- Expected: No confirmed link is stored and uploaded lineup identity and retained opinions stay unchanged.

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

### manual-case-local-csv-explicit-identity — Local CSV import requires an explicit match or separate decision

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: Local CSV import requires an explicit match or separate decision
- Expected: Unresolved suggestions block writes; explicit match reuses the canonical identity and explicit separate creates a distinct lineup identity while preserving metadata and opinions.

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

### manual-case-local-csv-canonical-review — An explicitly reviewed spelling retains the canonical lineup

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: An explicitly reviewed spelling retains the canonical lineup
- Expected: Internal-spacing and confirmed-alias suggestions require explicit selection; the resolved unchanged lineup causes no persistence writes.

### manual-case-local-csv-case-skip — A case-only lineup reimport skips existing bands

- Preconditions: Isolated test installation, selected fixture festival/member; no production destructive actions
- Environment: Supported Android API23/API36; both appearances; include relevant large-font checks
- Steps: A case-only lineup reimport skips existing bands
- Expected: A unique case-insensitive canonical match with a different CSV ID needs no identity choices, no changes and no writes.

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
| manual-case-export-v3-pending | Not run | | | | | | | |
| manual-case-export-v3-kept | Not run | | | | | | | |
| manual-case-export-v3-accepted | Not run | | | | | | | |
| manual-case-export-v3-conflict | Not run | | | | | | | |
| manual-case-export-v3-missing | Not run | | | | | | | |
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
| manual-case-identity-no-match | Not run | | | | | | | |
| manual-case-metadata-evidence | Not run | | | | | | | |
| manual-case-metadata-stale-link-protected | Not run | | | | | | | |
| manual-case-local-csv-explicit-identity | Not run | | | | | | | |
| manual-case-import-known-new | Not run | | | | | | | |
| manual-case-import-rejection | Not run | | | | | | | |
| manual-case-import-persistence-failure | Not run | | | | | | | |
| manual-case-stable-reference-rename | Not run | | | | | | | |
| manual-case-verified-music-evidence | Not run | | | | | | | |
| manual-case-local-csv-canonical-review | Not run | | | | | | | |
| manual-case-local-csv-case-skip | Not run | | | | | | | |
| manual-startup | Not run | | | | | | | |
| manual-offline | Not run | | | | | | | |
| manual-upgrade | Not run | | | | | | | |

## Owner acceptance

Initial status: Not accepted. Only a valid explicit owner decision for this exact source/APK/report supersedes this default. Record it after required evidence and retests are complete.

## Defects, retests and named deferrals

None recorded. No exception or human execution is inferred.
