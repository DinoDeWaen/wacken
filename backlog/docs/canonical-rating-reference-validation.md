# Canonical rating reference validation

TASK-251 · 5 December 2026

The initial complete workflow is production `RatingStateSync`: canonical pull →
member edits assessment → canonical push → acknowledged local operation → full
pull. `SupabaseRatingStateClient` retains server `band_id`; scoped references
survive biography/image/music changes independently of reviewed metadata equality.
The server's existing RPC verifies festival lineup and authenticated ownership.

## Compatibility and limits

No wire, database, Room, grants or persisted pending payload changed. Existing
exact-name creation and explicit reviewed aliases remain in place. Only a
successful full pull installs the session reference map; foreign owners and
ambiguous references fail before cache publication. Initial/unresolved pending
work uses the existing unique exact-name lookup. Session restart loses the
reference map, so durable offline IDs and canonical renaming remain unmigrated.
Room, planning, history, current-opinion and lineup ports retain name-based
compatibility keys. No identifier/schema migration is proposed; conditional AC5
is satisfied without a rollout or migration approval claim. ADR0018's explicit
alias selection and ADR0027's ownership/independence decisions remain applicable;
no new architectural decision or user-facing behavior policy is introduced.

## Review and reproduction

Characterization preceded production changes. New contract tests failed for
missing reference types/API before implementation. The production read/edit/write
regression failed before CanonicalRemote was introduced. An independent review
found the first adapter-only path was unused in production; it was connected to
sync and re-reviewed with no remaining important findings. The review explicitly
confirmed the session-only boundary is an adequate initial slice for AC3.

Run from the task checkout with JDK21:

```sh
./gradlew :application:test :domain:test :application:qaTest :infrastructure:test :app:testDebugUnitTest :app:lintDebug -Dorg.gradle.java.home=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home
bash scripts/verify-rating-state.sh
```

Both passed on the task sources. The disposable PostgreSQL/PostgREST gate passed
reset/replay, RLS, owner isolation, denied outsider/archived edits, reviewed aliases,
metadata/rating preservation, rollback, correction races and the integrated
lifecycle. Docker was initially stopped; starting Docker and rerunning passed.
No shared/production database was modified.

For a reproducible source-level manual check, open RatingStateSyncTest's
`pulledCanonicalReferenceSurvivesMetadataEnrichmentThroughProductionSync`: a real
sync pulls stable-band, then edits the same band with changed metadata. Its fake
transport rejects a name-based write, so only reuse of the pulled canonical key
can pass. SupabaseRatingStateClientTest verifies a canonical read/write payload,
missing-ID failure, ambiguous lookup, scope and exact operation acknowledgement.
These are automated adapter/domain checks, not human device acceptance or release
approval. No UI changed in this slice.

README records the session boundary and remaining seams. Groma co-owns the two
small reference values with the existing canonical-band responsibility; existing
rating sync/client responsibilities describe their actual production collaboration.
Test mappings associate identity and scoped assessment coverage without claiming
complete feature acceptance. Final architecture baseline/check results follow in
the task notes.

Final verification: domain66/66, application164/164, infrastructure33/33,
BDD26 executed with5 excluded controls, Android262 passed with16 fixture skips;
Android lint passed. The pinned Groma gate passed with100 components,
317 owned sources,13 flows and83 reviewed duplicate groups; two disposable scans
created zero components. The old afterRatings/currentRatings duplicate group
ceased matching after the canonical bridge was extracted. No new duplicate
groups, pin changes or exceptions were accepted. Scanner warning categories and
counts stayed unchanged; unresolved-source facts increased with the new Java
references. The two authored collaboration rows use real source calls. Allure
inventory mappings were updated only for the three reviewed unit test sources.
