# TASK-285 scanner evidence review

Approved scope: the owner explicitly approved existing band matching with a
required match-or-separate choice before local CSV import and harness recovery.
Product source reviewed at `21cfdb3` on `codex/task-285-csv-summary`.

The candidate was generated outside the repository at
`/private/tmp/wacken285-groma-reviewed-candidate.json`. Its architecture, pins
and exceptions compare equal to the preserved baseline. All 111 component IDs,
353 owned sources, authored relationships and 14 flows remain unchanged. Two
disposable scans create no components and preserve semantic repeatability.
No map structure, authored claim, source ownership or layout was edited. Source
and composition review confirms that local CSV review still owns staging and
validation, the existing matcher owns suggestions, and Android supplies choices.
The README Mermaid workflow now shows the explicit identity decision.

## Exact duplicate disposition

Replace constructor group
`16e3432b5da5abc51a75e1e030e84e5b5e6092983d9e07670fea5a1236315e7e`
with
`c9d8e011284f296f6e5fc9a79004be41dfa940b15091c487c4d5e38206e7db2d`.
Its 13 members are preserved in the baseline's exact review entry. Only the CSV
constructor signature/body changes: it now also binds the published
`BandCatalog.Snapshots` capability. The other 12 member identities are unchanged.
These are dependency-injection/null checks for independently owned use cases,
not repeated identity or rating policy. Retain the reviewed separate constructors;
extracting a generic base constructor would couple unrelated responsibilities.
There are still 92 duplicate groups. No blanket duplicate exception is added.

## Exact scanner diagnostics and coverage

All compiler-warning categories and counts remain unchanged. The first candidate
added an Object-to-String inference warning at CSV display-name resolution; a
typed loop removed it before acceptance. Real JDK21 compilation, ArchUnit,
JVM/BDD tests, Android lint and both APK build variants pass.

The pinned scanner explicitly reports that project dependencies/generated sources
are absent from its analysis and that deferred method references are not calls.
Review only these existing informational facts for the added source operations:

| Diagnostic | Before | After |
| --- | ---: | ---: |
| JAVA_METHOD_REFERENCES | 250 | 253 |
| JAVA_MISSING_EXTERNAL_TYPES | 5073 | 5127 |
| JAVA_UNRESOLVED_CALLS | 11736 | 12053 |

Category occurrence counts remain 4, 1 and 4 respectively; no new category is
accepted. These limitations do not override the real compiler or ArchUnit gate.
Coverage minima increase from 2891/1758/15209 to 2940/1769/15570 for operations,
tokenized operations and invocations. No coverage reduction is accepted. All
other duplicate reviews, diagnostic limits, pins and the two historical stale-row
exceptions remain unchanged. Future count growth still requires investigation.

## Rebase integration review — 15 December 2026

After rebasing the 3.0.4 branch onto current `main`, the pinned candidate was
generated outside the repository with Bun 1.4.3. Two disposable scans created
zero components and refreshed 117 each. Architecture semantics, scanner pins,
and exceptions compare equal; the candidate has 117 components, 359 owned
sources, 14 flows, and 94 duplicate groups.

The exact constructor group changes from
`c9d8e011284f296f6e5fc9a79004be41dfa940b15091c487c4d5e38206e7db2d` to
`f2fad40a618d8db5283972a3857030d043ce3f210bd97931e7b553e48006e2d1`.
TASK-246's confirmed-link repository changed the constructor signatures for
`LinkImportedBandUseCase` and `ReviewImportedBandLinksUseCase`. The 13 members
remain independently owned services; their repeated constructor assignment and
null validation is wiring boilerplate, not shared band-linking policy. Keep the
constructors separate, with no generic base class. The old `c9d8` group and the
main-branch `b528` group are resolved or changed and removed from the current
baseline. No blanket duplicate allowance is added.

The updated source produces these exact informational scanner facts:

| Diagnostic | Prior accepted | Current candidate |
| --- | ---: | ---: |
| JAVA_METHOD_REFERENCES | 253 | 141 |
| JAVA_MISSING_EXTERNAL_TYPES | 5127 | 5210 |
| JAVA_UNRESOLVED_CALLS | 12053 | 12295 |

Occurrence counts remain 3, 1, and 4 respectively; all compiler-warning
categories and counts remain unchanged. These changes do not alter ownership,
authored relationships, flows, pins, or exceptions. The exact candidate and
snapshot are retained outside the repository at
`/private/tmp/wacken-csv-rebase-candidate.json` and
`/private/tmp/wacken-csv-rebase-candidate.json.snapshot.json`.
