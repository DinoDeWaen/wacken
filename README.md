# Wacken Planner 2026

## Accepted domain and rating direction

TASK-248 starts the **Domain clarity, rating review and release quality**
milestone. Its [decision package](backlog/docs/domain-rating-ownership-proposal.md)
and [accepted ADR0027](backlog/decisions/0027-rating-language-and-context-ownership.md)
separate overall band opinion, festival intent and performance assessment, with
logical ownership inside the existing application. The proposal initializes
missing opinions on archive and offers review of differing existing opinions.
It also describes direct opinion editing, bulk review, ordering and corrections.
The owner approved the concrete standard implementation on5 December2026 in
[doc-2](<backlog/docs/doc-2 - Approved-remaining-domain-milestone-implementation.md>).
Direct editing, reviewed archive differences and durable bulk review are
implemented on this isolated branch with staged Flyway019–021 and Room12→13.
The [current rating requirements](<backlog/docs/doc-3 - Current-rating-requirements-and-release-boundary.md>)
supersede the named legacy promotion rules; earlier release descriptions remain
historical context. Shared deployment, signed-candidate rehearsal and owner
release acceptance remain separate from implementation approval.

## Approved testing dashboard direction

The [testing dashboard proposal](backlog/docs/testing-dashboard-proposal.md)
records TASK-249's approved Allure HTML reports, Backlog acceptance-coverage
entry page and release-candidate test documents. The owner approved the standard
option in [ADR0025](backlog/decisions/0025-allure-testing-dashboard-and-release-documents.md).
The catalog/acceptance HTML, Allure execution/history views and candidate-report
document generator are implemented. Manual review remains explicit.
Existing build and release instructions below remain the current workflow.

TASK-261 adds the [portable evidence collector](testing/README.md):
`python3 scripts/testing.py run --suite domain --format junit --report 'domain/build/test-results/test/*.xml' -- ./gradlew :domain:test --rerun-tasks`.
It retains exact-source attempts and redacted logs locally or in CI artifacts;
`python3 scripts/testing.py index --output build/testing-evidence-index.json`
exposes missing suites and stale evidence. It never infers owner acceptance.

Install reporting tools with `npm ci --prefix tools/testing --ignore-scripts`.
Generate HTML with `python3 scripts/testing.py dashboard --allure`, then run
`python3 -m http.server 8765 --bind 127.0.0.1 --directory build/testing-dashboard`
and open `http://127.0.0.1:8765`. It snapshots Backlog criteria, exposes mapping
gaps and source changes, and supplies searchable cases with steps/source text.
Open Allure from Automation or an individual retained attempt for sanitized logs
and measured values where available. CI retains a downloadable `testing-dashboard`
artifact. The [guide](testing/README.md) records refresh, history limits and
bundled-browser dependency restrictions.

The **All tests & levels** view inventories source test/check definitions and
retained execution observations separately. Search or filter by level, linked
feature, mapping state and result; expand **Feature × test level** for the matrix.
Each row links its source, boundary rationale, Backlog feature references and
exact/variant evidence. Allure also labels test level, feature and mapping scope.
The reviewed [mapping manifest](testing/test-map.json) separates unit,
application-component, real adapter/system, native-device, static source/XML,
architecture and tooling checks. Changed/new/unmapped sources require review;
source associations and suite-only evidence do not imply complete feature acceptance.
See the [inventory guide](testing/README.md#test-level-and-feature-inventory).

The [release test report template](<backlog/docs/testing/templates/doc-1 - Release-candidate-test-report-template.md>)
is visible in Backlog Documents. The [candidate command](testing/README.md)
creates a distinct report only from a verified signed APK and clean build record,
preserving human notes on refresh. No real candidate has been designated here.
The guide also covers explicit `manual` results, `defect --dry-run`/creation and
fresh-candidate retests. Original failures remain visible; defect closure and
owner acceptance require explicit review.
Before future tagging/publication, `readiness --candidate ID` must pass alongside
the existing release checks. The [guide](testing/README.md#publication-readiness-and-owner-decision)
explains exact-artifact checks, named risk deferrals and `review` for an explicit
owner decision. The real candidate rehearsal and unfinished milestone product
prerequisites remain pending; the tooling does not publish releases.

TASK-257 adds executable Cucumber-JVM7.20.1 on JUnit Platform1.11.4:
`./gradlew :application:qaTest` executes 67 application-component cases
(the delivered workflows, five schema3 cached-export cases 17 group-planning and19 reviewed identity/import examples) once and writes HTML/JSON/JUnit plus source metadata under
`application/build/reports/cucumber/`. Use JDK21. CI retains these reports.
`python3 scripts/tests/test_bdd_runner.py` checks intentional undefined, pending,
failed and empty selections and then restores the passing ordinary report.
Use `-PqaTags=@case-list-rate` for a focused case; `@control` and `@system-api`
cases are excluded by default. `-PqaTags=@system-api` runs 23 real
PostgreSQL/PostgREST examples with Docker (the two original contracts and 21
revised opinion lifecycle examples); CI selects these in its
existing API gates, preserving every SQL/HTTP assertion. Each script runs once
per Cucumber JVM and produces fresh observations. `-PqaTags=@rating-model2`
selects the revised independent3/5/4, explicit Accept/Keep/Accept-all,
once-only accepted seeding, rollback, replay, member and concurrent-edit cases.
`-PqaTags=@planning-bdd` selects exact member preferences, timed alternatives
and ties, walking defaults/imported distance, the two-AM boundary, offline
manual-map reopen/clear with foreign-festival rejection, and independence from
overall/performance changes. It characterizes the existing scheduler: a highest
intent of3 is OPTIONAL even for one performance. `-PqaTags=@identity-import-bdd` selects candidate ambiguity/no-match, explicit
linking, sourced metadata acceptance/cancel, missing-only updates, verified
artist evidence versus name-only/ambiguous evidence, cancelled discovery,
selective/rejected CSV rows, transaction failure and stable-reference rename.
Provider facts are controlled fixtures; actual external retrieval and Android
persistence have separate evidence. `-PqaTags=@case-api-creation` retains
real canonical/new/explicit-alias creation and the Summer Breeze63-band gate.
Policy and recovery coverage stays in JVM/API tests; emulator coverage is
limited to focused Room migration/transaction and native interaction smokes,
with human candidate acceptance recorded separately. Add Gherkin under `application/src/qaTest/resources/features`, step
definitions beside `BusinessSteps` and a stable case/criterion mapping in
[`testing/catalog.json`](testing/catalog.json). The
[historical reconciliation](backlog/docs/bdd-evidence-reconciliation.md) exposes
16 historical tasks with their added BDD, superseded expectations and remaining
native/UI evidence limits. These cases do not establish comprehensive business
coverage. Future domain-dependent BDD tasks and final candidate rehearsal now
belong to the domain/release-quality milestone.

## Release 3.0 paired appearance

3.0 implements the user-approved Ironline dark / Field Notes light design across
the native app. See [release notes and installation guidance](releases/v3.0.md).
The [native design contract](backlog/docs/release-3.0-design-contract.md) defines
its tokens, navigation, screen/dialog coverage and state retention while preserving
ADR0016. [Native validation](backlog/docs/release-3.0-native-validation-2026-10-23.md)
records actual Android evidence and remaining physical/human-feedback limits.
TASK-213 binds the final signed artifact, source tag, CI and supported upgrade.

The [paired HTML flow](design/release-2.34/themes.html) records the approved design
proposal; the [five-style study](design/release-2.34/README.md) is historical research.
Its simulated data and earlier audit findings are not current app behavior. User
prototype approval and native automation/image review are distinct evidence.

The approved [shared appearance controller (ADR0024)](backlog/decisions/0024-shared-native-appearance-controller.md)
keeps Android Views and existing application/domain boundaries. Settings →
Appearance offers System, Ironline dark and Field Notes light. Missing/invalid
preferences default to System, including updates from 2.35.1; System follows device
appearance. Explicit choices persist locally. The header action selects the
opposite explicit mode; return to System through Settings. Semantic bindings update
views/panels/system bars without replaying business writes. Screens own retained
context and recovery; login passwords stay in memory across configuration changes.

Focused checks: `./gradlew :app:testDebugUnitTest --tests '*AppearancePreferenceTest'`
and, on an isolated booted emulator,
`sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.AppearanceAndroidTest,be.wacken.planner.CriticalFlowsAndroidTest`.
Use the full native suite and TASK-212 matrix before release.

TASK-206 adds the shared, always-labeled **Bands · Schedule · Settings** bar to
the three primary destinations. The selected destination is visible and exposed
to accessibility services; selecting it again is a no-op. Existing Activities
are brought forward to retain context. Detail/review Back returns to the caller,
and Back to bands selects Bands even when opened through another destination.
Sync/close and festival management remain reachable. Stable content/list IDs
support Android hierarchy restoration; tests include real launcher return,
Settings recreation and original-band-row return while offline.

TASK-207 replaces the development lineup’s compressed table with wrapping band
names, explicit planning-rating meaning and actual stage/date/time context.
Search matches names without changing canonical identity; All bands/Unrated
filters preserve the existing alphabetic order and festival/member scope.
Query/filter and the selected row survive detail return and recreation, while
appearance changes retain the same views. Overview controls scroll with the
list at large fonts. Stored music links open their existing targets; missing
links are explained without fabricated actions. Empty search offers Clear search
and filters; a failed refresh retains cached work and offers Retry sync.

TASK-208 adds native rating-choice buttons with scoped value/meaning and selected
state, keyboard focus outlines and 48dp targets. Large fonts stack the choices.
Active detail puts selected-festival planning first; **After the show** expands
the independent post-show editor and retains its expansion across recreation.
Clear actions keep0 explicitly Unrated. Established/source/history context and
read-only group planning remain separate. Archived controls reject accessibility
clicks and show read-only context. Canonical-band music discovery remains available
without a festival; it is absent in captured archived context. Shared theme
changes preserve state and never replay rating events.
Native actions/geometry are automated checks. The integrated evidence below
distinguishes actual TalkBack automation and image inspection from human/physical review.

The approved TASK253 implementation adds **Settings → Band opinions** for own
overall taste (1–5), independently of any selected festival. Refresh first to
cache verified canonical bands, select a band and choose its overall rating.
Accepted value/source and pending local work remain separate. Use **Sync pending
opinions** to confirm edits; interruption retains immutable requests for retry.
Conflicts require a fresh read and an explicit choice between server state and
the retained local rating. Viewing, theme changes and recreation send no edits.
Intent and performance quality remain unchanged; later festival creation seeds
intent once from accepted overall opinions. Room12→13 preserves existing rows
and provenance without destructive fallback. New opinion writes and updated
archive/correction actions require the complete Flyway019–021 model2 backend;
unsupported backends receive update guidance rather than a legacy mutation.
After archive, **Review overall opinions** separates the current accepted value
from proposed overall/performance quality and source festival. **Accept**, **Keep**
and **Accept all reviewed** retain exact choices before sending. Accept all uses
only that reviewed snapshot, in batches of at most200; later arrivals wait for
the next review. Per-row conflicts retain newer opinions. Interruption preserves
original choices and confirmed outcomes; **Retry retained review** sends only
unconfirmed batches. Refresh, Back, theme changes and recreation send no decisions.
Close outcomes explicitly after current-state refresh and local reconciliation.
Settings and Band opinions also open the review list. This is implementation
evidence, not shared deployment or release-candidate acceptance.

Opinion editing/review rules, immutable payloads, recovery, member scope and view
state are tested on the JVM. Native review checks are limited to one real Room
adapter smoke and one offline real-view smoke; policy combinations do not require
an emulator.

**Ratings with proposals CSV (v3)** exports the signed-in member's cached facts
without refreshing the network. The existing legacy CSV and lifecycle v2 remain
separate actions with their original headers. Version3 keeps v2's22 columns in
order and appends `canonical_band_id,source_kind,opinion_revision,assessment_revision,proposal_id,proposed_rating,proposal_status,sync_status`.
`OVERALL_BAND` holds accepted taste; `FESTIVAL_INTENT` and
`PERFORMANCE_ASSESSMENT` retain their festival values. `PROPOSED_OPINION` uses
`proposed_rating` with an explicit pending/accepted/kept/conflict outcome and a
blank `rating`; `OPINION_EVENT` carries a direct action and its sync status.
Pending or unconfirmed direct actions remain separate from accepted opinions.
Original performance history/correction audit stays dated independently.
Known canonical IDs and typed provenance survive; unknown or ambiguous IDs,
inapplicable fields and unknown dates stay blank. Direct sources have no
invented festival/event identity. `CACHED` identifies a retained accepted
snapshot; `AWAITING_REFRESH` exposes a known newer confirmation for that exact
canonical band. Retained review contexts/outcomes remain attributable by operation.
Band/detail/archive text explains overall taste, desire to attend and performance
quality; performance labels do not reuse planning Veto/Must-see semantics.

```bash
./gradlew :application:test :app:testDebugUnitTest
# When Room/native presentation wiring changes:
sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.OpinionReviewRoomAndroidTest,be.wacken.planner.OpinionReviewAndroidSmokeTest
bash scripts/verify-rating-state.sh
```

TASK-209 makes schedule day/threshold selectors native and labeled, with48dp
controls and retained filters, calendar position and decision context across
appearance changes, empty results and recreation. Both palettes show readable
stage/time/rating/scratch/lock/walking meaning; the timeline keeps its essential
horizontal scroll and scales with text. The wrapping decision dialog preserves
the actual chosen act, alternatives and explicit group-lock actions. Personal
ratings, generated ties, cutoff and walking rules are unchanged. Native89-test
coverage includes200% decision actions and restored filters/viewport; integrated
evidence and physical/human review limits are recorded in TASK-212.

TASK-210 groups festival administration in Settings with adjacent band-link and
music-discovery actions. Review screens use readable wrapping text,48dp native
choices and paired focus/tint styling. Music evidence exposes real source URLs;
edited terms immediately clear stale approval controls. Own-catalog linking
retains edited search and match choices across recreation. Metadata review retains
its search/result/checked proposals across recreation and offers cancellation and
retry without applying proposals. Explicit approval and existing missing-field,
identity and no-overwrite rules remain authoritative.

TASK-211 makes sign-in/import and archived lists readable at large fonts, with
wrapping native confirmation actions in both appearances. Sign-in retains one
active request and a memory-only password draft. Rename retains its captured
festival/name draft; CSV selection and local review retain their existing memory
state, with explicit reselection after process loss. Archive now confirms the
festival and group-wide scope before the existing atomic save. Interrupted
requests/correction reviews show check-current-state recovery and never resubmit
on restoration. Archived rows remain read-only with full planning/performance
facts and stored music actions. Local/pending/acknowledged/error feedback uses
words and live announcements; native dialogs dismiss with their Activity.

## Native accessibility evidence for 3.0

The [native validation record](backlog/docs/release-3.0-native-validation-2026-10-23.md)
and [44 actual Android captures with hashes](design/release-3.0/native/evidence.json)
cover both appearances at 200% text, normal 411dp and narrow 320×480dp layouts.
On Android 15+, shared content insets keep controls outside system bars, cutouts
and the keyboard; the exposed background follows the selected palette. Below
360dp with fontScale 1.5+, the three primary destinations stack vertically to
keep their labels intact.

With only an owned disposable emulator connected, run:

```sh
python3 scripts/verify-android-accessibility.py emulator-5554 /tmp/wacken-native-normal --talkback
python3 scripts/verify-android-accessibility.py emulator-5554 /tmp/wacken-native-narrow --talkback --narrow
./gradlew :app:testDebugUnitTest --tests '*AppearanceContrastTest'
env 'ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.initialAppearance=dark' sh scripts/verify-android-smoke.sh emulator-5554 all
env 'ORG_GRADLE_PROJECT_android.testInstrumentationRunnerArguments.initialAppearance=light' sh scripts/verify-android-smoke.sh emulator-5554 all
```

Use a new report directory each time. The optional real-service audit needs
installed TalkBack on API 24+; ordinary native tests support API 23. The wrapper
restores display size/density and accessibility-service settings even on failure,
checks the actual foreground app before capture, and records device/source/APK
identifiers. It can decline the observed Accessibility Suite notification prompt
on the owned emulator. It does not operate a physical phone. Read the report for
human spoken-feedback, Switch Access, outdoor, glove and one-handed limitations;
automated accessibility focus is not a human usability study.

## Context
- Android app for Wacken Open Air 2026 helping friends rate bands and build a shared, conflict-aware schedule.
- Respects shared ratings, veto rules, overlapping performances, walking-time context, and manual group choices when proposing timelines.

## Basic Functionality (MVP 1)

> Release 2.34 architecture: [ADR-0016](backlog/decisions/0016-band-catalog-and-archive-promoted-personal-ratings.md)
> defines one canonical band catalog, personal established band ratings and separate
> festival planning/after-ratings. Creation copies band ratings once; archive promotes
> nonempty after-ratings atomically. Missing values retain prior band ratings; older
> corrections cannot overwrite newer sources. TASK-216–220 and the aligned
> stories implement and validate this model, including reviewed aliases/local CSV,
> audited archived corrections, contextual detail and lifecycle export. Signed
> GitHub APK distribution remains the selected release channel; native paired
> appearance changes remain in 3.0.

- Import festival data (bands, stages, performances, distances, food) from validated CSV files by selecting files in the Android import screen.
- Show locally cached lineup, planning ratings, real post-show ratings, schedule data, and manual schedule locks first, while Supabase sync refreshes Room in the background.
- List bands in a compact dark table with Band, Rating, Stage, Date, and Time columns.
- Hide generic Metal Battle placeholder acts from rating lists and rating allocation counts while preserving imported master data.
- Show compact read-only per-person star details on band detail and schedule decision detail screens when group ratings are available.
- Let users rate bands on a 1-5 scale (1 = veto, 5 = must-see), with 0 reserved for unrated bands/no filled stars, and clear a previous rating back to unrated.
- Let users record a separate real post-show rating on band detail after seeing a band, with its own 1-5 scale and reset-to-unrated behavior; real ratings are local/offline-first and do not affect group schedule decisions.
- Store every real post-show rating as personal band rating history with festival and created-date context, sync that history to Supabase, and show it on band detail and archived festival history screens.
- Delete an active or archived festival after confirmation, including its lineup, planning ratings, performances, and schedule decisions; preserve central bands and personal rating history.
- Export all locally cached band rating data from Settings as a CSV file for Android share/save targets, including planning ratings, real post-show ratings, cached group member ratings, and schedule metadata where known.
- Start on the active festival band list, with `Wacken Open Air 2026` seeded as the default active festival. **Archive** first syncs pending work, then commits archive status and each current member's final nonempty after-ratings to their established band ratings together. Planning ratings stay unchanged; missing/reset after-ratings retain established opinions. Only confirmed success moves to the archive list and add-festival entry point. Recovered legacy after-ratings must be reviewed on band detail before archive. Offline or conflicting work stays cached with an error and recovery guidance.
- Add the next festival from a band CSV after the active festival is archived; the festival name starts empty and must be filled in explicitly. Exact band-name matches reuse existing band records and new names create catalog records without invented metadata or links. The atomic creation transaction copies each current member's established band rating into their own planning rating once; missing opinions stay unrated and festival after-ratings start empty. Later edits and retries preserve the snapshot. The response contains only the creator's planning values, while shared planning sync supplies the existing group schedule view.
- Save rating and manual schedule-lock changes locally immediately, queue them as pending offline operations, and sync them with Supabase in the background on start/reactivation, on manual sync, or before close.
- Open known YouTube and Spotify links from overview rows and band detail screens. If no channel or artist link is stored, leave the action empty; importing a band does not invent a music link.
- Find missing music links from Settings → Admin → Find music links for the active festival, or Band Links → Find music links for one band. Review identity evidence and explicitly approve verified profiles; edited search terms never rename the band.
- Show readable imported English band biography/explanation and available band image metadata on the detail screen when source data provides it, without leaking raw HTML tags.
- Return from band detail to the same overview band row after refresh so users can continue rating without losing their place.
- Sign in with Supabase Auth so ratings can be associated with a user and the shared Wacken planning group.
- Keep the band overview focused with compact settings, schedule, and sync-exit icon actions; settings contains group invite, lineup import, active-festival rename, reviewed imported-band linking, reviewed metadata search/enrichment, rating export, and manual Supabase sync.

Imported-band approval runs off the UI thread and reports progress and recovery
feedback. Each approved match uses an authenticated atomic per-band server
operation with an immutable acknowledgement and exact-payload replay. Room
retains the request for retry and updates its lineup only after acknowledgement.
Confirmed links remain visible on canonical band detail and leave the unresolved
review; failures and conflicts remain reviewable. The operation preserves
canonical metadata and personal history, and reports a conflict rather than
merging when source-scoped festival ratings or schedule data need review. See
the [atomic linking ADR](backlog/decisions/0031-atomic-imported-band-link-confirmation.md)
and [linking safety proposal](backlog/docs/release-3.1-linking-safety-proposal.md).
- Share plain-text invite instructions for the single shared `Sofie and Dino` planning group through Android's share sheet.
- Generate and view an MVP2 day-filtered calendar schedule with fixed stage labels on the left and horizontally scrollable time columns across the top, using shared ratings, middle-30-minute conflict rules, optional decisions, winner stars, and lost-alternative stars; the view can locally hide barred overlapping acts or acts at/below a selected star threshold; tapping a performance block opens the chosen act and alternatives, and alternatives can be selected as Supabase-synced locked group winners.

## Architecture

The versioned [Groma map](groma/project.md) preserves source ownership, stable
element IDs, groups, descriptions, authored relationships and scenario flows.
The [20 October audit](backlog/docs/groma-audit-2026-10-20.md) records its known
gaps: no container records, 72 disconnected records and 99 duplicate candidate
groups. TASK-226 preserves that baseline; TASK-227–233 repair and validate it.
Preservation does not establish architecture completeness.

Use the repository-pinned **Groma 0.7.2 container-curation patch**, with
**@groma/scanner-java@0.2.2** pinned in [`groma/config.json`](groma/config.json).
Automatic updates are disabled. Provide Bun **1.4.3** on PATH (or set BUN to its
absolute executable path), then build the tool from the exact upstream commit
and checked patch. This leaves global/npm installations unchanged:

```bash
sh scripts/setup-groma.sh
sh scripts/groma.sh --version
sh scripts/groma.sh scanner list
sh scripts/groma.sh view --plain
sh scripts/groma.sh scan
sh scripts/groma.sh lint --max-count 200
```

The launcher verifies the [tool pin](tools/groma/pin.json), patch checksum and
locally built executable digest. Rebuild if the cache is missing or the pin
changes. See [ADR 0021](backlog/decisions/0021-pinned-groma-container-curation-fix.md)
for the approved change, test evidence and maintenance limits. The binary still
reports its upstream version; its recorded digest identifies the patched build.

Scanning refreshes Java evidence and ownership; curation interprets the evidence
and authors responsibilities and collaborations through the Groma CLI. A scan
does not finish the map. The scanner covers main Java sources only, excluding
`InMemory*Repository.java`; it does not establish SQL/RLS/RPC behavior, Android
resources/manifest wiring, Gradle deployment or verification scripts. Its
unresolved framework/cross-module symbols are analysis limitations, not compiler
results. Groma lint reports review candidates and exits 1 when candidates remain;
its group counts and ordering change as code changes. The [helper dispositions](backlog/docs/groma-helper-dispositions-2026-10-21.md)
classify all 99 original audit groups, including intentional repetition and work
owned by existing 3.0 tasks. This is separate from Android lint and the application
test suite.

The [scanner confidence report](backlog/docs/groma-scanner-confidence-2026-10-21.md)
reproduces ordinary calls, deferred callbacks, cross-module and Room/generated
limitations. Scanner readiness is separate from Gradle compilation; running a
build does not load its dependencies or generated sources into this scanner.
Grouped diagnostic lines can show representative per-input counts, rather than
repository totals. Use source evidence and the relevant native/backend checks
before authoring runtime relationships or treating an absent edge as unused code.

For a clean checkout of the historical TASK-226 baseline commit, use its pinned
unmodified Groma 0.6.6 and verify all 126 stored files
before and after two scans using the [SHA-256 inventory](backlog/docs/groma-baseline-2026-10-20.sha256):

```bash
shasum -a 256 -c backlog/docs/groma-baseline-2026-10-20.sha256
groma scan
shasum -a 256 -c backlog/docs/groma-baseline-2026-10-20.sha256
groma scan
shasum -a 256 -c backlog/docs/groma-baseline-2026-10-20.sha256
git status --short -- groma
```

Every checksum must pass and scans must add no files. Missing records fail this
verification. The inventory characterizes the historical baseline byte for byte;
later intentional curation requires reviewing its differences, not restoring old
hashes over new meaning. See [baseline verification evidence](backlog/docs/groma-baseline-verification-2026-10-20.md).

- Clean Architecture with DDD boundaries: domain, application, infrastructure, and Android UI modules.
- Business rules live in the domain; application orchestrates use cases; infrastructure provides adapters (e.g., CSV, persistence); Android module handles presentation only.
- Dependencies point inward only; UI never contains business logic.
- ADR: [`0001-initial-android-clean-architecture-scaffold.md`](backlog/decisions/0001-initial-android-clean-architecture-scaffold.md).
- ADR: [`0003-github-actions-ci-and-apk-artifact.md`](backlog/decisions/0003-github-actions-ci-and-apk-artifact.md).
- ADR: [`0005-food-and-stage-repository-ports-for-csv-import.md`](backlog/decisions/0005-food-and-stage-repository-ports-for-csv-import.md).
- ADR: [`0006-mvp-file-backed-local-persistence.md`](backlog/decisions/0006-mvp-file-backed-local-persistence.md) (superseded).
- ADR: [`0007-room-local-cache-with-tsv-backend-source.md`](backlog/decisions/0007-room-local-cache-with-tsv-backend-source.md).
- ADR: [`0008-supabase-postgres-flyway-migrations.md`](backlog/decisions/0008-supabase-postgres-flyway-migrations.md).
- ADR: [`0009-supabase-group-schedule-winner-locks.md`](backlog/decisions/0009-supabase-group-schedule-winner-locks.md).
- ADR: [`0010-offline-first-sync-boundary.md`](backlog/decisions/0010-offline-first-sync-boundary.md).
- ADR: [`0020-bounded-supabase-adapter-transport.md`](backlog/decisions/0020-bounded-supabase-adapter-transport.md) defines bounded rating/history/planning/schedule HTTP mechanics while preserving auth and pending-write ownership.
- ADR: [`0013-festival-deletion-and-schedule-ownership.md`](backlog/decisions/0013-festival-deletion-and-schedule-ownership.md).
- ADR: [`0011-post-wacken-festival-rating-model.md`](backlog/decisions/0011-post-wacken-festival-rating-model.md) defines the accepted post-MVP3 festival archive, reusable band, planning rating, and personal rating history direction.
- ADR: [`0012-reviewed-band-metadata-search-framework.md`](backlog/decisions/0012-reviewed-band-metadata-search-framework.md) defines the reviewed metadata proposal boundary for own-catalog and external provider enrichment.
- CSV schemas: [`festival-data-csv-schemas.md`](backlog/docs/festival-data-csv-schemas.md).
- Visual design system: [`visual-design-system.md`](backlog/docs/visual-design-system.md).
- Atomic festival creation: [`0014-atomic-festival-creation.md`](backlog/decisions/0014-atomic-festival-creation.md).
- Archived correction/audit: [`0017-audited-archived-rating-corrections.md`](backlog/decisions/0017-audited-archived-rating-corrections.md).
- Reviewed aliases/creation: [`0018-reviewed-canonical-band-aliases.md`](backlog/decisions/0018-reviewed-canonical-band-aliases.md).
- Atomic imported-band link confirmation: [`0031-atomic-imported-band-link-confirmation.md`](backlog/decisions/0031-atomic-imported-band-link-confirmation.md).
- Local CSV review: [`0019-reviewed-local-festival-csv-import.md`](backlog/decisions/0019-reviewed-local-festival-csv-import.md).
- Release process: [`release-process.md`](backlog/docs/release-process.md).

- MVP 1 UAT checklist and sample import files: [`mvp1-android-uat-checklist.md`](backlog/docs/mvp1-android-uat-checklist.md), [`samples/mvp1`](samples/mvp1).
- MVP 2 UAT checklist: [`mvp2-android-uat-checklist.md`](backlog/docs/mvp2-android-uat-checklist.md).
- V2.31 UAT overview: [`v2.31-user-acceptance-test-overview.md`](backlog/docs/v2.31-user-acceptance-test-overview.md).
- V3.0 paired appearance, readable navigation and retained native flows: [`releases/v3.0.md`](releases/v3.0.md).
- V2.35.1 patch including ArchUnit JVM boundary checks: [`releases/v2.35.1.md`](releases/v2.35.1.md).
- 3.0.7 archived festival sync recovery: [`releases/v3.0.7.md`](releases/v3.0.7.md).
- 3.0.6 reviewed shared CSV import: [official release](https://github.com/DinoDeWaen/wacken/releases/tag/v3.0.6), [`releases/v3.0.6.md`](releases/v3.0.6.md).
- 3.0.4 compact CSV import ([signed draft](https://github.com/DinoDeWaen/wacken/releases/tag/untagged-3d65234235c69ad7d28c); readiness blocked, unpublished): [`releases/v3.0.4.md`](releases/v3.0.4.md).
- 3.0.1 music-link review hotfix (prepared candidate): [`releases/v3.0.1.md`](releases/v3.0.1.md).
- 3.0.3 automatic case-insensitive CSV reuse (unpublished draft): [`releases/v3.0.3.md`](releases/v3.0.3.md).
- 3.0.2 canonical CSV identity fix (unpublished draft): [`releases/v3.0.2.md`](releases/v3.0.2.md).
- V2.35 reliability and reviewed architecture maintenance: [`releases/v2.35.md`](releases/v2.35.md).
- V2.34 canonical ratings, verified music links and reviewed festival imports: [`releases/v2.34.md`](releases/v2.34.md).
- V2.33.5 missing music links hotfix: [`releases/v2.33.5.md`](releases/v2.33.5.md).
- V2.33.4 festival creation hotfix: [`releases/v2.33.4.md`](releases/v2.33.4.md).
- V2.33.3 hotfix notes: [`releases/v2.33.3.md`](releases/v2.33.3.md).
- V2.33.2 hotfix notes: [`releases/v2.33.2.md`](releases/v2.33.2.md).
- V2.33.1 hotfix notes: [`releases/v2.33.1.md`](releases/v2.33.1.md).
- V2.33 release notes: [`releases/v2.33.md`](releases/v2.33.md).
- V2.32 release notes: [`releases/v2.32.md`](releases/v2.32.md).
- V2.31 release notes: [`releases/v2.31.md`](releases/v2.31.md).
- V2.30 release notes: [`releases/v2.30.md`](releases/v2.30.md).
- V2.29 release notes: [`releases/v2.29.md`](releases/v2.29.md).
- V2.28 release notes: [`releases/v2.28.md`](releases/v2.28.md).
- V2.27 release notes: [`releases/v2.27.md`](releases/v2.27.md).
- V2.26 release notes: [`releases/v2.26.md`](releases/v2.26.md).
- V2.25 release notes: [`releases/v2.25.md`](releases/v2.25.md).
- V2.24 release notes: [`releases/v2.24.md`](releases/v2.24.md).
- V2.23 release notes: [`releases/v2.23.md`](releases/v2.23.md).
- V2.22 release notes: [`releases/v2.22.md`](releases/v2.22.md).
- V2.21 release notes: [`releases/v2.21.md`](releases/v2.21.md).
- V2.20 release notes: [`releases/v2.20.md`](releases/v2.20.md).
- V2.19 release notes: [`releases/v2.19.md`](releases/v2.19.md).
- V2.18 release notes: [`releases/v2.18.md`](releases/v2.18.md).
- V2.17 release notes: [`releases/v2.17.md`](releases/v2.17.md).
- V2.16 release notes: [`releases/v2.16.md`](releases/v2.16.md).
- V2.15 release notes: [`releases/v2.15.md`](releases/v2.15.md).
- V2.14 release notes: [`releases/v2.14.md`](releases/v2.14.md).
- V2.13 release notes: [`releases/v2.13.md`](releases/v2.13.md).
- V2.12 release notes: [`releases/v2.12.md`](releases/v2.12.md).
- V2.11 release notes: [`releases/v2.11.md`](releases/v2.11.md).
- V2.10 release notes: [`releases/v2.10.md`](releases/v2.10.md).
- V2.9 release notes: [`releases/v2.9.md`](releases/v2.9.md).
- V2.8 release notes: [`releases/v2.8.md`](releases/v2.8.md).
- V2.7 release notes: [`releases/v2.7.md`](releases/v2.7.md).
- V2.6 release notes: [`releases/v2.6.md`](releases/v2.6.md).
- V2.5 release notes: [`releases/v2.5.md`](releases/v2.5.md).
- V2.4 release notes: [`releases/v2.4.md`](releases/v2.4.md).
- V2.3 release notes: [`releases/v2.3.md`](releases/v2.3.md).
- V2.2 release notes: [`releases/v2.2.md`](releases/v2.2.md).
- V2.1 release notes: [`releases/v2.1.md`](releases/v2.1.md).
- V2.0 release notes: [`releases/v2.0.md`](releases/v2.0.md).
- V1.1 release notes: [`releases/v1.1.md`](releases/v1.1.md).
- V1.0 release notes: [`releases/v1.0.md`](releases/v1.0.md).

### Runtime and storage boundaries

The installed Android app runs the UI, application workflows, domain rules and
adapters in one process. Room is owned on-device storage. The shared planner
database is owned application data hosted by the external Supabase platform;
Auth and API hosting belong to that platform. Gradle modules describe code
dependencies rather than independently deployed applications.

```mermaid
C4Container
    Person(attendee, "Festival attendee", "Rates bands and plans with the group")
    System_Boundary(planner, "Wacken Planner") {
        Container(android, "Installed Android application", "Android / Java", "UI, workflows, domain rules, repository and network adapters")
        ContainerDb(room, "On-device cache", "Room / SQLite", "Cached festival data, pending changes and acknowledged band links")
        ContainerDb(shared, "Shared planner database", "PostgreSQL on Supabase", "Owned schema, canonical catalog, member-scoped ratings, durable link receipts, RPCs and RLS")
    }
    System_Ext(supabase, "Supabase platform", "Authentication and hosted PostgREST API")
    Rel(attendee, android, "Uses")
    Rel(android, room, "Reads cached data and queues writes", "Room")
    Rel(android, supabase, "Authenticates and synchronizes", "HTTPS")
    Rel(supabase, shared, "Serves authorized data and RPCs", "PostgREST / PostgreSQL")
```

TSV fallback files also live in app-private storage; the local CSV workflow can
publish to the Room cache. SQL and platform rules need separate source evidence
because the Groma scanner covers Java only. The Groma map now explicitly declares
the Android application, owned Room cache and owned shared planner database;
all Java components remain inside the Android runtime. The [approved tooling
remedy and evidence](backlog/docs/groma-container-limitations-2026-10-20.md)
explain the preservation-safe migration. Storage declarations do not imply SQL
analysis or generated-code ownership. Groma requires source endpoints for
internal software relationships, so the C4 view above also explains the
higher-level app-to-storage interaction. Workflow curation is recorded in completed TASK-228–230.

The [festival administration evidence](backlog/docs/groma-festival-administration-evidence-2026-10-21.md)
traces reviewed group creation, local five-file acceptance/rollback and selected
festival deletion. Its scope table explains combined identity/cache records and
the removed unused full CSV importer and the remaining stale authored arrows.
Rescanning retains those arrows even after the deleted source ownership is
detached through the CLI. The user accepted these two documented stale arrows
on21 October2026 and authorized TASK-228 closure; safe removal remains a tooling
limitation.

The [rating island review](backlog/docs/groma-rating-islands-evidence-2026-10-21.md)
traces selected-festival planning/after-state, owner-scoped sync, archive promotion,
reviewed correction, pending recovery and separate CSV contracts. The reviewed
rating records have runtime callers; their isolation was missing map knowledge.

The [music discovery island review](backlog/docs/groma-music-islands-evidence-2026-10-21.md)
connects both entry points, identity/source evidence, bounded official-site retrieval,
explicit approval and canonical missing-link save. TASK-229/230 reduce disconnected
components from47 to zero while retaining294 source files under95 responsibilities.
This does not resolve the separately documented stale deleted-source arrows.

The [2.35 integrated validation](backlog/docs/release-2.35-validation.md) maps
all ten audit findings to repairs/tests, retains all99 helper dispositions and
records successful API 23/API 36 native, database and signed migration gates. Final
2.35 signed APK, latest-stable upgrade and published-asset evidence accompany
[the release notes](releases/v2.35.md).

### Architecture validation

The approved [ADR0022](backlog/decisions/0022-reviewed-groma-architecture-validation-gate.md)
adds a development-only semantic gate. With the pinned Groma build and configured
plugins restored, use Bun1.4.3 and Backlog1.53.0:

```bash
sh scripts/groma.sh plugin update java @groma/scanner-java@0.2.2
bun test scripts/tests/groma-gate.test.ts
bun scripts/architecture/verify-groma.mjs
```

Use the exact scanner source above: generic missing-plugin restoration can select
a newer npm release and change the reviewed configuration.

The validator scans a disposable clean Git checkout twice, preserving the working
tree. Commit reviewed product/map changes before running it. It checks unique
source ownership, fresh scanner coverage, containment and role documentation,
current architecture task references, authored collaborations, flows, unexplained
islands and reviewed duplicate identities. The JSON report is written to
`build/groma-validation.json`; CI retains it as `groma-validation`. Missing tools,
failed/partial scans and diagnostic degradation fail with context. Known Java
framework/generated-reference warnings are scanner limitations, not compiler
errors. Existing Android lint/compiler/test gates remain separate.

The [reviewed baseline](tools/groma/architecture-baseline.json) and
[per-group dispositions](backlog/docs/groma-gate-review-2026-10-21.md) track
reviewed duplicate identities rather than allowing a total finding count or
ignoring lint exit1. Two exact TASK228 stale rows are reported as accepted stale
claims; no other dangling endpoints, deleted-file ownership or flow use are
accepted. There are no accepted component islands.

The [TASK205 appearance review](backlog/docs/groma-appearance-review-2026-10-21.md)
updates only the visual-theme ownership/prose, seven duplicate identities and
reviewed scanner diagnostics for the approved controller. It retains95 components,
now296 owned Java sources,13 flows and88 individually reviewed groups; tool pins
and accepted stale-row exceptions are unchanged.

The [TASK206 navigation review](backlog/docs/groma-navigation-review-2026-10-21.md)
adds the independently meaningful primary-navigation responsibility and its seven
reviewed UI collaborations. That increment had96 components,297 owned
Java sources,13 flows and the same88 reviewed duplicate identities. Scanner
evidence growth is reviewed explicitly; no new exception or pin change.

The [TASK207 lineup review](backlog/docs/groma-lineup-review-2026-10-22.md)
accounts for seven obsolete table-helper pairs removed with the wrapping lineup.
The [TASK208 rating-control review](backlog/docs/groma-rating-controls-review-2026-10-22.md)
keeps the shared meaning/control source under band details and authors five
actual presentation/style collaborations. That increment had96 components,
299 owned sources,13 flows and81 individually reviewed duplicate identities,
including two explicitly reviewed replacements; pins/exceptions remain unchanged.

The [TASK209 schedule review](backlog/docs/groma-schedule-review-2026-10-22.md)
retains these counts and boundaries, records the actual shared-style call and
reviews two replacement duplicate identities plus Android scanner deltas.

The [TASK210 review-layout audit](backlog/docs/groma-review-layouts-2026-10-22.md)
keeps96 components/299sources/13flows and adds four actual shared-style calls.
That increment had82 duplicate identities including four exact reviewed replacements of
three earlier groups; no new exception or boundary is accepted.

The [TASK211 support audit](backlog/docs/groma-support-review-2026-10-22.md)
retains96 components/299sources/13flows, removes obsolete archived table helpers
and records actual native-dialog style calls. The current83 exact duplicate
dispositions and missing-Android diagnostic changes were individually reviewed;
runtime boundaries, tool pins and existing stale-row exceptions remain unchanged.

For intentional architecture changes, generate an external review candidate:

```bash
bun scripts/architecture/verify-groma.mjs --propose-baseline /tmp/wacken-groma-candidate.json
```

This writes a candidate and its evidence snapshot outside the repository; it
never updates the accepted baseline. Unchanged duplicate reviews and exact
exceptions carry forward; new identities say REVIEW REQUIRED. Review source,
rendered map, semantic differences and every new exception/finding, then update
the versioned baseline with rationale and PR evidence. New legitimate file moves
or combines require that review; line shifts and ordering do not change identity.
See [delivery governance](backlog/docs/delivery-governance.md).

[ArchUnit and alternatives assessment](backlog/docs/architecture-tool-assessment-2026-10-21.md)
recommends ArchUnit as a future complement for Java bytecode dependency rules.
It cannot replace Groma ownership/prose/flow validation; this gate adds no Java
runtime or test-library dependency.

### Incremental application ownership (TASK-250)

[ADR0028](backlog/decisions/0028-incremental-application-context-boundaries.md)
records the approved first extraction inside the existing `application` module.
`catalog.api.BandCatalog` owns catalog import/snapshot operations;
`preferences.api.BandOpinions` exposes accepted own opinion reads;
`festival.api.FestivalLifecycleOperations` exposes start, creation, archive and
reviewed correction actions; `FestivalPlanningData` supplies scoped intent,
performance and walking facts. `planning.api.GroupPlanning` generates schedules.
`assembly.ContextServices` wires these interfaces to their implementations.

Each responsibility has `api` and `internal` packages. Compiled ArchUnit checks
reject foreign internals and repositories, invalid API direction and direct
construction outside the owning context or explicit assembly. Positive/negative
compiled fixtures run with the existing JVM architecture suite. Android bytecode
is outside that JVM import; native/build checks remain separate evidence.

Compatibility entry points remain for `ImportInitialBandListUseCase`,
`ShowFestivalStartUseCase`, `AddFestivalUseCase`, `ArchiveActiveFestivalUseCase`,
`ArchivedRatingCorrectionUseCase` and `GenerateSharedScheduleUseCase`. They now
delegate; callers retain their constructors and output contracts.
`ViewBandRatingContextUseCase` composes opinion reads through `BandOpinions`.
The shared member-star projection has one Festival Experience implementation.
Other flat-package classes, shared immutable DTOs and domain policy/value classes
remain compatibility seams; this is not a claim that every class was migrated.
The [architecture checks](infrastructure/src/test/java/be/wacken/planner/architecture/HexagonalArchitectureTest.java)
freeze exact legacy caller/port pairs; new callers must use the owning API.

No rating behavior changes in this increment. Archive still uses ADR0016
promotion; direct overall edits, archive proposals and bulk review remain
TASK-253–255. Atomic creation/archive/correction gateways and persisted keys stay
unchanged. Group Access remains the existing thin auth/membership capability.

### Module Map

```mermaid
flowchart LR
    app["app\nAndroid UI/bootstrap"]
    infrastructure["infrastructure\nSource adapters and sync decorators"]
    room["app persistence\nRoom cache adapters"]
    application["application\nUse cases and ports"]
    domain["domain\nBusiness rules and model"]

    app --> infrastructure
    app --> room
    app --> application
    app --> domain
    infrastructure --> application
    infrastructure --> domain
    room --> domain
    application --> domain
```

Current modules:

| Module | Type | Responsibility |
| --- | --- | --- |
| `domain` | Java library | Business concepts and rules. Must not depend on Android. |
| `application` | Java library | Use cases and ports. Depends on `domain`; must not depend on Android. |
| `infrastructure` | Java library | TSV backend-like source adapters, in-memory test adapters, and sync/write-through decorators. Depends inward on `application` and `domain`. |
| `app` | Android application | Android UI/bootstrap, APK packaging, and Room local-cache adapters. |

TASK-252 places manual candidate eligibility, persisted-key identity and selection/
clear behavior behind `planning.api.ManualScheduleChoices`. The capability is
bound to one festival and resolves chosen facts from generated inputs; stale
persisted keys show the generated act. Android retains choice labels, detail
ordering and calendar rendering. Room/Supabase retain their existing festival-
scoped lock keys and pending choices. Async lock results cannot cross festival
scope, and recreation retains the selected decision dialog. No scheduling input,
conflict policy, lock-history or database contract changes.

TASK-251 preserves canonical IDs through the production rating sync session.
`CanonicalBand` remains a reviewed metadata snapshot; its `ratingReference`
produces a metadata-independent `(member, festival, bandId)` key. Authenticated
pulls select and validate `band_id`; sync retains those references and reuses them
for subsequent edits, even when biography/image/music metadata differs. The
existing RPC validates membership and lineup; no names or histories are merged.

Compatibility seams remain explicit: Room band/lineup/rating keys and persisted
pending edits still contain canonical names. A new session or a previously unseen
assessment resolves an exact name uniquely before sending the existing band ID.
Session references are scoped to one member and festival and are cleared after a
complete replacement pull. Canonical renaming, durable offline ID references and
migration of planning/history/opinion ports remain future work. Reviewed aliases
continue to require explicit catalog selection; uploaded spelling is display data.
No database, Room, RPC, grant or persisted-payload migration is introduced.
Reproduce with `:domain:test`, `:app:testDebugUnitTest` and
`bash scripts/verify-rating-state.sh`; see the
[TASK-251 validation record](backlog/docs/canonical-rating-reference-validation.md).

Current repositories cover festivals, festival lineups, bands, stages, performances, stage distances, food options, festival planning ratings, established personal band ratings, festival after-ratings, personal history and group schedule locks. Room is the first read model; Supabase is the central source and authenticated sync backend. Active detail reads/writes after-ratings by user/festival/canonical band. Positive after-values and their history are saved locally together; zero is a durable festival reset. Neither action updates the established band rating or planning rating. The CSV/TSV path remains an explicit fallback/import tool.

TASK-216 adds Flyway `V014` and Room version10. Established personal band ratings
retain their archived source identity/name/event/time. Existing dated archived
history can backfill that store; active, pending and unknown-date local history
does not establish a new preference. Legacy global values/events remain intact.
Recovered festival values are marked for explicit review because old clients did
not sync resets. Detail prompts the member to select the final value again and
flags retained legacy values whose dates or ownership cannot be established.

After-rating sync reuses authenticated transport and an idempotent operation ID.
The guarded `save_festival_after_rating` RPC commits a positive history event and
the after-state together, or records a durable zero reset; a late replay cannot
restore an older value. Pending local edits survive older acknowledgements and
remote pulls. Owner-scoped RLS limits reads; direct writes to established ratings
and after-state tables are denied. The public invoker wrapper delegates to a
narrowly scoped private-schema function that validates identity, membership,
active festival and lineup before writing; Android receives no privileged secret.

The tested additive FlywayV014–V018 are deployed before the 2.34APK. All feature,
lifecycle and signed migration tasks are complete; TASK214 records final-code
validation/publication evidence. Missing server schema or denied writes retain
cached/pending data and report a sync failure.

Flyway `V016` adds `archive_festival`: a private authenticated transaction locks
the festival against after-rating edits, rejects unreconciled recovered lineup
values, promotes each current member's positive final value with source provenance,
and archives once. Replays confirm the same operation without overwriting a newer
source. A status guard rejects authenticated legacy status-only changes; older
clients must update to use Archive. Rename remains available. Apply the migration
before the new APK; an old APK may report this explicit upgrade-required error.
The new APK syncs pending work first and publishes acknowledged status/current/after
snapshots in one Room transaction. A new pending edit during the request is retained
and reported for recovery. Other devices' unsynced edits cannot be known to the
server; they stay pending if their festival was archived and require review through
the archived correction flow (TASK-172), rather than silently changing the source.

Reproduce the disposable SQL/RLS/HTTP gate with `bash scripts/verify-rating-state.sh`
(Docker, Python3 and curl), and native persistence checks with
`sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.persistence.FestivalAfterRatingDatabaseTest`.

Both disposable database/API runners source `scripts/test-container-images.sh`:
Postgres17.6.1.166 and PostgREST14.5 use verified immutable amd64/arm64 manifest
digests shared by ECR and official Docker Hub repositories. Cached verified images
are reused; ECR download failure falls back once to the identical official Docker
Hub image. Both-source or digest-verification failure stops validation. No tests
are skipped. Run `python3 scripts/tests/test_test_images.py` to check acquisition
and failure handling without containers or network.

The Android five-file CSV import opens a **CSV summary** before writing.
Count buttons show **added**, **removed**, **to link** and, when present, updates
or issues. Open **to link** to choose an existing suggested band or **Keep
separate** for each nonexact spelling. Suggestions reuse the existing catalog
matcher and cached aliases; nothing is selected automatically. Both import
actions stay disabled until every suggested match has an explicit decision.
Counts are finalized after those choices, so unresolved spellings never imply
automatic removals. Changing a choice clears row confirmations for fresh review.
Tap a count to open its details and confirm individual changes. Every change
starts unchecked. **Import confirmed** saves only those choices; **Import all**
explicitly selects the complete review and is disabled while invalid rows remain.
The upload actions and review actions stay outside scrolling content; details
use a single list without an enclosing scroll view.
Cancel writes nothing. Unselected companion files keep their data; a selected
header-only file proposes explicit removals. Malformed/duplicate rows cannot be
accepted or turn missing data into deletions. Final reference/overlap conflicts
block all writes. A stale review requires cancelling and reopening the review
with fresh choices. An unchanged resolved review can be completed without writes.
Structural errors remain nonselectable; save errors are readable in **issues**.
CSV review does not save new aliases or merge canonical bands or opinions.
See [ADR0019](backlog/decisions/0019-reviewed-local-festival-csv-import.md).

Reviewed import requires an active festival and a signed-in group member. It updates that lineup and retains the
canonical catalog, existing nonempty metadata/music links, other festivals and all
ratings/history/provenance/pending work. Accepted metadata can fill missing fields.
CSV IDs resolve through supplied companion files or exact persisted names. Legacy
storage identifies performances by band/start, so a changed start time appears as
remove/add. Food near-stage references are validated; the existing food cache
still stores names only. Accepted changes are committed together through the
Supabase RPC, then the Room cache refreshes. Global schedule and food changes
require a platform administrator. Apply Flyway V022 and V023 before using this client.
Use Add Festival for group-wide creation.

Parsing and saving run off the UI thread; rotation retains the staged decisions
and running work. After process recreation without retained state, reselect the
files and review again. Full CSV data is not put into Android saved-state bundles.
The TSV adapter backs up five files and saves master data plus the active lineup
inside one Room transaction. A reported write failure rolls Room back and restores
the files, with a retained backup path if restoration itself fails. This boundary
does not recover an interrupted process or device power loss.

```mermaid
flowchart TD
    Files[Selected local CSV files] --> Identity{Suggested nonexact matches?}
    Identity -->|Yes| Choice[Explicit match or keep separate for each]
    Choice --> Preview[Compare with active festival and catalog]
    Identity -->|No| Preview
    Preview --> Decisions[Review before/after and choose accepted rows]
    Decisions --> Check{Accepted combined data valid and baseline unchanged?}
    Check -->|No| Review[Show errors and retain existing data]
    Check -->|Yes| Save[Authorized Supabase transaction]
    Save --> Kept[Update active lineup/master data; keep opinions and other festivals]
    Preview -->|Cancel| Stop[No import writes]
    Identity -->|Cancel| Stop
```

The implemented post-MVP3 slice adds explicit festival lifecycle and rating history state. Room stores the initially seeded active `Wacken Open Air 2026` festival, archived festival status, festival lineup entries, festival-scoped planning ratings, and personal band rating events. Flyway migrations `V009`–`V011` create the Supabase contracts, including festival ownership for performances and schedule locks. `V012__group_member_festival_creation.sql` permits members of the single shared group to insert the next active festival, new bands, and its lineup. When signed in, festival lifecycle changes and lineup writes go to Supabase first and then update Room. Group members can add a festival from a band CSV, archive, rename, or delete a festival. The Add Festival and Archive actions run remote writes in the background and report progress or errors. A rejected Supabase write leaves the existing Room cache usable and shows an error. Band metadata updates and lineup replacement retain their existing policy restrictions.

**Delete** on the active festival screen and **Delete festival** on an archived festival screen ask for confirmation before removing that festival for the group. Supabase cascades deletion to its lineup, planning ratings, performances, and schedule locks. Central bands survive, and personal rating events retain their values, dates, and a festival-name snapshot. A successful sync cleans the same festival from other devices. A persisted Room initialization marker prevents the app from recreating an intentionally deleted Wacken festival. Deletion is online and cannot be undone.

Band metadata enrichment uses a reviewed proposal workflow. The application layer
finds missing metadata fields, prefers values from likely matching own-catalog
bands first, and accepts external provider proposals only through the Settings
review screen. The review screen shows a task/status summary for checked bands,
completed metadata, missing metadata, proposals needing review, provider status,
and the latest save result. Saving accepted proposals updates missing fields
only; existing non-empty band metadata is preserved. MusicBrainz can propose
Spotify and YouTube links from artist URL relationships. Wikidata can propose
structured image, Spotify, and YouTube values from item claims. Wikipedia can
propose neutral biography text and page-summary images from linked or searched
English Wikipedia pages. Spotify can propose artist profile links and artist
images when Spotify Web API credentials are configured. YouTube can propose
channel links when a YouTube Data API key is configured.

### Review band identities before adding a festival

After choosing bands.csv and a festival name, exact names and unique case-insensitive
canonical matches are reused automatically. Review the remaining nonexact names. Similar
catalog names and previously confirmed aliases are suggestions requiring your
choice. Select an existing band, optionally remember the imported spelling as an
alias, or choose **Create new band**. Exact catalog names reuse their existing
identity. Case-only differences do not require individual confirmations. The final
summary requires **Create festival**; cancel saves nothing.

Known bands retain their metadata and history. Multiple imported names selecting
one canonical band create one lineup entry. The server saves the festival, aliases,
lineup and each member's established planning snapshot together. A conflicting
alias or changed catalog identity requires another review. After an uncertain
result, retry the same name, CSV and choices to confirm without resetting ratings.
Review and creation use the same authenticated member even across token refresh.

Apply FlywayV018 before this APK. Older exact-name creation clients remain
compatible. Room12 adds a confirmed-alias cache refreshed through normal master
data sync; no offline alias write queue is introduced.

```mermaid
flowchart TD
    CSV[Bands CSV] --> Review[Suggest canonical names and remembered aliases]
    Review --> Choice{Explicit choice per nonexact name}
    Choice -->|Existing| Link[Reuse canonical identity and optional alias]
    Choice -->|No match| New[Create a separate catalog band]
    Link --> Confirm[Confirm festival summary]
    New --> Confirm
    Confirm --> Transaction[Atomic festival, aliases, lineup and member planning snapshots]
    Review -->|Cancel| Stop[No festival or alias writes]
```

### Archived rating corrections

Archives keep disabled rating controls by default. **Correct my archived rating**
opens a review of your own planning (0–5) or after-rating (1–5), with a separate
confirmation before saving. Reconnect and reload if the reviewed revision is stale.
Offline staging cannot claim a saved correction. The original recorded date is
retained. Authenticated transport checks the reviewed member on the first request
and token retry; if the signed-in account changed, reopen the screen before saving.
Correction history shows old → new, actor and correction time. Missing
original dates stay unknown. Looking at one festival never borrows another
festival's after-rating, even when the names match.

FlywayV017 commits correction, audit and the eligible established-band update
together. An after-rating updates the band opinion only while that festival is its
source; planning and older-source corrections cannot change it or later planning
snapshots. Room11 caches acknowledged values/audit together. Explicit recovery can
resolve the reviewed local pending target while retaining its original offline
fact/date; a newer pending operation is kept for review instead of overwritten.
Audit is owner-scoped and append-only, and its snapshots survive festival deletion.

Settings → **Export archived correction audit CSV** exports cached correction
values, old/new values, actor and separately labeled original/correction dates.
The normal ratings CSV keeps its existing format. Sync first for other-device
corrections; export itself works from cache. Apply V017 before the new APK.

```mermaid
flowchart TD
    A[Read-only archive] --> B[Review own value and revision]
    B --> C[Stage and confirm correction]
    C --> D[Authorized atomic transaction]
    D --> E{After-rating and still current source?}
    E -->|Yes| F[Update target, established opinion and audit]
    E -->|No| G[Update target and audit]
    F --> H[Publish acknowledged Room values and audit]
    G --> H
    D -->|Stale or failed| I[Keep cached and pending data; reload or retry]
```

### Technologies
- Language: Java
- Build: Gradle (Android)
- Local cache: AndroidX Room
- File sharing: AndroidX Core `FileProvider` for Settings CSV export
- Backend database: Supabase Postgres, managed by Flyway SQL migrations
- External metadata: MusicBrainz, Wikidata, Wikipedia, optional Spotify, and
  optional YouTube web services for reviewed artist metadata proposals
- Testing: JUnit 5, Mockito/fakes, JaCoCo coverage gates, and a dedicated `qaTest` scenario suite
- Output: Debug APK via `./gradlew assembleDebug`

### C4: Level 1 (System Context)

```mermaid
C4Context
    title Wacken Planner 2026 - System Context
    Person(attendee, "Attendee", "Rates bands and views schedule")
    Person(admin, "Admin", "Imports festival data via CSV")
    System_Boundary(app, "Wacken Planner 2026") {
        System(mobile, "Android App", "Band listing, ratings, schedule")
    }
    System_Ext(supabase, "Supabase Postgres", "Central bands, schedule metadata, auth, groups, ratings")
    System_Ext(csvSource, "Festival CSV Files", "Fallback import files for bands, stages, performances, distances, food")
    Rel(attendee, mobile, "Rates bands, views lineup and schedule")
    Rel(admin, mobile, "Manages/imports validated festival datasets")
    Rel(supabase, mobile, "Provides authenticated master-data sync", "HTTPS/PostgREST")
    Rel(csvSource, mobile, "Provides fallback festival datasets", "CSV")
```

### C4: Level 2 (Container)

```mermaid
C4Container
    title Wacken Planner 2026 - Container View
    Person(attendee, "Attendee")
    Person(admin, "Admin")
    System_Ext(supabase, "Supabase Postgres", "Central master data and shared group data")
    System_Ext(csvSource, "Festival CSV Files", "Validated fallback master data")

    System_Boundary(app, "Wacken Planner 2026") {
        Container(ui, "Android UI", "Java", "Screens for band list, ratings, imports, schedule")
        Container(appsvc, "Application Layer", "Java", "Festival rating context/export, reviewed canonical identities, archived corrections, local CSV review and deletion")
        Container(domain, "Domain", "Canonical bands, separate personal/planning/after ratings and source provenance")
        Container(infra, "Infrastructure", "Java", "Adapters: Supabase source, TSV fallback source, and sync decorators")
        ContainerDb(cache, "Room Local Cache", "SQLite/Room", "Imported data, confirmed aliases, independent ratings, pending work and correction audit")
        ContainerDb(tsv, "TSV Fallback Source", "App-private TSV files", "Fallback import source")
    }

    Rel(attendee, ui, "Rates bands, views lineup, confirms festival deletion")
    Rel(admin, ui, "Triggers CSV imports")
    Rel(ui, appsvc, "Invokes use cases")
    Rel(appsvc, domain, "Uses domain rules and models")
    Rel(appsvc, infra, "Accesses repository adapters")
    Rel(infra, cache, "Reads from and writes through to local cache")
    Rel(infra, supabase, "Syncs data and deletes festival-owned records before local cleanup", "HTTPS/PostgREST")
    Rel(infra, tsv, "Uses only for explicit fallback CSV import")
    Rel(csvSource, infra, "Supplies fallback import files", "CSV")
```

[TASK-220 validation evidence](backlog/docs/release-2.34-lifecycle-validation.md) records the green integrated lifecycle, API 23/API 36 suites and signed migration.
Signed update validation uses a separate fixture-only test APK and fresh emulator.
See [the signed upgrade probe](backlog/docs/release-process.md#reproducible-signed-upgrade-probe-task-220)
for build/sign/run commands and evidence. The probe validates actual published
Room9 → candidate Room12 migration, auth/metadata/history/pending preservation and
normal offline startup, with a failing old-version control. It is not packaged in
the production app. `verify-rating-state.sh` also exercises the complete4→4→5/3→3→3
lifecycle through authenticated real PostgREST calls.

## Rating context and lifecycle export

Active and archived band details distinguish **Established band rating**,
**Festival planning rating** and **Festival after-rating**. The context includes
the signed-in member, selected festival identity, established source snapshot and
time, and after-state recorded time. Deleted sources retain their snapshot label.
Missing/zero values show **Unrated**; another festival's after-rating never fills
the selected value. Established ratings are read-only here. Detail edits remain
bound to the festival opened, including rotation and return from other screens;
an archived/deleted target or removed lineup rejects a planning write. Links come
from canonical metadata; stale navigation extras cannot invent a channel.
Group scheduling uses the selected festival's planning votes only. Canonical
joins use exact band names, independently of biography or channel changes.

Settings → **Export rating lifecycle CSV (v2)** shares
`wacken-rating-lifecycle-v2.csv` from the cache, including offline. This separate
22-column contract starts with `schema_version=2` and explicit `record_type`:
`ESTABLISHED_BAND`, `FESTIVAL_PLANNING`, `FESTIVAL_AFTER`, `HISTORY_AFTER`,
`CORRECTION_PLANNING` and `CORRECTION_AFTER`. The original nine-column
`wacken-ratings.csv` and separate correction audit CSV retain their contracts.

Lifecycle rows identify the owner, exact band, festival ID/current name/status and
historical name snapshot. Established rows carry source festival/event and
`established_at` (archive promotion time, retained when corrected); after/history
rows carry original `recorded_at`; corrections carry `corrected_at`,
`original_recorded_at` and before/after values. No timestamp is invented for
planning or an unknown legacy date. A blank rating is missing; zero is a retained
reset. History remains exportable after festival deletion, including detached
events. An empty detached identity is `UNKNOWN`; a retained missing ID is
`DELETED`. Canonical YouTube/Spotify fields stay empty when unknown. Private
rows belong only to the signed-in member; the legacy export still includes
shared planning votes. Export reflects cached sync state and never writes data.

## Install and update

Release 2.34 retains signed GitHub APK distribution, as selected by the release
owner. Download `app-release.apk` from the official GitHub release, compare its
SHA-256 with the release notes, and install it on Android. Compatible updates keep
the same package and signing certificate and increase the version code; install
over the existing app to retain local data. Do not uninstall to perform a normal
update. GitHub does not deliver automatic updates. Play/Firebase distribution is
deferred. See the [release process](backlog/docs/release-process.md) for install,
upgrade, privacy/data-handling notes and the exceptional older-key recovery case.

## Setup and Run
1. Clone: `git clone git@github.com:DinoDeWaen/wacken.git` and `cd wacken`.
2. Ensure JDK 21 and Android SDK are installed. The current Gradle and Android plugin stack is validated with JDK 21 and Android SDK 36.
3. Create `local.properties` if needed:

   ```properties
   sdk.dir=/absolute/path/to/Android/sdk
   ```

4. Run tests: `./gradlew test` (include QA suite task when available).
5. Run QA scenarios: `./gradlew qaTest`.
6. Build debug APK: `./gradlew assembleDebug` (artifact in `app/build/outputs/apk/debug/`).

Useful module checks:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew qaTest
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:connectedDebugAndroidTest
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew assembleDebug
```

Useful focused checks:

The smoke runner builds the app and test APKs before applying the offline fixture,
then verifies isolation immediately before connected instrumentation.
For native offline-fixture diagnosis, set `WACKEN_NETWORK_TRACE=1` when running
the smoke script. It records timestamped airplane-mode observations through the
Gradle invocation without changing offline assertions; CI retains this trace in
the existing native evidence log. The monitor stops before network restoration.

For the critical native smoke journey on a booted test emulator, run `sh scripts/verify-android-smoke.sh emulator-5554` (set `ANDROID_ADB` if the SDK is elsewhere). Use `sh scripts/verify-android-smoke.sh emulator-5554 all` for the complete instrumentation suite, as CI does. This release gate covers cached offline startup, the actual detail rating/reset control, a populated schedule and the enabled Settings export entry point. It uses fixture data and a fixture session, enables airplane mode and disables Wi-Fi/mobile data on the selected emulator, then restores its prior network settings and cached/session fixtures. Airplane mode ensures cellular isolation even when a no-SIM emulator retains an enabled mobile-data preference. The runner refuses physical devices or multiple connected targets; keep this as an isolated test emulator. No live Supabase data is required. It reuses the existing Android instrumentation setup; the full boundary suite below is still required before release. Direct Gradle instrumentation commands require the same offline precondition. If a signed release already exists on an emulator, use a separate fresh test emulator/data directory rather than uninstalling it to resolve a debug-signature mismatch.

```bash
./gradlew :domain:compileJava :application:compileJava
./gradlew :domain:test :application:test
./gradlew :domain:jacocoTestCoverageVerification :application:jacocoTestCoverageVerification
./gradlew qaTest
```

Festival creation has two required boundary checks, in addition to unit/QA tests:

```bash
scripts/verify-festival-creation.sh
./gradlew :app:connectedDebugAndroidTest
```

The first command needs Docker, Python 3, curl, JDK 21, and the Android SDK.
It creates disposable local PostgreSQL/PostgREST containers, applies every
repository migration, exercises member RLS and failure rollback, and runs the
complete Summer Breeze CSV, concurrency, and lost-response retry scenarios
through the real API. It fails on skipped integration tests. The Android suite
requires a connected emulator and checks the actual Add Festival screen and
Room publication/rollback. Both checks run in CI and are mandatory before release.

Add Festival retains the atomic `V013` RPC contract, extended by `V015` to copy
each current member's established band ratings once. The server validates the
actor and membership, and returns only the creator's planning values without
other members' private source history. Exact names reuse
catalog records; different names get independent identities even if their
simplified spelling matches. Repeating the same name and CSV confirms the same
creation after a lost response without resetting later ratings. Archived
festival identities are never reused. The complete remote snapshot is published
to Room in one transaction. See the [incident analysis](backlog/docs/add-festival-creation-incident-2026-10-16.md)
for the previous failures and the regression coverage.

Before building official signed release APKs, verify the local release keystore:

```bash
scripts/ensure-release-keystore.sh
```

The script keeps the keystore in `.local/release/`, which is ignored by git,
and updates the macOS keychain `WACKEN_RELEASE_STORE_FILE` path when needed.

## External Metadata

### Verified music-link review

The dedicated **Find music links** actions search only missing YouTube/Spotify
fields for the selected band or active festival lineup. Each band has an editable
search term, progress, candidate identity, source buttons and verification rationale.
Select a verified identity, check its evidence, then choose **Save approved links**.
Reject all leaves missing links empty. Search alone never writes metadata.

**Refine search to** immediately checks that artist identifier for the selected
band, without restarting the rest of a festival review. Save and rejection
outcomes appear beside the affected band and bring that feedback into view.
The approval area explains the next required step before saving is available.
Unavailable choices are dimmed and explain why they cannot be selected. An
unverified identity cannot be selected; acknowledgement becomes available only
after selecting a verified identity. Clearing the selection clears acknowledgement.

Verification requires matching MusicBrainz and Wikidata artist identifiers, a
matching band name or alias, and each proposed channel/artist profile linked from
an official website declared by both sources. Search ranking, names and badges
alone do not verify identity. Ambiguous namesakes require refinement to an artist
identifier and a new search. Existing profiles must agree with the candidate;
existing links, biographies, ratings and history are preserved. Unresolved or
unsupported profiles stay empty. YouTube video and Spotify playlist/user URLs
cannot be approved as artist profiles.

MusicBrainz and Wikidata public lookups need no new credentials. Optional Spotify
and YouTube search use the existing configuration below; missing keys are reported
without blocking public identity checks. **YouTube and Spotify setup** on the
review screen explains that the app maintainer supplies these settings in a new
build. There is no runtime provider setup or sign-in in Settings; request a
configured update from the maintainer. A configured provider still cannot make
an unverified identity selectable. Official website evidence uses bounded
HTTPS requests (5-second connection/read timeouts, 512 KiB HTML, up to three
redirects and two pages per candidate) with private/local address checks. Sites
that block retrieval or omit usable cross-links cannot produce verified links.
No evidence is stored in a new backend table. Rotation retains the active review;
after process restart, search again to retrieve fresh proof.

Search and saving run off the UI thread. Cancel preserves saved data; retry skips
completed festival reviews unless their search terms changed. Offline, rate-limit
and save failures show an error rather than claiming success. Approved missing
metadata uses the existing remote-first shared-band save, then Room cache; server
permissions still apply. See [ADR-0015](backlog/decisions/0015-verified-music-link-evidence.md).

Native verification: `sh scripts/verify-android-smoke.sh emulator-5554 be.wacken.planner.MusicLinksReviewAndroidTest`.

MusicBrainz, Wikidata, Wikipedia, optional Spotify, and optional YouTube lookups
are available from the Settings metadata review workflow. MusicBrainz,
Wikidata, and Wikipedia do not require API keys. MusicBrainz and Wikimedia
requests use a meaningful HTTP User-Agent; MusicBrainz must stay within its rate
limits.
Override the default build-time value with a Gradle property or environment
variable:

```bash
MUSICBRAINZ_USER_AGENT="WackenPlanner/2.32 ( contact@example.com )" ./gradlew assembleDebug
```

The app uses the value in `BuildConfig.MUSICBRAINZ_USER_AGENT`, searches
MusicBrainz artists, looks up artist URL relationships, and shows Spotify or
YouTube proposals for review before anything is saved. Wikidata proposes
structured image, Spotify, and YouTube values from item claims. Wikipedia uses
English Wikipedia page summaries to propose neutral biography text and image
metadata. All external values remain reviewed proposals and existing band
metadata is not overwritten automatically.

Spotify enrichment is disabled unless `SPOTIFY_CLIENT_ID` and
`SPOTIFY_CLIENT_SECRET` are supplied as Gradle properties or environment
variables. YouTube enrichment is disabled unless `YOUTUBE_API_KEY` is supplied
the same way:

```bash
SPOTIFY_CLIENT_ID="..." SPOTIFY_CLIENT_SECRET="..." YOUTUBE_API_KEY="..." ./gradlew assembleDebug
```

The app uses Spotify's client-credentials flow for artist catalog search only.
Do not use production Spotify secrets in a broadly distributed mobile build
without moving token exchange behind a backend. The app uses YouTube Data API
channel search only and proposes channel links for review.

## Backend Database

Supabase Postgres is the planned central backend for shared ratings and admin
managed festival data. Flyway migrations live in:

```text
backend/flyway/sql
```

Local credentials must stay outside git. Create `.env.supabase.local` from the
template:

```bash
cp backend/flyway/env.template .env.supabase.local
```

Fill in the local password in `.env.supabase.local`. This file is ignored by
git. Do not commit database passwords, service-role keys, or other secrets.

Run Flyway:

```bash
backend/flyway/run-flyway.sh info
backend/flyway/run-flyway.sh migrate
backend/flyway/run-flyway.sh info
```

After V011, verify festival deletion, shared-band preservation, history, and
member/non-member permissions with `bash backend/flyway/verify-festival-deletion.sh`.
It creates temporary test festival rows inside a transaction and rolls them all
back. It requires an existing group member, band, and stage.

The script uses locally installed `flyway` when available and falls back to
Docker otherwise. Band import uses local `psql`; set `PSQL_BIN` if `psql` is
installed but not on `PATH`.

Upload the generated Wacken bands CSV to Supabase:

```bash
backend/flyway/import-bands.sh
backend/flyway/verify-bands-import.sh
backend/flyway/verify-auth-setup.sh
```

The band import is idempotent. Re-running it upserts the CSV rows and marks
bands missing from the CSV as inactive rather than deleting rows.

Admin master-data import for the full CSV set:

```bash
backend/flyway/import-master-data.sh
```

By default this imports:

```text
data/wacken-2026/bands.csv
data/wacken-2026/stages.csv
data/wacken-2026/performances.csv
data/wacken-2026/distances.csv
data/wacken-2026/food.csv
```

Override individual files with `BANDS_CSV`, `STAGES_CSV`,
`PERFORMANCES_CSV`, `DISTANCES_CSV`, and `FOOD_CSV`. The importer records a
row in `public.import_batches`, validates references, duplicate ids, invalid
performance times, stage overlaps, negative walking minutes, and food/stage
references, then applies the import in one transaction. Failed imports update
their import batch to `failed` and leave existing master data unchanged.

The Android band overview reads from Room and automatically syncs from Supabase
when the app starts and whenever the overview is reactivated after returning
from another screen or app. Use **Sync from Supabase** to retry manually. Use
**Sync & close** to push/pull Supabase data before closing the app. Each sync
pulls central bands, festivals, festival lineup entries, stages, performances,
stage distances, and food options from Supabase into Room and pushes/pulls
festival planning ratings, personal band rating events, and group schedule
locks. Rating changes and rating clears are stored locally first with pending
sync metadata; when Supabase accepts the rating change it is marked synced.
Clearing a planning rating deletes that explicit user/group/festival/band
rating row in Supabase, so future group pulls no longer count the previous
score. If sync fails, existing cached Room data and pending ratings remain
available and the app shows a stale-data message. A Wacken/metal sync overlay
is shown while startup, reactivation, manual, or close sync is running. The full
master-data CSV import screen remains available for fallback/local import work
and writes through the TSV fallback source plus Room cache; it is no longer the
primary app data source. The add-festival band CSV flow is group-wide for
signed-in users and uses Supabase plus Room.

If a pending planning rating refers to a festival that no longer exists in the
refreshed Supabase festival list, sync shows its band, stars, and stored festival
ID for review. If the rating was intended for Wacken Open Air 2026, confirm
**Move to Wacken 2026**. The app checks that Wacken is active and that no rating
for the same band already exists locally or in Supabase, then moves that one
pending rating in a Room transaction and retries sync. **Discard pending** opens
a second confirmation showing the exact band, stars, and stored festival ID. On
confirmation, it irreversibly removes only that unchanged pending rating from
this device and retries sync; other pending changes and synced ratings remain.
**Keep pending** leaves it untouched. A failed check or network request also
leaves it pending; do not use Android **Clear storage/data** to recover an
unsynced rating.

### Group-Wide Festival Data Model

| Table | Key | Purpose | Main links |
| --- | --- | --- | --- |
| `groups` | `id` | Single friend-group identity for shared planning data. | Referenced by group membership, planning ratings, and schedule locks. |
| `group_members` | `group_id`, `user_id` | Connects Supabase Auth users to the planning group and role. | `user_id` points to Supabase Auth; `group_id` points to `groups`. |
| `festivals` | `id` | Shared festival lifecycle record with `name`, `status`, `archived_at`, and timestamps. | Referenced by lineup entries, planning ratings, performances, and personal rating events. |
| `bands` | `id` | Golden-source band catalog with canonical `name`, active flag, biography, image URL, Spotify artist id, and YouTube URL. | Referenced by festival lineups, performances, planning ratings, and personal rating history. |
| `festival_lineup_entries` | `festival_id`, `band_id` | Shared many-to-many lineup relation. Keeps `uploaded_display_name` for the source CSV name. | Links one `festival` to one golden-source `band`. |
| `festival_planning_ratings` | `group_id`, `user_id`, `festival_id`, `band_id` | Editable planning rating used by the group schedule. | Links group, user, festival, and band. |
| `personal_band_rating_events` | `id` | Historical personal band rating event. | Links user, band, and optionally festival; retained independently of current opinions. |
| `personal_band_ratings` | `user_id`, `band_id` | Established personal opinion and source provenance. | Supplies the member's once-only new-festival planning snapshot. |
| `festival_after_ratings` | `user_id`, `festival_id`, `band_id` | Current after-rating, including durable zero reset and legacy review flag. | Independent of planning and established opinions. |
| `schedule_locks` | `group_id`, `festival_id`, conflict key | Shared manual group schedule override. | Links a group and festival schedule decision to the selected band/performance. |

Rating scale migration: app database version 3 migrates old local explicit
ratings from the previous 0-4 scale to the new 1-5 explicit scale by adding 1
to stored rating rows. Flyway migration `V005__rating_scale_1_to_5.sql` applies
the same conversion in Supabase and then constrains backend explicit ratings to
1-5. TSV fallback rating files have no schema version; clear or regenerate old
`ratings.tsv` fallback data before release if it contains ratings written
before this migration.

### Supabase Auth

The Android app uses Supabase Auth email/password sign-in and compiles only the
public Supabase URL and anon key into `BuildConfig`. Keep database passwords and
service-role keys out of the app and out of git.

Required Supabase project settings:

- Enable the Email provider in Authentication.
- Create or invite app users through Supabase Authentication.
- Run Flyway migrations so the `auth.users` trigger creates a matching
  `public.profiles` row and assigns new users to the shared `Sofie and Dino`
  group.

The current MVP uses one shared planning group, `Sofie and Dino`:

```text
00000000-0000-0000-0000-000000000001
```

Migration `V006__sofie_dino_group_backfill.sql` keeps that canonical group id,
sets the group name to `Sofie and Dino`, and idempotently adds every existing
Supabase auth user to the group.

Signed-in users can use **Share group invite** from the Android overview to open
the Android share sheet with plain-text onboarding instructions. The shared text
explains that friends need the APK and a provisioned Supabase account, that this
version has one shared planning group only, and that ratings participate after
sync. It does not include passwords, API keys, service-role credentials, invite
tokens, or deep links.

Group role data is stored in `public.group_members.role`. To promote a user for
future admin workflows, update that user's membership role to `admin` or `owner`
and, when platform-wide access is required, set `public.profiles.is_admin`.
Ratings remain protected by RLS: an authenticated user can read/write private
ratings only when they belong to the rating's group. Rating inserts and updates
also require `ratings.user_id = auth.uid()`, so a request cannot write another
member's rating even when the caller belongs to the same group.

The app stores Supabase access and refresh tokens locally. Authenticated
Supabase requests refresh an expired access token before sending the request and
retry once when Supabase rejects a request because the JWT expired. If the
refresh token is invalid, expired, or revoked, the local session is cleared and
the user is sent back to login. If token refresh or an authenticated Supabase
request fails because Supabase cannot be reached, the stored session is kept so
cached data remains usable and pending local edits can sync later.

Coverage gates:

- `domain`: 80% minimum instruction coverage.
- `application`: 70% minimum instruction coverage.

## Troubleshooting

### Backend error messages

Login and authenticated sync use the same display rule: the first nonblank
string `message`, then `msg`, with surrounding whitespace removed. Missing,
non-string or malformed messages fall back to the operation and HTTP status
(for example, `Supabase request failed with status 401` or
`Supabase rating sync failed with status 503`). Raw JSON/proxy payloads are not
displayed. Selected text uses the existing credential/token redaction used by
diagnostics. This changes error presentation only; session refresh, one retry
after rejected JWTs and offline session retention keep their existing behavior.

### Rating and schedule network timeouts

Rating, festival planning, personal history and schedule-lock HTTP calls use a
15-second connection timeout and a 30-second inactive-read timeout. On timeout,
the operation reports failure; pending edits and cached data remain available
for retry. These settings match the existing master-data client. An expired JWT
can still trigger one refresh/retry through the existing authenticated wrapper.

These are per-connection/read limits, not a total sync deadline: one sync may
make multiple requests, and DNS, blocked uploads or a continuously trickling
response are not bounded by an overall deadline here. If sync fails, retain local
data and retry when connectivity improves; clearing app storage can lose pending
work. No new timeout policy is introduced for login or metadata/image providers.

Remote legacy/planning/history rating lookups share exact canonical-name
addressing; case and URL escaping are preserved, with no alias guessing or band
creation. If the signed-in member changes between lookup and write, the existing
member-binding guard rejects the request. Reopen the screen with the intended
account and retry retained pending work.

### Band image loading

Active and archived detail screens share a single image request owner per screen.
Requests use 5-second connection/inactive-read timeouts, close streams and
disconnect HTTP connections. Re-rendering replaces the old request; destroying
the screen cancels it and suppresses queued callbacks, so late results cannot
update a replaced or destroyed view. Failed retrieval or decoding hides the
image without changing ratings or metadata. These per-I/O limits do not promise
a total download or bitmap-decoding deadline.

### Supported Android Java APIs

The app keeps minimum Android API 23 support. Its existing Java compatibility
runtime uses the pinned **desugar_jdk_libs_nio:2.1.5** variant, which includes the
NIO file APIs used by local TSV storage and the newer UTF-8 URL-encoding overloads
used by sync/music providers. The standard variant omits those backports; switching
back can cause startup or lookup failures on older Android versions.
See the [official NIO support table](https://developer.android.com/studio/write/java11-nio-support-table).

Run `./gradlew :app:lintDebug` to validate API availability. CI requires this full
lint gate and runs the native suite on API 23 and API 36; release lint-vital alone
does not detect every supported-device compatibility problem. Local native
validation uses installed emulator images; report the API version actually tested.

If Gradle fails while creating `:application:test` with `Type T not present`, check the active Java version:

```bash
java -version
```

This project is currently validated with JDK 21. On macOS, run Gradle with JDK 21 explicitly:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew test
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew qaTest
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew assembleDebug
```

The failure has been reproduced with Java 25 as the launcher JVM.

## CI

GitHub Actions runs on push and pull request.

The CI workflow:

- Sets up JDK 21 and the Android SDK.
- Runs `./gradlew test`, including the current JUnit 5 tests and JaCoCo coverage gates.
- Runs `./gradlew qaTest` for MVP listing/rating scenario coverage.
- Runs `./gradlew :app:lintDebug` and the native suite on Android API 23/API 36.
- Runs `./gradlew assembleDebug`.
- Publishes `app/build/outputs/apk/debug/app-debug.apk` as a versioned artifact named `wacken-planner-0.1.<run-number>-debug-apk`.

## Development Notes

Agent work uses the [Backlog lifecycle harness](backlog/docs/backlog-harness.md)
([ADR0028](backlog/decisions/0028-backlog-agent-lifecycle-harness.md)). Repository
hooks require CLI-backed task context before implementation, a CLI checkpoint
after each file edit, and acceptance/validation evidence before Done. All task
reads and updates use the Backlog CLI; task Markdown is never edited directly.
Start a new supported local Codex session, review/trust `.codex/hooks.json` in
`/hooks`, then follow the guide to bind the actual session and verify denial and
recovery in the client. A hook file or injected test event does not prove active
enforcement. Clients without active hooks can use the guide's explicit,
fingerprint-audited reconciliation and `task-edit` CLI checkpoint path; this
preserves pending source edits and does not claim interception or activation.
The guide documents conservative tool coverage, cancelled-command
recovery, cloud/client limits and maintenance. Run the tooling regressions with
`python3 scripts/tests/test_backlog_harness.py`.

JVM dependency boundaries are executable tests using test-only **ArchUnit
1.5.1** ([ADR0023](backlog/decisions/0023-archunit-jvm-boundary-tests.md)).
They run in the existing required CI test/build job through `./gradlew test`
and `./gradlew check`. For a focused run:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :infrastructure:test --tests '*HexagonalArchitectureTest'
```

The suite imports complete compiled main outputs from `domain`, `application`
and `infrastructure`; missing/empty outputs fail. It rejects outward/framework
dependencies from inner layers, Android/UI dependencies from JVM infrastructure,
and cycles between layers. Compiled positive/negative fixtures exercise the same
rules. Existing URI values and IOException port failures remain allowed in
application. ArchUnit adds no production dependency. It does not prove code is
unused, import Android adapter bytecode, check within-layer class cycles or
replace Groma's map-integrity gate and behavioral/native/database tests.

- Follow TDD: write failing tests, implement, refactor.
- Keep commits small and focused; push incrementally for review visibility.
- Ways of working: [`development-ways-of-working.md`](backlog/docs/development-ways-of-working.md).
- Task preparation: [`prepared-task-template.md`](backlog/docs/prepared-task-template.md).
- Engineering skills: [`engineering-skill-compatibility.md`](backlog/docs/engineering-skill-compatibility.md).
- Focused agents: [roles and handoffs](backlog/docs/engineering-agents.md).
  The four project definitions in `.codex/agents/` target implementation, debugging
  and independent Standards/Spec reviews. Use native named-role dispatch where
  supported, or explicitly pass the selected role instructions with a bounded
  fresh-context handoff. Client support and context-cost limits are recorded in
  that guide.
- Testing strategy: [`testing-strategy.md`](backlog/docs/testing-strategy.md).
- Architecture guidelines: [`architecture-guidelines.md`](backlog/docs/architecture-guidelines.md).
- ADR rules: [`architecture-decision-rules.md`](backlog/docs/architecture-decision-rules.md).
- Diagramming guidelines: [`diagramming-guidelines.md`](backlog/docs/diagramming-guidelines.md).
