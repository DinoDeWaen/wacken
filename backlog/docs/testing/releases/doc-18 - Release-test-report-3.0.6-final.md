---
id: doc-18
title: Release test report 3.0.6-final
type: other
created_date: '2026-12-18 19:06'
updated_date: '2026-12-19 08:55'
---
# Release test report — 3.0.6-final

<!-- testing:auto:start -->
## Candidate identity and automated evidence

| Field | Value |
| --- | --- |
| Candidate | 3.0.6-final |
| Source SHA | f1ae2770cbdabe1e843fbf8a3d68470cda465229 |
| APK SHA256 | 7d3f8daf8a160eb9ed65fa0e319c38d3de006ef88b4a911632f6a9591c50080d |
| Package/version | be.wacken.planner / 3.0.6 / code 51 |
| Signer SHA256 | ede2ae97735a305900e87bc0fdc021c03382db4e30435f2349a96a3fdcc7545f |
| Baseline | 3.0.3 / code 48 / b34f2f1fd83b48ad1bc4a87de6243c4dc7c58aefadd41bd8e05d50a9471d342f |
| Installable artifact | [Download candidate](https://github.com/DinoDeWaen/wacken/releases/download/v3.0.6/app-release.apk) — verify digest after download |
| Source binding | Clean build record acecb631-2106-410f-aaee-e0efa2654e92 and matching APK digest |

Only exact-source clean runs count below. Older/mismatched/dirty evidence is excluded.

| Required suite | Outcome | Evidence |
| --- | --- | --- |
| Domain JVM | passed | 5793540b-6e59-4dde-b775-79931c5241dd; 69 observed cases/stages |
| Application JVM | passed | d7f8bcf1-4ee7-4416-b360-9af8a44c0cf2; 204 observed cases/stages |
| Infrastructure JVM / ArchUnit | passed | 12db2208-e905-48f5-b120-fcd5bb6d7333; 34 observed cases/stages |
| Android JVM debug | passed | b6fb9605-e57b-4498-b913-d620fa1e0b8c; 329 observed cases/stages |
| Android JVM release | passed | c40c5a97-e866-47c2-82e6-b4580e887361; 329 observed cases/stages |
| Executable Cucumber | passed | 1b1ced48-3762-4e57-a85f-88e8114905e1; 72 observed cases/stages |
| Festival creation API / SQL | passed | b6bc75da-9a48-49c7-9937-f241a2ea382d; 1 observed cases/stages |
| Rating lifecycle API / SQL | passed | 95939147-8b70-4ce3-a762-e0ec882f1245; 1 observed cases/stages |
| Android native API23 | Missing | No attributable evidence |
| Android native API36 | failed | efd992c6-470a-4eee-8311-b8b70c1ca3ca; 1 observed cases/stages |
| Groma semantic architecture | passed | e1326395-02f0-4bfa-9df2-2c3a7eabb24f; 1 observed cases/stages |
| Domain JaCoCo | passed | 654905be-9685-4a29-9cf0-61e63e38b0e1; 1 observed cases/stages |
| Application JaCoCo | passed | f534017a-3805-4a73-a7d4-fe6de8cfe7e6; 1 observed cases/stages |
| Android lint | passed | b0c2136b-5d4a-49ee-b5ec-10b914caf09a; 1 observed cases/stages |
| Signed upgrade | passed | be47a9df-b32c-4b1e-abdb-2faec94a21f2; 1 observed cases/stages |
| Runner safety controls | passed | 22575473-889b-470c-b23a-3ca83bd4b48c; 1 observed cases/stages |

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
<!-- testing:decision:start -->
{
  "owner": "DinoDeWaen",
  "date": "2026-12-19T08:28:05.655393Z",
  "accepted": true,
  "sourceSha": "f1ae2770cbdabe1e843fbf8a3d68470cda465229",
  "apkSha256": "7d3f8daf8a160eb9ed65fa0e319c38d3de006ef88b4a911632f6a9591c50080d",
  "reportDigest": "e03127817cd67c042289e2cb8f2cb8f8639c34666b3f47a8b0d583ea766f7437",
  "deferrals": [
    {
      "key": "automation:native-api23",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Android 23 compatibility and native behavior have not been verified on this candidate."
    },
    {
      "key": "automation:native-api36",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Signed native API36 run failed on UI flows and desugared helper loading. User-visible regressions may remain."
    },
    {
      "key": "human:manual-case-list-rate",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Saved planning rating appears on the reopened list; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-invalid-rating",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Invalid rating leaves the list unrated; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-archive-start",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Archive returns a read-only start state; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-band-without-time",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for An imported band without a performance remains available for rating; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-detail-unknown-links",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Unknown music metadata does not invent links; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-list-detail-rating",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for List and detail show the same saved planning rating; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-after-isolation",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Recording an after-rating preserves other members and festivals; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-after-reset",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Resetting an after-rating records an explicit new operation; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-after-archive-rejected",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Normal after-rating edits cannot change an archive; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-after-outside-lineup",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A band outside the selected lineup cannot receive an after-rating; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-planning-scope",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Editing festival planning cannot change established or after-ratings; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-archive-failure",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A failed archive transaction cannot claim status-only success; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-archive-absent",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for An archive request without an active festival does not reach persistence; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-creation-name",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A blank festival name cannot reach creation persistence; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-creation-exact-names",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Creation preserves exact distinct names for authoritative identity review; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-creation-conflict",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A server-side active-festival conflict is not shown as success; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-archive-history",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Archived history keeps its context and is read-only by default; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-link-no-match",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Choosing no match keeps the uploaded band separate; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-link-confirmed",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Confirmed linking reuses the selected existing metadata; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-metadata-missing-only",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Catalog enrichment fills missing fields and preserves a nonempty biography; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-csv-invalid",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Invalid CSV review does not silently remove existing data; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-csv-stale",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A changed import baseline requires a fresh review; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-csv-selective",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Accepting an addition preserves a rejected removal and existing metadata; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-separate-values",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Export keeps established, planning and after-ratings separate; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-v3-pending",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Pending proposal remains separate from accepted overall taste; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-v3-kept",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Kept proposal remains separate from accepted overall taste; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-v3-accepted",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Accepted proposal remains separately reported; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-v3-conflict",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Conflicting proposal remains separate from accepted overall taste; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-export-v3-missing",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Missing cached values never become accepted or proposed opinions; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-correction-member",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Another member's archived review cannot be submitted; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-correction-active",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Active festival edits cannot enter archived correction mode; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-api-creation",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Real creation preserves canonical reuse, own seeding, rollback and replay; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-api-rating",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Real archive and corrections preserve the delivered four-five-three lifecycle; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-opinion-archive-matrix",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Archive and explicit decisions produce exact independent values; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-opinion-all-fresh",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Accept all applies both eligible reviewed rows exactly once; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-opinion-once-seed",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for New festival intent uses accepted opinions once; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-opinion-recovery",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Real failures and races preserve deterministic recovery invariants; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-group-preferences",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Exact member preferences determine single-performance selection; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-group-conflicts",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Timed alternatives retain current winners and ties; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-group-walking",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Walking is visible context between consecutive selected acts; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-group-day-cutoff",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Two AM is the festival-day boundary; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-manual-choice-recovery",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Manual alternative survives offline reopen and clear restores generation; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-planning-role-isolation",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Overall and performance edits cannot change a festival schedule; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-identity-search",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Searching candidates never silently changes identity; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-identity-choice",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for An explicit candidate confirms a canonical link without rewriting lineup facts; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-identity-no-match",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for No-match leaves the uploaded identity unresolved; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-metadata-evidence",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Metadata evidence is proposed before explicit acceptance; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-metadata-stale-link-protected",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for An accepted stale metadata proposal cannot overwrite an existing link; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-local-csv-explicit-identity",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Local CSV import requires an explicit match or separate decision; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-import-known-new",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Accepting a new lineup band preserves rejected removal and canonical metadata; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-import-rejection",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Rejected or invalid import rows preserve existing data; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-import-persistence-failure",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A failed import transaction cannot report success; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-stable-reference-rename",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Metadata and festival renaming preserve canonical rating references; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-verified-music-evidence",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Corroborated artist evidence and approval govern missing music links; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-local-csv-canonical-review",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for An explicitly reviewed spelling retains the canonical lineup; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-case-local-csv-case-skip",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for A case-only lineup reimport skips existing bands; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-startup",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Install and open cached application; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-offline",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Offline and recovery; a user-visible regression may remain undetected."
    },
    {
      "key": "human:manual-upgrade",
      "owner": "DinoDeWaen",
      "date": "2026-12-19T08:28:05.655393Z",
      "rationale": "Release owner instructed merge and release after disclosure of these outstanding checks and failures.",
      "risk": "Manual verification remains unrecorded for Supported signed upgrade; a user-visible regression may remain undetected."
    }
  ]
}
<!-- testing:decision:end -->
