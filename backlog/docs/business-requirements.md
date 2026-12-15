# Business Requirements

This document is the business source of truth for Wacken Planner 2026. It is filled from `project.md` and clarified by user input. Requirements not stated or clearly clarified are listed under `Open questions` instead of being invented.

## Read Me First

Use this section for most tasks. Read deeper sections only when the active task touches that area.

### Current Product Scope

Wacken Planner 2026 is an Android app for one shared friend group to rate Wacken bands and prepare a conflict-aware festival schedule. The current implementation focuses on band import, band listing, band detail, 1-5 ratings with unrated state, local cache behavior, Supabase-backed lifecycle master-data sync, Supabase Auth, shared rating sync, and MVP2 schedule planning. MVP3 extends the product toward festival-field use with rating export, post-show real ratings, and stronger no-Wi-Fi operation.

The validated post-MVP3 direction keeps the product for one friend group and extends it from a Wacken-only planning app into a festival-over-time rating archive. Users can archive the completed active festival, add the next festival, reuse known bands across festivals, sync personal band rating history to Supabase, and prefill new festival planning ratings once from each member's established archive-sourced band rating. Current admin improvements make festival naming explicit, allow active-festival renaming, and add reviewed own-database band linking plus missing-field metadata enrichment from the existing band catalog for future festival imports. Reviewed online metadata and verified music-link lookup are implemented through the existing providers with explicit evidence review and confirmation.

### Current Implemented Capabilities

Release 3.0 implements the approved System/Ironline dark/Field Notes light native
presentation, labeled primary destinations and readable retained screen/review
flows. It preserves the 2.34 canonical rating lifecycle and 2.35 reliability work.
The current signed GitHub APK distribution, package and signing key are unchanged.
See the 3.0 scope and native validation below; outdoor/human usability remains
unmeasured where explicitly recorded.

Release2.35 is maintenance of the implemented2.34 lifecycle: bounded rating/schedule
and image networking, consistent errors, canonical identity/scoped projection
reuse and reviewed detail presentation. It removes an unused full CSV importer
while preserving the active reviewed workflow. Versioned architecture evidence
and its development gate add no product capability or rating-policy change.
The paired appearance/navigation implementation is described in the 3.0 section.

Release2.34 implements TASK-216–220 and aligned TASK-156/169/172: shared canonical band metadata plus each member's established
band rating; independent festival planning and after-ratings; copy established
ratings once on creation and promote nonempty after-ratings only on archive.
Missing after-ratings retain the prior band rating. Correcting an older archive
cannot overwrite a newer established source or existing festival planning snapshots.
See ADR-0016 and the signed lifecycle/upgrade validation report. TASK-214 records
final version/signature/rollout/publication evidence.

TASK-216 implementation increment: the active detail after-rating is now explicitly
scoped by member/festival/canonical band, including a synced durable reset. The
established personal band-rating store is separate and read-only to normal rating
edits. Additive migration retains legacy records and marks recovered festival
values for review where old resets cannot be reconstructed. TASK-217 implements
atomic once-only creation snapshots from each current member's established band
ratings, without exposing their private source history. Missing opinions remain
unrated; after-ratings start empty. Replays preserve later edits. Archive promotion
is implemented by TASK-218 as an authorized atomic server operation, including
source provenance, nonempty-only promotion, replay protection and a guard against
legacy status-only archive writes. New clients sync pending work first and publish
acknowledged archive/rating cache state together. Recovered lineup values require
explicit review before archive. Unsent edits from other devices remain pending
for archived correction; the server cannot inspect another device's offline data.
TASK-172 implements explicit own archived corrections with reviewed revision,
confirmation, atomic audit and conditional current-source update. Original dates
are retained separately from correction times; a separate cached audit CSV keeps
the normal ratings CSV contract unchanged. Archives remain read-only by default.
TASK-219 implements distinct established/planning/after context and an own cached lifecycle CSV v2. TASK-220 validates integrated lifecycle and signed legacy migration; final higher-code upgrade/publication evidence is recorded in TASK-214; approved additive database migrations are deployed before the APK.
TASK-156 adds pre-creation review of nonexact canonical identities and remembered
aliases, with optional explicit alias confirmation. Festival/aliases/lineup and
member planning snapshots commit together; conflicts require fresh review. The
published exact-name creation API remains compatible. No automatic fuzzy merge
or rating/history merge occurs.
TASK-169 adds explicit row review to the local five-file CSV workflow: new,
changed, removed and invalid data, unchecked defaults, final combined validation
and TSV/Room rollback. Unselected files keep their baseline. Active lineup removal
retains the catalog; ratings, history, metadata links and pending work remain.
Rotation retains decisions; no shared-source import API is introduced.

- Android band overview and detail screens, with generic Metal Battle placeholder entries hidden from rating lists.
- 1-5 band ratings with default unrated value of `0`, including clearing a prior rating back to unrated.
- Room local cache for fast app reads, offline continuity, and queued pending shared-data changes.
- Supabase Auth for user identity.
- Supabase Postgres/Flyway backend for central master data, group membership, and ratings.
- Supabase sync for bands, festivals, festival lineup entries, stages, performances, stage distances, food options, group ratings, and group schedule locks on app start, overview reactivation, manual sync, and close, with cached app data shown before lifecycle sync completes.
- CSV/TSV fallback import path for local/admin data work.
- Wacken-inspired overview/detail presentation with music links, imported metadata where available, and metal-themed sync feedback.
- Compact per-person star details on the band detail and schedule decision detail screens when shared group ratings are available.
- MVP2 group decision rules, conflict resolution, timeline generation, group-wide locked manual schedule choices, and Android schedule viewing for the current shared group.
- The canonical current shared group is named `Sofie and Dino`, and existing app users must be members so their ratings participate in MVP2 planning.
- Android share-sheet invite text for the single shared `Sofie and Dino` group, using provisioned Supabase accounts and no token/deep-link flow.
- Implemented MVP3 field-use capabilities include recording a separate local real post-show rating on band detail, exporting locally cached rating data to CSV from settings, and keeping cached/imported data usable without Wi-Fi during the festival.
- Implemented post-MVP3 festival archive and rating-history capabilities include a seeded active `Wacken Open Air 2026` festival, a manual Archive action on the active festival start screen, a no-active-festival archive state with read-only archived festival band lists and band detail screens, adding the next festival from a band CSV after archiving as a group-wide Supabase-backed festival, exact-name reusable band matching, explicit non-blank new-festival naming, active-festival renaming from Settings, reviewed own-database band linking for similar imported names, reviewed missing-field metadata proposal handling from existing catalog records, festival-specific planning ratings, synced personal band rating history, and planning-rating prefill from the user's established archive-sourced band rating.

### Current Non-Goals

- Multiple independent groups in the current version.
- New friend-invite, invite-token, or invite deep-link flows.
- Managing multiple upcoming festivals at the same time in the first post-Wacken version.
- Unrestricted edits to archived festival master data or another member's ratings.
- Automatic unreviewed fuzzy band merges or unreviewed metadata overwrites.
- Wacken website scraping and hosted scraping/import services.
- Play Store distribution before a later delivery phase.
- Business logic in Android UI, Activities, or Fragments.
- Android instrumentation tests beyond critical persistence and UI regression flows unless a future task makes them meaningful.

### Release 3.0 paired appearance and retained flows

The user approved Ironline dark / Field Notes light on 17 October 2026. The
[implemented design contract](release-3.0-design-contract.md) supersedes earlier
conflicting dark-only/icon-only/small-target guidance. TASK-204–212 implement and
validate native screens; TASK-213 owns the exact signed release and supported
upgrade. [Native validation](release-3.0-native-validation-2026-10-23.md) records
normal/narrow 200% TalkBack, keyboard, target, contrast and regression evidence.
Prototype approval does not establish physical festival usability.

Default System follows device appearance when no valid preference exists,
including supported updates from 2.35.1. Explicit Dark/Light stays device-local;
the header toggle selects the opposite explicit appearance. Both palettes share
proportional body type, geometry and 48dp interactive targets; light uses selective
serif headings. No account/backend appearance synchronization is introduced.

Bands, Schedule and Settings are labeled in that order with accessible selected
state. Current selection is a no-op; existing destinations retain context. Below
360dp at fontScale 1.5+, actions stack to keep labels intact. Detail/review Back and
external returns retain their initiating context. Sync/close and management stay
reachable; no-active festival and archived states explain available actions.

Wrapping lineup facts, search/filter and row context survive detail return and
recreation. Festival planning is primary; After the show is an independent
retained disclosure. Established opinion/history and group planning remain distinct.
Schedule filters/viewport/decision context retain actual stage/time/rating/lock,
tie, scratched and walking meaning; necessary calendar horizontal scrolling stays.
Settings groups administration beside band/music review. Reviewed identity,
source evidence and selected proposals survive recreation; term changes clear
stale approval. Only explicit existing approval applies missing-field changes.

Login/form/rename/import drafts and CSV/local reviews retain their safe existing
state; process loss requests reselection where needed. Archive confirms captured
festival and group-wide scope before atomic acknowledgement. Interrupted requests
and corrections require current-state checking/fresh review; recreation/restyling
never resubmits a write. Local/pending/shared/error outcomes use words and live
feedback. Android 15+ screen hosts fit system bars/cutouts/keyboard and paint their
exposed safe area using the selected palette.

ADR0016 remains authoritative: canonical metadata, member-specific established
opinion, separate selected-festival planning/after values, atomic one-time creation
snapshots, nonempty archive promotion and source-aware audited corrections.
No latest-event fallback, cross-member/festival overwrite, new provider,
auth/security contract or scheduling/rating policy is introduced.

Native automated real-service focus and agent image review are not a human
spoken-feedback study. No physical Switch Access, sunlight/glove/wet-screen or
one-handed observation was performed. These limits remain in release evidence;
there is no outdoor suitability or full accessibility-certification claim.

### Business Rules Index

| Area | Rules | Read when |
| --- | --- | --- |
| Ratings and group decisions | BR-001 to BR-021 | Rating, veto, effective rating, group decision, conflict resolution |
| Schedule timeline | BR-022 to BR-032, BR-073 to BR-074 | Scheduling, walking-time context, conflict alternatives |
| Festival data import | BR-033 to BR-046 | CSV import, Supabase master data, Room cache, admin data, band-only imports |
| Overview, detail, and app state | BR-047 to BR-072 | Wacken UI, metadata, music links, loading, sync feedback, settings, calendar schedule, returning to app context |
| MVP3 field use and export | BR-077 to BR-080 | Rating export, real post-show ratings, and no-Wi-Fi festival use |
| Post-MVP3 festival archive, personal rating history, and import administration | BR-081 to BR-117 | Festival lifecycle, archived festivals, reusable bands, personal band ratings, planning/after-ratings, archive promotion, active festival rename, reviewed band linking, metadata enrichment |

### Requirement Drift Markers

- Supabase Auth, Supabase Postgres, Flyway migrations, Room cache, and rating sync are now part of the implemented system.
- Older notes that describe authentication, backend sync, or production persistence as future-only must be treated as superseded unless a newer task or ADR says otherwise.
- `README.md` describes current setup and architecture. This file describes business rules, product scope, workflows, non-goals, and open questions.

## Requirement Boundary Rule

This document describes business behavior, terminology, outcomes, constraints, and externally meaningful rules.

It must not be read as approval to expose internal domain configuration, technical policy selection, infrastructure concerns, framework choices, or implementation details through public callers.

Preferred interpretation:

- Users and external systems provide business data through stable public contracts.
- The domain/application core owns business classification, policy selection, invariants, and rule execution.
- Public API changes, caller-provided domain policy, or externally configured business rules require explicit architecture approval.

Project-specific boundary notes:

- Business logic must not live in Android UI, Activities, or Fragments.
- Domain, application, infrastructure, and UI concerns must remain strictly separated.
- Business rules for ratings, vetoes, conflicts, walking-time context, and manual group choices belong in the domain/application core, not in UI or infrastructure code.

## Business goals

- Goal 1: Enable a group of friends to combine individual band preferences into one shared festival schedule.
- Goal 2: Prevent schedules that are confusing or unusable because overlapping performances are not handled clearly.
- Goal 3: Respect strong preferences, must-see ratings, vetoes, walking-time context, and manual group choices when producing the schedule.
- Goal 4: Make the final in-app schedule clear enough to use during the festival.
- Goal 5: Get the band rating feature working first so the group can begin scoring the lineup before final stage times are available.
- Goal 6: Support reliable festival data import so bands, stages, performances, distances, and food options can be planned from validated file-based CSV uploads.
- Goal 7: Present the band overview with a Wacken-inspired visual style so early rating feels like a festival lineup experience rather than a technical data table.
- Goal 8: Keep the rating workflow responsive and stateful so users understand when data is loading and can return to the same app context after switching apps or opening music links.
- Goal 9: Keep persistence backend-replaceable by treating MVP TSV storage as a backend-like source and using a local device cache for fast app reads.
- Goal 10: Let users take their ratings and festival experience data home by exporting ratings and recording the real rating after seeing a band.
- Goal 11: Keep the app useful at Wacken when Wi-Fi or mobile data is unavailable, as long as the needed festival and group data has already been cached or imported.
- Goal 12: Preserve festival history and personal band ratings over time so future festival planning can start from what each user already knows about bands they have seen.

## Product context

Product name: Wacken Planner 2026.

Wacken Planner 2026 is an Android application for Wacken Open Air 2026. It helps a group of friends rate bands and automatically compute a shared, conflict-aware festival schedule.

The app considers individual preferences, group veto rules, overlapping performances, stage distances where available, walking-time context, and group-wide manual schedule choices.

Target users:

- Primary user: festival attendee who rates bands and uses the generated schedule.
- Secondary user: one shared friend group planning a shared festival schedule.
- External system/user: Wacken line-up pages and validated CSV festival data sources for bands, stages, performances, distances, and food options.
- Admin/support user: admin who imports, reviews, validates, and updates festival data.

Business problem:

- Groups need a practical way to turn individual band preferences into one shared plan.
- Manually planning around overlaps, vetoes, and walking time is error-prone.
- Without schedule feasibility rules, the group may choose performances that cannot realistically be attended together.

Desired outcome:

- Users can rate bands on a shared 1-5 scale, with `0` reserved for unrated bands.
- The app can propose a shared schedule that respects decision rules, conflicts, walking-time context, and manual group choices.
- The final timeline is clear, day-based, and usable on Android during the festival.

Constraints:

- Primary platform is Android.
- Java and Gradle are required.
- Debug APK output is required for local installation.
- A web app is optional for MVP only if it significantly simplifies early delivery.
- Domain-Driven Design and Clean Architecture are mandatory.
- TDD is mandatory for new behavior.

Existing integration:

| System | Purpose | Direction | Notes |
| --- | --- | --- | --- |
| Wacken line-up website | Historical reference for possible future festival data discovery. | Inbound | Wacken website scraping is out of the current roadmap. Current and planned imports use validated CSV files instead. |
| Festival CSV files | Provide bands, stages, performances, distances, and food data. | Inbound | CSVs are uploaded through Android file selection. They must be validated for missing references, overlaps, and unknown stages once final stage and time data is available. |
| MVP TSV source | Acts as the current backend-like persistence source for imported festival data and ratings. | Internal source | The app caches data locally in Room and writes through to TSV files so the TSV source can later be replaced by a backend API without changing domain behavior. |
| Supabase Postgres | Central backend database for shared ratings and admin-managed festival data. | Backend | Schema is managed through Flyway migrations. Bands can be uploaded from the repository CSV through an idempotent backend import script. |
| External music metadata sources | Candidate source for missing band metadata after the own band database has been checked first. | Inbound | The reviewed metadata proposal framework is implemented. MusicBrainz is implemented for canonical artist candidates and official URL relationships that can propose Spotify or YouTube links. Wikidata is implemented for structured image, Spotify, and YouTube proposals from item claims. Wikipedia is implemented for neutral biography text and image proposals from linked or searched English Wikipedia page summaries when the artist identity is suitable for review. Spotify Web API is implemented as an optional configured provider for Spotify artist URL and image proposals. YouTube Data API is implemented as an optional configured provider for channel URL proposals. External data must be reviewed before saving and must not overwrite existing metadata automatically. |
| CI artifact storage | Stores downloadable APK artifacts. | Outbound | CI must produce a clearly versioned debug APK artifact. |

## Non-goals

- Non-goal 1: Do not make a web app the primary delivery target.
- Non-goal 2: Do not put business logic in Android UI, Activities, or Fragments.
- Non-goal 3: Do not build Play Store distribution before the later optional delivery phase.
- Non-goal 4: Do not implement UI tests where they are not meaningful; features start with domain tests and application tests.
- Non-goal 5: Do not support multiple independent groups; the app remains for one friend group.
- Non-goal 6: Do not build new invite-token, invite deep-link, or self-service group onboarding flows.
- Non-goal 7: Do not support multiple upcoming festivals at the same time in the first post-Wacken version.
- Non-goal 8: Do not permit unrestricted archived master-data edits or corrections to another member's ratings.
- Non-goal 9: Do not automatically merge fuzzy band matches or overwrite existing metadata without user review and confirmation.
- Non-goal 10: Do not build Wacken scraping or hosted scraping/import services. Local CSV review is covered by BR-034.

## Delivery roadmap

The delivery roadmap captures the planned or completed increments for the current application:

| Increment | Outcome | Status |
| --- | --- | --- |
| MVP 1 | Establish the Android foundation, CI, domain model, band listing, first-priority band ratings, initial lineup import, and unit test setup. | Not specified in `project.md` |
| MVP 2 | Enable one-group planning with a decision engine, conflict resolution, and timeline generation. | Not specified in `project.md` |
| MVP 3 | Improve festival-field usefulness with rating CSV export, post-show real ratings, and no-Wi-Fi cached operation. | Completed |
| Post-MVP3 | Archive completed festivals, add the next festival, sync personal band rating history, prefill future festival planning ratings from personal band ratings, and improve admin correction tools for festival names, reviewed band linking, and missing metadata. | Completed for archive and local admin-correction scope; reviewed online metadata integration planned |

Future production direction, not implemented:

- Free distribution through Play Store or an internal testing track.
- Web app, only if it significantly simplifies early delivery.
- Android instrumentation tests as a later-phase option for the QA suite.
- Multiple independent groups.
- Multiple upcoming festivals at the same time.
- Automatic unreviewed fuzzy band matching and alias management.

Release assumptions:

- MVP delivery produces a debug APK for local installation.
- CI artifacts are the MVP delivery target.
- CI must fail when required automated tests fail.

## Business capabilities

| Capability | Description | Priority | MVP |
| --- | --- | --- | --- |
| Band rating | Let users rate bands on the 1-5 preference scale, with `0` reserved for unrated bands. This is the first product priority. | Must | MVP 1 |
| Band listing | Show bands in a responsive Wacken-themed overview with alphabetical sorting by band name, rating, stage, time information when available, loading feedback when needed, and same-row music-link actions. | Must | MVP 1 |
| Band detail view | Show band details in a style inspired by the official Wacken band detail screen, with English biography when available, image metadata when available, editable own rating stars, read-only group member ratings when available, schedule information, and optional YouTube and Spotify links. | Must | MVP 1 |
| Initial lineup import | Import the current Wacken band list before final stages and times are available. Band-only imports must be visible and rateable. English biography and image metadata are meaningful UI inputs when available. | Must | MVP 1 |
| Festival data import | Import validated CSV files for bands, stages, performances, distances, and food options through Android file upload once final lineup data is available. Re-import updates festival master data while preserving user ratings. | Must | MVP 1 |
| Data review grid | Review local CSV additions/changes/removals and validity, explicitly accept rows and preserve rejected baseline data/opinions. Scraping remains out of scope. | Should | Release2.34 |
| One-group planning | Combine ratings from one shared friend group into shared decisions. | Must | MVP 2 |
| Friend onboarding text | Keep the existing Android share-sheet onboarding text for provisioned accounts in the one shared group. New invite-token, invite deep-link, or self-service onboarding flows are out of scope. | Should | MVP 2 |
| Decision engine | Decide whether the group should go, optionally go, or not go to a band. | Must | MVP 2 |
| Conflict resolution | Resolve overlapping performances according to the authoritative group rules. | Must | MVP 2 |
| Timeline generation | Generate a day-based shared festival timeline. | Must | MVP 2 |
| App navigation and settings | Keep primary actions compact and move secondary/admin actions into a settings page. | Must | MVP 2 |
| Calendar schedule view | Show the group schedule as a day-filtered calendar with fixed stages on the left and horizontally scrollable time columns across the top. | Must | MVP 2 |
| Manual schedule selection | Let the group choose an alternative act for a conflict and update the visible schedule result. | Must | MVP 2 |
| Schedule visual polish | Keep calendar, decision detail, and sync/startup feedback consistent with the Wacken dark heavy-metal presentation. | Must | MVP 2 |
| Walking-time schedule visibility | Apply the agreed MVP walking-time defaults and show movement time in the group schedule where known. | Must | MVP 2 |
| Rating export | Export all locally available band ratings to a CSV file from settings. | Must | MVP 3 |
| Post-show real rating | Let a user record a separate real rating after seeing a band, without changing the planning rating used for group scheduling. | Must | MVP 3 |
| No-Wi-Fi field mode | Keep cached lineup, band details, own ratings, real ratings, and generated schedules usable without Wi-Fi or mobile data after initial data is available. | Must | MVP 3 |
| Festival archive lifecycle | Archive the completed active festival, show archived festivals when none is active, and add the next festival after archiving. | Must | Post-MVP3 |
| Reusable band catalog | Store bands independently from festival lineups so the same band can appear across festivals. | Must | Post-MVP3 |
| Personal band rating history | Store and sync historical personal band ratings by user, band, festival, and created date. | Must | Post-MVP3 |
| Festival planning ratings | Store and sync editable per-festival planning ratings separately from personal band ratings. | Must | Post-MVP3 |
| Future festival rating prefill | Prefill planning ratings for known bands from the user's established archive-sourced band rating. | Must | Post-MVP3 |
| Festival administration | Require deliberate festival naming, allow active-festival display-name corrections, and keep festival identity stable when names change. | Must | Post-MVP3 |
| Reviewed band linking and aliases | Propose likely existing bands for new lineup names, let the user approve one match or no match, and store/reuse the existing band identity after confirmation. | Should | Post-MVP3 |
| Band metadata enrichment | Fill missing band picture, biography/text, Spotify, and YouTube metadata from the own band catalog first, then reviewed external sources when needed, without overwriting existing values automatically. | Should | Post-MVP3 |

## Domain context

The bounded context is `Festival Group Scheduling`.

In scope:

- Rating bands for Wacken Open Air 2026.
- Combining individual ratings into group decisions.
- Supporting one shared group for the current version.
- Resolving overlapping performances.
- Showing walking-time context between selected performances.
- Producing a clear day-based in-app timeline.
- Importing and validating festival data from CSV files.
- Post-MVP3: archiving a completed festival and adding the next festival after the archive.
- Post-MVP3: syncing personal band rating history and using it to prefill future festival planning ratings.

Out of scope:

- Play Store distribution for the MVP.
- Primary web application delivery.
- Multiple independent groups.
- New friend-invite, invite-token, or invite deep-link flows.
- Multiple upcoming festivals at the same time in the first post-Wacken version.
- Unrestricted edits to archived festival master data or another member's ratings.
- Fuzzy band linking and alias storage in the first post-Wacken version.
- Wacken website scraping and hosted scraping/import services.
- Business logic in Android UI components.
- Payment behavior and unrelated production messaging.

## Key workflows

### Workflow 1: Import festival data

An admin uploads CSV files through Android file selection. CSV file upload is the MVP and post-MVP3 import path.

```gherkin
Scenario: Import festival data from selected CSV files
  Given the admin has selected CSV files for bands, stages, performances, distances, and food
  When the import is started
  Then the app validates the selected files before updating festival master data
  And existing band ratings are preserved
```

```gherkin
Scenario: Festival import persistence fails
  Given the app already has usable festival master data
  When an Android CSV import fails while saving the new master data
  Then the previous master data remains usable in the local cache and TSV source
  And the app reports the failure without changing existing ratings
```

### Workflow 2: Rate bands

A festival attendee rates bands using the shared 1-5 scale.

```gherkin
Scenario: Rate a band
  Given a listed band with performance information
  When a user rates the band from 1 to 5
  Then the rating is available for group decision rules
```

### Workflow 3: Review band details

A festival attendee reviews band information in a detail screen inspired by the official Wacken band detail screen, with rating stars and optional music links.

```gherkin
Scenario: Review and rate a band
  Given a band is available in the lineup
  When a user opens the band detail screen
  Then the user sees band information, English biography when available, image when available, rating stars, schedule status, and optional YouTube and Spotify links when available
```

### Workflow 4: Browse the Wacken-themed band overview

A festival attendee browses the imported lineup in a visual overview inspired by Wacken styling.

```gherkin
Scenario: Browse imported bands
  Given bands have been imported
  When the user opens the band overview
  Then each band is shown in a responsive Wacken-themed overview sorted by band name
  And the user can see loading feedback if the list is not ready immediately
  And the user can open band details from the overview
```

### Workflow 4a: Return to the previous app context

A festival attendee can leave the app, open music links, and return without losing the Wacken Planner screen they were using.

```gherkin
Scenario: Return to the previous Wacken Planner screen
  Given the user is using the band overview or a band detail screen
  When the user leaves the app and later returns
  Then the same Wacken Planner screen is restored
  And no unrelated browser or new-tab screen is shown as the app context
```

### Workflow 5: Compute a shared schedule

The app combines group ratings, conflicts, walking-time context, and manual group choices to produce a timeline.

```gherkin
Scenario: Generate a conflict-aware group schedule
  Given a group has rated bands for a festival day
  And performances may overlap or require walking between stages
  When the schedule is generated
  Then the timeline respects group decision rules, conflicts, walking-time context, and manual group choices
```

### Workflow 6: Use the calendar schedule

The group reviews a clear per-day calendar schedule for use during the festival.

```gherkin
Scenario: View calendar festival schedule
  Given a shared schedule has been generated
  When a user views the daily calendar schedule
  Then each festival day is shown with hour lines
  And selected performances are shown as blocks with band, stage, and rating stars
```

### Workflow 7: Export ratings

A user exports rating data from settings so it can be reviewed outside the app.

```gherkin
Scenario: Export all locally available band ratings
  Given the app has locally available band and rating data
  When the user exports ratings from settings
  Then a CSV file is created through Android file sharing or saving
  And every locally known band is represented
  And planning ratings, real post-show ratings, group member ratings where locally cached, and schedule metadata are included where available
```

### Workflow 8: Record a real post-show rating

After seeing a band, a user records how good the performance really was.

```gherkin
Scenario: Rate a band after seeing it
  Given a user has opened a band detail screen
  When the user sets a real post-show rating
  Then the real rating is saved separately from the planning rating
  And the group schedule decision rules are not recalculated from the real rating
```

### Workflow 9: Use the app without Wi-Fi

During the festival, a user can keep using cached app data without a network connection.

```gherkin
Scenario: Use cached festival data offline
  Given the app has previously synced or imported festival data
  And the device has no Wi-Fi or mobile data connection
  When the user opens the app
  Then cached band details, ratings, real ratings, and group schedule remain usable
  And edits are saved locally and queued for later sync where sync is applicable
```

```gherkin
Scenario: Inspect and change a schedule conflict choice
  Given a selected performance has alternatives
  When a user opens the performance block detail
  Then the chosen act and all alternatives are shown with stage and rating stars
  And the user can select an alternative as the act the group is going to
  And the visible schedule result changes to that selection
```

### Workflow 10: Archive the active festival

A user archives the completed active festival so it remains available as read-only history and no longer drives the default planning workflow.

```gherkin
Scenario: Archive the active festival
  Given a festival is active
  When a user archives the festival
  Then the festival becomes read-only history
  And each member's final nonempty after-rating establishes their current personal band rating atomically with archive
  And a missing or reset after-rating retains that member's previous band rating
  And the festival's planning and after-ratings remain preserved with their context
  And it is no longer the active festival on the start screen
  And no archive confirmation is required in the first version
```

### Workflow 11: Add the next festival

After the active festival has been archived, a user can add the next festival and upload its lineup.

```gherkin
Scenario: Add a new festival after archiving the current one
  Given no festival is active
  When a user adds a new festival and uploads its lineup
  Then the new festival becomes the active festival
  And exact-name band matches reuse existing band records
  And unmatched band names create new band records
  And the lineup references canonical bands rather than copying their metadata
  And each applicable member's established band rating is copied once into their new festival planning rating
  And unknown personal ratings remain unrated and the new festival after-ratings start empty
  And the festival, complete lineup, and initial personal planning prefill are saved together
  And a failed submission leaves no partial new festival
  And retrying the same submission confirms its result without resetting later edits
```

### Workflow 11a: Rename the active festival

A festival admin can correct the active festival display name without changing the underlying festival identity.

```gherkin
Scenario: Rename the active festival
  Given a festival is active
  When the user changes the festival name from Settings
  Then the active festival display name is updated
  And the festival id, lineup entries, planning ratings, personal rating history, and schedule references remain linked to the same festival
```

### Workflow 11b: Link imported bands to existing bands

After a future festival lineup upload, a festival admin can review bands that may already exist in the app catalog under a slightly different name.

```gherkin
Scenario: Review and link an imported band
  Given an uploaded lineup contains "Any Given Day"
  And the own band database contains "Any given Day"
  When the user opens the Settings link-bands review table
  Then "Any Given Day" is shown with editable search text and likely existing matches
  And the user can approve a match or choose no match
  And only an approved match reuses the existing band identity, ratings, history, and metadata
```

### Workflow 11c: Enrich missing band metadata

A festival admin can fill missing band metadata after import while preserving existing golden-source data.

The dedicated Find music links action is available beside Link imported bands in
Settings/Admin for the active festival and in Band Links for one band. Festival
lookup is limited to that lineup's missing music fields. Editable search terms
do not rename stored bands. Reviews show identity, canonical channel/artist URLs,
clickable sources and verification rationale. Matching MusicBrainz/Wikidata artist
identifiers and an official website declared by both sources must corroborate
each proposed platform profile. A name, search rank or badge alone is insufficient.
Ambiguous namesakes require refinement; unresolved links remain empty. Explicit
approval alone fills missing golden-source fields through existing shared sync.
Existing links, ratings, history and lineup identity are retained. Cancellation,
offline use, source errors and rate limits preserve saved data and allow retry of
unfinished festival work without repeating completed reviews.

Refining an artist identifier immediately repeats lookup for that band only.
The review explains approval prerequisites and shows save/reject outcomes beside
the affected band, bringing the outcome into view without requiring a scroll
back to the top of a long festival review.
Unverified identities remain unavailable with a visible explanation and recovery
step. Evidence acknowledgement is enabled only after a verified selection;
clearing selection or changing search clears prior approval. Disabled review
controls must be visibly distinct from enabled ones.
Optional Spotify/YouTube provider warnings explain that the app maintainer
supplies build-time configuration and that no runtime setup exists in Settings.
Setup help is available before searching. Public MusicBrainz/Wikidata identity
checks remain available; provider configuration never substitutes for identity
verification or explicit approval.

```gherkin
Scenario: Fetch missing band metadata
  Given a band is missing picture, biography, Spotify, or YouTube metadata
  When the user runs metadata enrichment from Settings
  Then the app checks the own band database first
  And remaining missing fields can be proposed from configured external music metadata sources
  And the user can see which metadata enrichment tasks are done, still needed, or blocked by provider status
  And the user approves proposed metadata before it is saved
  And existing non-empty metadata is not overwritten automatically
```

### Workflow 12: Prefill planning ratings from personal band ratings

Future festival planning starts from each user's own historical band experience, while festival context stays editable.

```gherkin
Scenario: Prefill a new festival planning rating
  Given a user has an established archive-sourced band rating for Airbourne
  And Airbourne is uploaded in a new festival lineup
  When the new festival is created
  Then the user's planning rating for Airbourne is copied once from the established band rating
  And changing the planning rating does not change the established band rating
  And later source changes or creation retries do not refresh the copied planning value
```

### Workflow 13: Preserve personal band rating history

Seen ratings are historical personal band rating events with festival and created-date context.

```gherkin
Scenario: Rate the same band after seeing it at different festivals
  Given the user rated Airbourne after seeing them at Wacken
  When the user later rates Airbourne after seeing them at Rock am Ring
  Then both personal band ratings remain visible
  And each rating shows the festival and created date for reference
  And the established band rating remains unchanged while Rock am Ring is active
  When Rock am Ring is archived with a confirmed nonempty after-rating
  Then that after-rating becomes the established band rating with its source
  And a later correction of an older source cannot overwrite it
```

## Business rules

| Rule ID | Rule | Example | Priority |
| --- | --- | --- | --- |
| BR-001 | Ratings must use the 1-5 scale, with `0` reserved for unrated bands. | `1` means veto; `5` means must see; `0` means no rating has been given. | Must |
| BR-001a | A user can clear their own band rating back to unrated. | Clearing a previous score stores the local value as `0` and removes that user's explicit Supabase rating contribution for the band after sync. | Must |
| BR-002 | A rating of `1` means veto. | A band rated `1` by a user counts as a veto in group decision rules. | Must |
| BR-003 | A rating of `2` means OK or indifferent. | A band with max rating `2` is optional. | Must |
| BR-004 | A rating of `3` means like, fine to miss. | A band with max rating `3` can be selected unless vetoed. | Must |
| BR-005 | A rating of `4` means want to see. | A band with max rating `4` goes unless it has 2 or more vetoes. | Must |
| BR-006 | A rating of `5` means must see. | Any band with at least one `5` is preferred by the decision rules. | Must |
| BR-007 | If any group member rates a band `5`, the single-band decision is `GO`. | One must-see rating is enough to go. | Must |
| BR-008 | If the maximum rating is `4`, the single-band decision is `GO` unless there are 2 or more vetoes. | Two vetoes block a band whose highest rating is `4`. | Must |
| BR-009 | If the maximum rating is `3`, the single-band decision is `GO` unless there is any veto. | One veto blocks a band whose highest rating is `3`. | Must |
| BR-010 | Reserved for future use. | No active MVP2 lunch-window requirement. | Could |
| BR-011 | If the maximum rating is `2`, the single-band decision is `OPTIONAL`. | A group that is only indifferent may optionally attend. | Must |
| BR-012 | If the maximum rating is `0`, the band has no ratings yet and is treated as unrated. | A fully unrated band is not treated as vetoed. | Must |
| BR-013 | For overlapping performances, prefer any band with a `5`. | A must-see band wins over lower-rated alternatives. | Must |
| BR-013a | For schedule conflict resolution and alternatives, two performances count as overlapping only when their middle 30-minute windows overlap. | If two acts only overlap at the start or end of their full performance time, they can both appear in the schedule. | Must |
| BR-014 | If overlapping performances both have at least one `5`, choose the one that reduces travel time by being closest to the previous selected band or best positioned for the next selected band. | Between two must-see conflicts, choose the option that makes the route more feasible. | Must |
| BR-015 | If overlapping options only have ratings of `4`, choose the band with the most `4` ratings. | Two want-to-see ratings beat one want-to-see rating. | Must |
| BR-016 | If overlapping options with ratings of `4` tie, choose the band with fewer vetoes. | One veto beats two vetoes. | Must |
| BR-017 | If overlapping options with ratings of `4` remain tied, choose the shortest travel distance. | The closer stage wins after rating and veto tie-breakers. | Must |
| BR-018 | If overlapping options only have ratings of `3`, the result is `OPTIONAL` and the band with the most `3` ratings is chosen. | More like/fine-to-miss ratings decide optional choices. | Must |
| BR-019 | If overlapping options only have ratings of `2`, the result is `OPTIONAL`. | Indifferent choices do not become mandatory. | Must |
| BR-020 | An unrated band member rating defaults to `0`. | If someone has not rated a band, that missing rating is stored as unrated and does not count as a veto. | Must |
| BR-021 | If all overlapping options are vetoed, no performance is selected. | All-vetoed conflicts produce no selection. | Must |
| BR-022 | The schedule must show walking-time context between consecutive selected performances when known. | A move between stage groups shows 15 minutes; a move within a nearby group shows 5 minutes. | Must |
| BR-023 | Walking-time context uses walking minutes by default. | Known imported distances can be used; otherwise MVP nearby-stage defaults apply. | Must |
| BR-024 | Walking time may become a user setting later. | A future user can tune travel assumptions to their walking speed. | Could |
| BR-025 | Visible overlap marking may account for walking time between nearby performances. | If overlap plus required movement makes two visible acts impractical, the lower-rated visible act can be scratched. | Must |
| BR-026 | When choosing between equal `4`-rated options, prefer the one closest to the previous `5`-rated performance when distance context is available. | Travel proximity to a previous must-see band breaks the tie. | Must |
| BR-027 | Reserved for future use. | No active MVP2 requirement. | Could |
| BR-028 | Reserved for future use. | No active MVP2 requirement. | Could |
| BR-029 | Reserved for future use. | No active MVP2 requirement. | Could |
| BR-030 | Reserved for future use. | No active MVP2 requirement. | Could |
| BR-031 | Each timeline slot must show selected band, winner rating stars, stage, time range, walking time to next stage, and lost alternative with rating stars where applicable. | Users can understand the plan, why the winner was selected, and whether the closest rejected option is still worth considering. | Must |
| BR-032 | A lost alternative is the second-highest band: the performance that lost to the selected performance and could still be chosen manually if preferred. | If the winning band is not good enough, the user can inspect the runner-up. | Must |
| BR-032a | If the lost alternative tied the winner on all existing conflict criteria before the final input-order fallback, it must be marked as a tied alternative and shown first after the chosen act in decision details. | Users can see when the app chose between equal options rather than a clearly better winner. | Must |
| BR-033 | CSV import validation must detect missing references, overlaps, and unknown stages. | An imported performance cannot reference an unknown stage without validation feedback. | Must |
| BR-034 | Local CSV changes require identity and row review before applying. | Exact or unique case-insensitive canonical names reuse identity independently of file-local CSV IDs; unchanged existing lineup entries are skipped without individual linking. Exact spelling takes precedence and ambiguous case collisions stay for review. Internal-spacing differences, other similar names and cached confirmed aliases require an explicit existing-band or separate-band choice before calculating lineup changes; ambiguous matches never merge automatically. Show before/after and validity; default changes to unaccepted. Rejected rows retain baseline data. Invalid/duplicate/malformed or unresolved-identity rows cannot imply removals. Repeated effective lineups propose no changes and no-change completion writes nothing. Validate references and overlaps against the accepted combined data; a stale baseline or failure saves nothing. Rotation retains decisions. Local review does not write aliases or require internal IDs. No scraping or new remote import service. | Should |
| BR-035 | The initial lineup import may contain only bands before final stage and time data is available. | Early rating can start from a band list without performance times. | Must |
| BR-036 | The band rating screen should follow the official Wacken band detail style where practical, adding rating stars and optional YouTube and Spotify links. Unknown music links stay empty in the overview and detail screens; importing a band must not invent a channel or artist link. | Abbie Falls with no stored YouTube channel has no YouTube action; a band with a known channel retains its link. | Must |
| BR-037 | The current version supports one shared group, not multiple independent groups. | All ratings belong to "my group" for now. | Must |
| BR-038 | Multi-group support is deferred to next year. | Separate friend groups are not part of the current scope. | Must |
| BR-038a | Existing app users must belong to the `Sofie and Dino` shared group for MVP2. | Ratings from Sofie, Dino, and any existing signed-in users participate in one shared schedule. | Must |
| BR-038b | The MVP2 invite action must share onboarding text for the single `Sofie and Dino` group without secrets or token links. | A friend receives instructions to install the APK, sign in with a provisioned Supabase account, and sync ratings into the shared group. | Must |
| BR-039 | Reserved for future use. | No active MVP2 requirement. | Could |
| BR-040 | MVP CSV import must be file-upload based in Android, not paste-text based. | The user selects `bands.csv` and companion CSV files with the Android document picker. | Must |
| BR-041 | The import screen must show which CSV files were selected before import. | After selecting `bands.csv`, the screen shows the chosen file name. | Must |
| BR-042 | A reviewed local CSV import applies accepted master-data changes for bands, stages, performances, distances and food. | Unselected companion files retain data; a selected header-only file proposes explicit removals. Only the active lineup/performance scope changes; the canonical catalog and other festivals remain. Existing nonempty metadata/links are kept; accepted proposals may fill missing fields. Later shared sync may refresh local master data. | Must |
| BR-042a | A failed Android CSV import must leave the prior festival master data usable. | If any of the five master-data writes fails during import, the earlier TSV source files are restored and the Room cache transaction is rolled back before failure is reported. | Must |
| BR-043 | Re-importing festival master data must preserve existing ratings. | If a user rated 5th Avenue as `5`, importing updated CSV files must not erase that rating. | Must |
| BR-044 | Ratings are user/group preference data, not festival master data. | Updating lineup CSVs must not clear or overwrite rating records. | Must |
| BR-045 | Band-only imports must be visible in the band overview before performance times are available. | A Wacken lineup CSV without stages/times still shows bands for rating. | Must |
| BR-046 | Bands without performance data must be clearly marked as not scheduled yet. | A band imported without a performance shows `Not scheduled yet` and `TBA`. | Must |
| BR-047 | Native screens offer System, Ironline dark and Field Notes light using the approved paired design. | Missing/invalid preference follows device appearance; explicit Dark/Light persists locally and the header selects the opposite explicit mode. | Should |
| BR-047a | Daily-use/admin screens follow the paired design contract with shared hierarchy, readable native controls and retained state. | Both appearances provide wrapping essential text, accessible 48dp targets/focus/status and safe screen insets; restyling/recreation never replays business writes. Physical festival usability is not inferred from emulator validation. | Should |
| BR-048 | The Wacken-themed band overview must keep the rating workflow reachable. | Tapping a band card opens the band detail/rating screen. | Must |
| BR-049 | The band overview must feel responsive and must not leave the user staring at a blank or frozen screen. | If loading or rendering is not immediate, a loading indication appears quickly. | Must |
| BR-050 | The band overview must sort bands alphabetically by band name unless the user explicitly chooses another sort later. | 5th Avenue appears before Airbourne regardless of import order or performance time. | Must |
| BR-050a | Generic Metal Battle placeholder acts must be hidden from rating lists. | Imported entries whose names are generic Metal Battle placeholders, such as `Metal Battle` or `Metal Battle tba.`, are preserved in master data but are not shown in the band overview or counted in rating allocation summaries. Real named bands that only mention Metal Battle are not hidden by this rule. | Must |
| BR-051 | Band detail biography should prefer English source text when available and render it as readable text. | If `biography` and `biographyDe` both exist in imported source data, the detail screen shows the English text without raw HTML tags or entities. | Must |
| BR-052 | Band detail should show available band image metadata and must not show broken image placeholders. | If a band has a usable image URL, it is shown; missing, failed or undecodable images are hidden. Active and archived details retain their rating/festival context when image retrieval fails. Replaced or destroyed screens must ignore stale image results. | Must |
| BR-053 | Band detail layout should place the image and primary band controls together, with the explanation below, while remaining usable on phone screens. | Image is left and rating/stage/time/actions are right when space allows; narrow screens stack cleanly. | Must |
| BR-054 | Returning to the app must restore the user’s last Wacken Planner screen instead of showing an unrelated browser or new-tab state. | Returning from another app brings the user back to the same overview or detail screen. | Must |
| BR-054a | Returning from band detail must keep the selected overview band row visible after refresh. | A user opens Skyline, changes or reviews the rating, goes back, and sees the Skyline row instead of being moved to the top of the band list. | Must |
| BR-055 | External music links must not destroy or replace the app’s internal navigation state. | Opening YouTube or Spotify and returning restores the previous Wacken Planner context. | Must |
| BR-056 | Authenticated Supabase calls must renew expired access tokens when the refresh token is still valid. | Master-data sync and rating sync continue after normal JWT expiry; if refresh token renewal is explicitly rejected because the session is invalid, the local session is cleared and the user returns to login. If renewal cannot reach Supabase because the device is offline or the network fails, the local session is preserved so cached data remains usable. | Must |
| BR-056a | Login and authenticated sync failures must show consistent, privacy-preserving backend messages. | Prefer a nonblank string `message`, then `msg`; otherwise show the operation and HTTP status. Do not display raw malformed or unsupported payloads. Apply existing credential/token redaction to selected text. Display selection does not change authentication, session or retry decisions. | Must |
| BR-056b | Stalled rating/history/planning/schedule HTTP connections and inactive reads must report failure without losing pending edits or cached data. | Apply explicit connect/read timeouts and retain failed changes for retry. These per-I/O limits do not promise an overall sync deadline; multiple requests and the existing expired-JWT retry can extend the operation. Do not clear a valid cached session merely because transport failed. | Must |
| BR-056c | Rating lookup and its subsequent write must stay bound to the intended member. | If the signed-in member changes during legacy/planning/history rating lookup, reject the following request before writing under replacement credentials; retain pending work and ask the user to reopen the screen. Exact canonical-name addressing must not create bands or guess aliases. | Must |
| BR-057 | The signed-in app must sync Supabase master data, group ratings, and group schedule locks when the app starts or is reactivated without blocking cached app usage. | A user opening the app on a second Android device sees locally cached data immediately while Supabase refreshes in the background; when sync succeeds, shared festivals, lineups, group ratings, and manual schedule locks refresh without needing to force-close the first device. | Must |
| BR-058 | The app must provide a close action that attempts Supabase sync before closing. | Tapping close pushes local pending ratings and pulls group ratings before the app exits; if sync fails, local ratings remain available and the app stays open with a clear failure message. | Must |
| BR-059 | Sync operations must show clear Wacken/metal-themed feedback and prevent conflicting sync/close actions while in progress. | Startup, reactivation, manual sync, and close sync show visible progress instead of a blank or frozen screen. | Must |
| BR-060 | Band detail and schedule decision detail should show available per-person group ratings as compact read-only detail under the user's or candidate's main rating. | Detail screens can show each available person rating as small stars without changing the main editable rating workflow, while the band overview stays clean. | Should |
| BR-061 | Primary navigation exposes labeled Bands, Schedule and Settings destinations with accessible current state. | Existing destinations retain context; detail/review Back returns to its caller; narrow large-text actions reflow without shrinking targets. Sync/close and festival management remain reachable. | Must |
| BR-062 | Secondary and admin-style actions must live on the settings page. | Group/invite actions, lineup import, and manual sync are moved out of the primary overview action area and into settings. | Must |
| BR-063 | The group schedule must be shown as a day-filtered calendar. | The user chooses one festival day, and that view shows only that day's fixed stage rows, horizontally scrollable time axis, and performance blocks. | Must |
| BR-063a | The calendar schedule must use stage rows so overlapping or near-overlapping selected acts remain readable. Louder and Harder must be adjacent and shown before other stage rows when present. | If Louder, Harder, Faster, and Wackinger acts overlap, each act appears in its stage lane instead of being drawn on top of the others. | Must |
| BR-064 | Calendar performance blocks must summarize the selected act. | A block shows compact `HH:mm-HH:mm` time range as its first line, then band name and rating stars; the stage is provided by the stage row rather than repeated inside the block. | Must |
| BR-064a | The calendar time axis must keep hour markers clear and half-hour markers subtle. | The top axis labels only full hours, uses full vertical lines for hour columns across all stage rows, and uses a small notch with an unlabeled dotted vertical line across all stage rows for half-hour columns. | Must |
| BR-064b | Calendar performance blocks must visually highlight rating strength and skipped visible overlaps. | A 5-star selected act uses a gold border, a 2-star selected act uses a light grey border, other selected acts keep the red accent border, and a lower-rated visible block whose raw overlap plus walking time beyond the nearby-stage 5-minute allowance exceeds 15 minutes shows broad light diagonal scratch bands in the border color family. Equal ratings do not bar each other automatically. | Must |
| BR-065 | Opening a calendar performance block must show the conflict detail. | The detail shows the chosen act and all alternatives, with each band's stage and rating stars. | Must |
| BR-066 | A user can select an alternative as the act the group is going to for the visible schedule screen. | Choosing an alternative updates the local visible schedule result so that act becomes selected for that conflict. | Must |
| BR-067 | Manual schedule choices must not silently change the underlying rating rules. | Selecting an alternative changes the local visible schedule choice, but the original ratings and generated decision evidence remain visible. | Must |
| BR-068 | MVP2 manual schedule choices are group-wide locked overrides with offline-first local persistence. | A signed-in group member can lock a conflict winner for the shared group; the lock is saved locally immediately, queued for Supabase sync when offline, survives schedule regeneration and app restart, is shown with a lock icon, and remains until another group member changes or clears it. Ratings and generated decision evidence are not changed by the lock. | Must |
| BR-069 | Calendar schedule days must include late-night festival time through 02:00 before the next festival day starts. | A performance ending at 02:00 appears in the intended festival day view instead of being hidden by a midnight cutoff. | Must |
| BR-070 | Calendar schedule day headings must include the weekday name. | A day heading shows a weekday such as Monday or Tuesday together with the festival date. | Must |
| BR-071 | Schedule decision details must use the Wacken dark/metal visual scheme. | Opening a performance block shows chosen act and alternatives on a dark themed surface with readable light text and accent colors, not a default white dialog. | Must |
| BR-072 | Splash and sync feedback should use a stronger heavy-metal visual style. | Startup, reactivation, manual sync, and close sync feedback feel visually aligned with Wacken/metal branding rather than generic loading. | Should |
| BR-073 | MVP walking-time defaults must include named nearby-stage groups. | Harder, Faster, and Louder are 5 minutes apart from each other; Headbangers Stage and W:E:T Stage are 5 minutes apart from each other; travel between these groups or to other stages defaults to 15 minutes unless the stage is the same. | Must |
| BR-074 | The group schedule must show walking time between consecutive selected acts when known. | If the group moves between nearby stages in the same walking group, the schedule shows 5 minutes; if it moves between stage groups, the schedule shows 15 minutes. | Must |
| BR-075 | The group schedule can locally hide barred overlapping acts. | A user can toggle the schedule view so visible blocks and decision-detail candidates marked as barred/scratched because they lose an overlap to a higher-rated visible act are hidden without changing ratings, generated decisions, manual choices, persistence, or sync data. | Must |
| BR-076 | The group schedule can locally hide acts at or below a selected star threshold. | A user can choose an inclusive threshold such as 2 stars, and visible blocks plus decision-detail candidates rated at or below that threshold are hidden without changing ratings, generated decisions, manual choices, persistence, or sync data. | Must |
| BR-077 | MVP3 settings must provide a CSV export for all locally known bands and ratings. | The export contains one row per locally known band and includes stable band identity, display name, planning rating, real post-show rating, available group member ratings, stage/date/time where known, and schedule status where known. | Must |
| BR-077a | Context and lifecycle export must keep personal and festival ratings distinct. | Active/archive detail labels member, festival ID/name, established source/time, planning and selected after-rating without another-festival fallback. Detail writes remain bound to the opened festival. A separate own lifecycle CSV v2 preserves missing versus reset, canonical links, retained/deleted/renamed festival context, historical recorded dates, established/archive time and correction times. Detached history remains exportable. Existing nine-column and correction-audit CSV contracts remain unchanged; shared scheduling uses selected planning only. | Must |
| BR-078 | A festival after-rating is separate from its planning rating and the established personal band rating. | Planning5 and after3 belong to one user/festival/band; the group schedule uses planning5 and the established band rating changes only through archive promotion or an eligible correction. | Must |
| BR-079 | Real post-show ratings use the same visible 1-5 scale with `0`/empty as unrated. | A band not yet seen has no real rating; setting or resetting the real rating must not clear the planning rating. | Must |
| BR-080 | The app must remain useful without Wi-Fi or mobile data after festival data has been cached or imported. | A user at Wacken with no connection can open cached lineup, band detail, ratings, real ratings, settings, and group schedule without being logged out only because Supabase cannot be reached; changes are stored locally and queued for later sync when sync is supported. | Must |
| BR-081 | The app supports multiple festivals over time. | Wacken can be archived after completion, and a later festival such as Rock am Ring or Rock im Park can be added for new planning. | Must |
| BR-082 | Only one festival can be active at a time. | The active festival is the default start screen and editable planning workflow. | Must |
| BR-083 | The start screen shows the active festival when one exists. | The active festival band list is shown by default with an Archive action at the top. | Must |
| BR-084 | If no festival is active, the start screen shows archived festivals and an add-festival path. | After Wacken is archived, the user sees historical festivals and can add the next festival. | Must |
| BR-085 | A festival can be manually archived by a user. | Archiving marks the active festival as historical without requiring confirmation in the first version. | Must |
| BR-086 | Archived festival data is read-only by default. | Explicit own-rating correction mode may save a correction with audit under BR-116; it does not reopen the festival or permit editing other members. A separate confirmed delete action may remove the festival under BR-105b. | Must |
| BR-087 | A new festival can be added after the active festival is archived. | The first post-Wacken version does not manage multiple active or upcoming festivals at the same time. For signed-in users, adding a festival writes the festival and lineup through to Supabase so it is visible group-wide after sync. | Must |
| BR-087a | Adding a festival is a complete operation. | The festival, deduplicated canonical lineup, required new catalog bands and applicable members' planning snapshots from established personal band ratings are saved together. A failed save leaves no partial festival/catalog/prefill. Existing metadata and history survive. | Must |
| BR-087b | An interrupted creation can be confirmed safely. | Retrying the same name and lineup after an uncertain result confirms the completed creation without duplicating it or resetting later rating edits. Existing archived festival identities cannot be reactivated by adding another festival. | Must |
| BR-088 | The app remains for one friend group only. | Multi-group support, new invite flows, invite tokens, and invite deep links are out of scope. | Must |
| BR-089 | Bands are stored independently from festivals. | A band such as Airbourne exists once in the band table and can appear in multiple festival lineups. | Must |
| BR-090 | Festival lineups link festivals to bands. | Uploading a festival lineup creates festival-band entries and links them to band records in the shared Supabase model, then refreshes the local Room cache. | Must |
| BR-091 | Current festival imports reuse exact or unique case-insensitive canonical names automatically. | Case-only changes never create a duplicate catalog band or require an individual link. Already-present unchanged lineup entries are skipped. Preserve canonical names, metadata and rating identity. Exact spelling takes precedence; ambiguous case collisions remain for review. The published legacy exact-name creation API remains compatible. | Must |
| BR-092 | Non-case spelling differences, ambiguous identities and remembered aliases require explicit confirmation. | After automatic exact/unique case-insensitive canonical reuse, TASK-156 proposes remaining identities before creation; confirming reuses identity and may remember an alias. No match creates a new catalog band before linking. Cancel writes nothing. Conflicting aliases cannot be silently reassigned. Repeated canonical choices yield one lineup entry without merging metadata, opinions or history. The old exact-name API remains compatible. | Should |
| BR-093 | Ratings are personal per user. | Each user's ratings belong to that user. The one friend group's schedule still combines personal planning ratings. | Must |
| BR-094 | Personal band ratings sync to Supabase. | A user's overall opinion of a band is synced for backup, cross-device continuity, and future festival prefilling. | Must |
| BR-095 | Festival planning ratings sync to Supabase. | Planning ratings are per user, festival, and band, and are used for group schedule decisions. | Must |
| BR-095a | A pending planning rating with a missing remote festival must remain recoverable. | Sync identifies its stored festival, band, and value without discarding it. The user may explicitly move an intended Wacken 2026 rating only when Wacken is active and no local or remote rating for that user and band would be overwritten. Alternatively, a second confirmation may discard only the displayed unchanged pending rating; other pending changes and synced ratings remain. Failed checks and cancellation keep the rating pending. | Must |
| BR-096 | Personal band ratings and festival planning ratings are independent. | Changing a festival planning rating must not change the personal band rating. | Must |
| BR-097 | Festival context can override personal preference for planning. | A user may personally rate a band low but set a high planning rating for one festival because of special context, such as a final show. | Must |
| BR-098 | After-ratings belong to a user, festival and canonical band, with retained history. | Wacken and Rock am Ring assessments remain separate, with original event dates and context; the final current after-rating, not a stale older edit event, supplies archive promotion. | Must |
| BR-099 | The current personal band rating is established from an archived festival after-rating with source provenance. | Editing an active festival planning or after-rating cannot change it; it is not derived from every latest history event. | Must |
| BR-100 | New festival planning copies each applicable member's established personal band rating once. | Known band rating4 seeds that member's planning4; absent values stay unrated. Later band changes and creation retries do not refresh existing planning edits. | Must |
| BR-101 | Prefilled planning ratings remain editable for the active festival. | Editing the prefilled planning rating affects only that festival's planning decision and does not change personal band history. | Must |
| BR-102 | Retained festival ratings remain visible with context. | Historical planning ratings remain inspectable while the festival is retained. Personal band rating events keep their values, dates, and festival-name context even after explicit festival deletion. | Must |
| BR-103 | Adding a new festival requires an explicit non-blank festival name. | The add-festival screen starts with an empty name field and blocks creation until the user enters a real name. | Must |
| BR-104 | The active festival display name can be corrected from Settings. | A typo in the active festival name can be fixed without archiving and re-adding the festival. | Must |
| BR-105 | Renaming the active festival must preserve festival identity. | Changing `Summer Breeze` to `Summer Breeze 2027` does not change the festival id, lineup entries, planning ratings, personal rating history, or schedule references. | Must |
| BR-105a | Active festival lifecycle changes are group-wide. | Archive status and rating promotion under BR-113 commit together server-side before cache acknowledgement. Rename preserves identity. Failure/offline use keeps cached data and pending work, reports the error and never claims a partial archive succeeded. | Must |
| BR-105b | A group member may explicitly delete an active or archived festival. | Confirmation identifies that the group-wide deletion removes the festival, lineup, planning ratings, performances, and schedule decisions. Central bands and other festivals remain. Personal rating events retain values, dates, and the deleted festival name. A denied or failed remote deletion keeps the local festival intact; successful sync removes it from other devices and it is never automatically recreated. | Must |
| BR-105c | Performances and schedule decisions belong to a festival. | The active schedule includes only that festival's performances and locks. Deleting one festival cannot remove or expose another festival's schedule. Legacy schedule records belong to Wacken Open Air 2026. | Must |
| BR-106 | Imported bands with non-exact names can be reviewed against the own band database. | `Any Given Day` can be searched against existing `Any given Day` before accepting it as a new separate band. | Should |
| BR-107 | Fuzzy or manual band linking requires user approval per band. | The review table shows the imported band, editable search text, a candidate selector, and a no-match option; no automatic merge occurs. Approval shows progress without blocking native input or duplicating an in-flight write across recreation. Failed or unconfirmed work remains visibly unresolved. | Should |
| BR-108 | A user-confirmed band link reuses the existing band as the golden source. | After confirming `Any Given Day` maps to existing `Any given Day`, an authenticated atomic per-band operation changes that festival lineup entry to the existing band and returns a durable, replayable acknowledgement. Only after acknowledgement does Room replace its lineup row. Canonical metadata and ratings/history stay attached to their existing band identities; the operation never merges or reassigns them. If a target is already in the lineup, or source-specific festival ratings, after-ratings, or schedule performances need review, the operation reports a conflict and preserves the lineup. Only persisted acknowledgement may show the canonical target in band detail or exclude the imported entry from unresolved review after reopening/restart. Failure keeps the entry unresolved. | Should |
| BR-109 | No match is a valid band-linking outcome. | If none of the proposed candidates are correct, the imported band remains a separate band without blocking the rest of the import review. | Should |
| BR-110 | Metadata enrichment checks the own band database before external sources. | If a missing Spotify link is already present on a confirmed existing band, that value is used before any online lookup. | Should |
| BR-111 | External metadata enrichment may fill missing fields only after review. | MusicBrainz, Wikidata/Wikipedia, Spotify, or YouTube candidates are shown for approval before picture, biography, Spotify, or YouTube fields are saved. | Should |
| BR-112 | Existing non-empty band metadata must not be overwritten automatically. | A band with an existing biography keeps it when enrichment finds another biography unless a future reviewed replace flow explicitly permits replacement. | Must |

TASK-246 / release3.1 remains in progress. The native Halestorm crash and
off-thread progress/failure/recreation behavior are covered by new device
regressions. Atomic server persistence, durable linked context and resolved-review
exclusion still require the proposed architecture correction; these requirements
must not be reported as implemented or release-ready yet. See
[the linking safety proposal](release-3.1-linking-safety-proposal.md).

## Data and terminology

### Domain ownership implementation (TASK-250)

The first ADR0027 ownership slice introduces explicit application interfaces for
catalog, accepted opinion reads, festival lifecycle/facts and group generation,
with internal-access checks under [ADR0028](../decisions/0028-incremental-application-context-boundaries.md).
This refactor preserves public outputs and whole-transaction creation/archive/
correction behavior. It implements no new rating policy: current deployed-style
promotion and retained planning snapshots remain until TASK-253–255 deliver the
accepted lifecycle changes. Remaining flat-package seams are inventoried in README.

### Accepted next rating decision (TASK-248; implementation pending)

The **Domain clarity, rating review and release quality** milestone distinguishes
overall band opinion, festival intent and performance assessment. TASK-248's
[decision package](domain-rating-ownership-proposal.md) captures the requested
automatic initialization of missing opinions and individual/bulk review of
differences before existing opinions change. Direct own overall editing and
accepted-opinion-only creation snapshots are covered by TASK-253–255.

The owner selected the standard logical ownership, latest-source ordering,
per-row bulk conflict outcomes and correction/provenance rules on 5 December 2026,
as recorded in [accepted ADR0027](../decisions/0027-rating-language-and-context-ownership.md).
Concrete downstream package/API/persistence changes still need scoped approval.
The accepted direction is future work, not implemented capability. It replaces
BR-099/113's unconditional archive overwrite with initialize-if-missing and
propose-if-different, and extends BR-116 with proposal/direct-source protection.
The existing rule rows describe the deployed ADR0016/0017 lifecycle until the
replacements are implemented and reconciled here. Preserved legacy values must
not be retroactively reinterpreted as pending proposals.

### Approved lifecycle rules (ADR-0016; pending implementation)

| Rule ID | Business rule | Example / explanation | Priority |
| --- | --- | --- | --- |
| BR-113 | Archive promotes each member's final nonempty festival after-rating to their personal band rating atomically. | Band4 → festival planning5/after3 → archive preserves5/3 and establishes band3; next festival planning starts3. | Must |
| BR-114 | Missing/reset after-ratings retain established band ratings. | No after-rating never replaces a known band rating with planning or zero. | Must |
| BR-115 | Rating roles are isolated by user, festival and canonical band identity. | Editing one festival never changes another festival's planning/after-rating or another member's opinion. | Must |
| BR-116 | Archived corrections preserve audit and respect current source provenance. | Explicit own planning0–5/after1–5 correction reviews the current revision and confirms before saving. Target, immutable old/new/actor/time audit and any eligible established opinion update commit together. Original event dates remain separate from correction time. Only a still-current festival source updates the band rating; planning/older-source corrections cannot promote or refresh later planning snapshots. A stale review fails; uncertain results replay safely. Audit context survives festival deletion and has a separate CSV export. | Must |
| BR-117 | Legacy migration preserves data and makes uncertain provenance explicit. | Retain original/unknown dates and pending work; do not invent dates or promote active festival results as archived outcomes. | Must |

All BR-113–117 are Must requirements. Revised BR-078/086/087a/092/098–100/105a
above describe the same approved2.34 target; current runtime gaps are tracked in
TASK-216–220 and TASK-156/169/172.

| Concept | Description | Important fields | Invariants |
| --- | --- | --- | --- |
| Festival | A music festival event planned or archived in the app. | Name, status, optional date range | Exactly one festival can be active at a time in the first post-Wacken version. |
| Archived festival | A completed festival kept for historical reference. | Festival, lineups, performances, planning ratings, personal band rating events | Data is read-only; a separate confirmed action may delete the festival. |
| Band | A musical act that can appear at one or more festivals. | Stable identity, canonical name, optional English biography, optional image metadata, optional music links, optional aliases where approved | Exists independently from festival lineups. Exact name matching reuses a band in the first post-Wacken version; reviewed fuzzy/manual linking can reuse the band in later admin workflows. |
| Festival lineup entry | A relationship between a festival and a band. | Festival, band, uploaded festival-specific display name | Must reference one festival and one band. |
| Band link candidate | A possible mapping from an uploaded festival-specific band name to an existing band. | Uploaded name, editable search term, candidate band, confidence or match reason where available, decision | Must be approved by the user before the lineup is relinked. No match is valid. |
| Metadata enrichment proposal | A proposed missing metadata update for a band. | Band, field, proposed value, source, source URL where available, user decision | May fill only blank fields unless a future reviewed replacement workflow explicitly allows overwriting. |
| Performance | A scheduled band appearance at a festival. | Festival, band, stage, time range | Must reference known festival, band, and stage data. |
| Stage | A festival podium or location where performances happen. | Name or identifier | Must be known before performances can reference it. |
| Distance | Travel information between stages. | From stage, to stage, walking minutes by default | Used to show walking-time context and support tie-breaking. |
| User | A festival attendee who can rate bands. | Supabase user identity, display label where available | Can provide personal band ratings and festival planning ratings; missing ratings default to `0` unrated. |
| Group of friends | The single shared group for the app. | Fixed friend group membership | Group decisions use all member planning ratings; multiple groups and invite flows are out of scope. |
| Festival planning rating | A user's intent to see a band at one festival. | User, festival, band, value, sync status | Must use the 1-5 scale with `0` unrated; used for group schedule decisions; independent from personal band ratings. |
| Personal current band rating | A member's established opinion carried between festivals. | User, canonical band, value, source festival/event or explicit legacy provenance, established time | Updated on archive or eligible source correction; never a shared rating column on the canonical band. |
| Festival after-rating | A member's assessment of one festival performance. | User, festival, canonical band, current value, sync status | Independent from planning and the established band rating; only a nonempty final value is promoted on archive. |
| Personal band rating event | Historical assessment/edit context. | User, band, festival reference where known, value, original created date, sync status | History is retained; latest edit time alone does not establish the reusable current band rating. |
| Food option | Imported festival food master data. | Name and optional location metadata | Preserved for future planning but not active in MVP2 schedule behavior. |
| Schedule | A conflict-aware festival plan. | Day, slots, selected performances, alternatives, walking time | Must respect decision rules, conflicts, walking-time context, and manual group choices. |
| Timeline slot | One visible item in the daily schedule. | Selected band, stage, time range, walking time, lost alternative | Must be clear enough for in-app timeline display. |
| Festival master data | Imported lineup data used for planning. | Festival, lineup entries, stages, performances, distances, food options | Can be replaced by a successful CSV re-import for the active festival. Must not include user ratings. |
| User rating data | Personal user rating data. | User identity, festival, band, rating value, created date where applicable | Must be preserved when festival master data is updated. |
| Band overview row | Visual representation of a band in the overview. | Band name, schedule status, effective rating, optional music-link actions | Must open band details, support the rating workflow, and keep same-row actions clear. |

## Business object model

| Object | Responsibility | Relationships |
| --- | --- | --- |
| Festival | Provides the planning and archive context for one event. | Contains lineup entries, stages, performances, distances, food options, planning ratings, and personal band rating events. |
| Band | Represents an act that users can rate and potentially attend across festivals. | Has festival lineup entries and performances; receives personal band rating events and festival planning ratings. |
| Festival Lineup Entry | Represents a band appearing at one festival. | Belongs to one festival and one band. |
| Band Link Candidate | Represents a reviewed possible link between an imported lineup name and an existing band. | Is produced from the own band database first and becomes effective only after user approval. |
| Metadata Enrichment Proposal | Represents reviewed missing metadata found from the own database or configured external sources. | Updates the golden-source band only after approval and does not automatically overwrite existing values. |
| Performance | Represents when and where a band plays at a festival. | Belongs to a festival, a band, and a stage; may overlap other performances. |
| Stage | Represents a festival location or podium. | Has performances; has distances to other stages. |
| User | Represents an attendee participating in planning. | Provides ratings; may belong to a group. |
| Group | Represents the single friend group making shared decisions. | Contains users and their festival planning ratings; produces group decisions. Multiple independent groups and invite flows are out of scope. |
| Festival Planning Rating | Represents a user's intent to see a band at one festival. | Belongs to a user, festival, and band; feeds decision rules. |
| Personal Band Rating Event | Represents a user's personal assessment of a band after seeing or rating it. | Belongs to a user and band, and can reference a festival; latest by created date supplies future planning prefill. |
| Schedule | Represents the selected day-by-day plan. | Contains timeline slots, selected performances, alternatives, and walking-time context. |
| Timeline Slot | Represents a selected schedule entry. | Shows performance, travel time, and the lost alternative. |
| Food Option | Represents imported festival food master data. | Reserved for future planning behavior. |
| Festival Master Data | Represents imported source data for the festival. | Is updated by CSV import; excludes ratings. |
| Band Overview Row | Represents a visible, tappable band summary. | Opens band detail and displays effective rating, schedule status, and optional music-link actions. |
| Settings page | Represents secondary app actions and operational controls. | Contains group/invite, import, and manual sync actions. |
| Rating export | Represents a generated CSV snapshot of locally available band and rating data. | Is created from cached app data and can be shared or saved through Android. |
| Calendar schedule day | Represents one selected festival day in calendar form. | Contains stage rows, a horizontal time axis, and time-positioned performance blocks, including late-night festival time through 02:00 before the next festival day starts. |
| Performance block | Represents a selected scheduled act in the calendar view. | Shows time range, band, rating stars, and opens the conflict detail; the stage is provided by the row label. |
| Manual schedule choice | Represents a group-locked selected act for a conflict. | Overrides the visible selected act for that conflict without changing ratings or generated decision evidence. |
| Walking-time segment | Represents movement time between consecutive selected schedule entries. | Uses known stage distance data or MVP walking-time defaults and is shown in the schedule where known. |

## Future domain events

No domain events are specified in `project.md`.

| Event | Meaning | Notes |
| --- | --- | --- |
| None specified | No business-significant domain events are defined in `project.md`. | Add events only when future requirements need audit, integrations, notifications, projections, or reporting. |

## Reporting or audit needs

Developer release-quality requirement (approved 2026-10-28, ADR0025): provide
an HTML testing dashboard using Allure for attributable automation results and
a Backlog.md document per release candidate for test evidence, manual checklist,
defects, retests and explicit owner acceptance. Coverage must expose untested
criteria and missing/skipped evidence. Green automation does not imply human
acceptance. This is delivery tooling, not an Android app feature; implementation
is tracked by milestone Testing dashboard and the linked
[approved contract](testing-dashboard-proposal.md).

TASK-257 implements the initial three executable Cucumber examples for planning
rating/listing, invalid input and archive start state. The
[historical BDD reconciliation](bdd-evidence-reconciliation.md) explicitly retains
missing and partial coverage; no claim of complete business coverage is made.

TASK-261 adds portable local/CI automation evidence and an index of retained suite
attempts, source identity and missing current results. Stage-only evidence is
labelled where assertion details are unavailable. This collection layer does not
establish release readiness or human acceptance.

TASK-262 adds the local HTML case catalog and Backlog criterion coverage view,
including unmapped/manual/not-run states, changed mappings and historical gaps.
Test count is kept separate from business acceptance coverage.

TASK-263 adds Allure case detail and retained attempt history with explicit
source/origin, measurements and unavailable-value labels. Current-source views
do not inherit passes from older revisions; retries preserve earlier failures.

TASK-264 implements unique release-candidate test documents from signed APK and
clean build evidence, including an initially unexecuted human checklist. Refresh
preserves human sections and older candidates; no real candidate or acceptance
is implied by the format template. Final product-specific checks remain on
TASK-266 even though reusable report tooling can be delivered independently.

TASK-265 implements explicit human outcomes, idempotent linked Backlog defects
and fresh-artifact retests while retaining original failures. TASK-266 provides
a readiness check and exact-report owner decisions with named risk deferrals;
the first real candidate/human rehearsal and unfinished product/BDD prerequisites
remain outstanding. Fixture tests do not constitute human release acceptance.

Owner scope clarification, 2026-10-28: future product-dependent TASK258–260 and
the final TASK266 candidate rehearsal belong to the domain/release-quality
milestone. Testing dashboard work adds missing BDD for implemented behavior and
an explicit per-test level/feature inventory. TASK267 adds 23 application-component
cases plus two real system/API contract scenarios, retaining the original three
examples. No future domain/rating policy is implemented by this testing work.
TASK268 adds the source test/check inventory, reviewed per-source/per-test feature
and level mappings, explicit unclassified/stale/suite-only states, and the
feature-by-level matrix. BDD/framework/style, environment/build variants and test
level remain separate dimensions; counts never establish full feature acceptance.

MVP3 adds a lightweight reporting need: users can export a CSV snapshot of locally available band and rating data from the settings screen.

The current output format is a day-based in-app calendar schedule. Printable export is outside the active MVP2 scope.

Post-MVP3 adds historical reference needs: archived festivals must remain readable, and personal band rating events must show band, festival, rating, and created-date context so a user can understand how their opinion changed over time.

## Edge cases

- A band has any `5` rating.
- A band with maximum rating `4` has 2 or more vetoes.
- A band with maximum rating `3` has any veto.
- Overlapping performances include multiple bands with `5` ratings.
- Overlapping must-see performances have different travel impact from the previous or next selected band.
- Overlapping performances with ratings of `4` tie on count.
- Overlapping performances with ratings of `4` tie on count and veto count.
- A group member has not rated a band.
- Walking time makes a visible overlap impractical.
- All overlapping options are vetoed.
- CSV data contains missing references.
- CSV data contains overlaps.
- CSV data references unknown stages.
- CSV re-import changes existing festival master data after ratings already exist.
- CSV re-import removes a band that has an existing rating.
- CSV file selection is incomplete or a selected file cannot be read.
- Band import exists before any performances are available.
- Band overview data loading or rendering takes longer than expected.
- The user taps repeatedly while the band overview is still loading.
- The user leaves the app and returns while on overview or detail.
- The user opens YouTube or Spotify and then returns to Wacken Planner.
- Imported band metadata contains English and German biography text.
- Imported band metadata has no image, no biography, or missing music links.
- Scraped website data proposes a change that the user wants to reject.
- A user exports ratings while offline.
- A user exports before all group member ratings have synced.
- A band has a planning rating but no real post-show rating.
- A user resets a real post-show rating without changing the planning rating.
- The app starts with no network and no locally cached festival data.
- The app starts with no network after a successful previous sync/import.
- A user archives the active festival and no active festival remains.
- A user tries to edit an archived festival in the first post-Wacken version.
- A user tries to add a new festival without entering a festival name.
- A user corrects the active festival display name after the festival was created.
- A user uploads a new festival lineup after archiving the previous active festival.
- An uploaded lineup contains a band whose name exactly matches an existing band.
- An uploaded lineup contains a similar but not exact band name, such as a suffix or alias.
- A user reviews multiple likely matches for an uploaded band and chooses one.
- A user reviews likely matches for an uploaded band and chooses no match.
- A band is missing picture, biography, Spotify, or YouTube metadata.
- An external metadata source proposes a value for a field that is already present on the band.
- A known band has no personal band rating history when added to a new festival.
- A known band has an established archive-sourced band rating that should seed a new festival planning rating once.
- A user changes a prefilled planning rating because festival context makes the band more or less important to see.
- A user rates the same band after seeing it at more than one festival.
- Two personal band rating events have different created dates for the same band.

## Resolved out-of-scope decisions

These topics are intentionally out of scope unless a future task explicitly reopens them:

- Final Wacken running-order schema changes beyond the current documented CSV contracts.
- Wacken website scraping.
- Scraped-data ingestion and hosted import review; local CSV review is implemented under BR-034.
- Multi-group support and unspecified future group identity modeling.
- New self-service friend invites, invite tokens, or invite deep links.
- New festival date/time-format decisions beyond values supplied by uploaded festival data.
- Audit history, owner/admin-only permissions, or richer reset flows for group-wide manual schedule locks.
- Unrestricted edits to archived festival master data or another member's ratings.
- Managing multiple upcoming festivals at the same time in the first post-Wacken version.
- Automatic unreviewed fuzzy band merges.
- Automatic overwrites of existing band metadata from external sources.

## Open questions

No active open questions are currently recorded. Real post-show rating sync is no longer open; it is part of the post-MVP3 personal band rating history scope.
