# Stacked main integration architecture evidence

TASK-275 / PR17 integrates the user-authorized preceding stack at `66f2230`.
The accepted baseline last changed at `229682d6`; this reconciliation changes
diagnostic and duplicate review evidence only. It imports no future domain-branch
source or architecture baseline and does not change architecture or scanner policy.

## Architecture and source review

The pinned outside-repository proposal and snapshot were generated at
`/private/tmp/wacken-stack-integration-baseline.json` and its `.snapshot.json`.
Their architecture semantic object, tool/scanner/reader pins and exceptions compare
exactly equal to the accepted baseline: 96 components, 299 uniquely owned sources,
13 flows, unchanged containment, authored descriptions, relationships and scenarios.
Both clean scans preserve all ownership and authored meaning. No Groma map file
was edited. There is no changed map responsibility or collaboration to render;
existing rendered-map reviews remain the evidence for the unchanged map.

Only two main-source files differ from that accepted source: BandLinkReviewActivity
retains an in-flight link operation across recreation, and MainActivity removes
two obsolete scroll-target calls. Source inspection confirms the linking screen
still composes ReviewImportedBandLinksUseCase and LinkImportedBandUseCase; the
application/domain ownership and repository composition are unchanged. This review
does not claim fresh device behavior or replace the stack's Android CI gates.

## Exact duplicate dispositions

There remain 83 groups; 81 exact identities and their dispositions are unchanged.
The baseline records complete member file/symbol identities for both replacements.

| New identity | Replaced identity | Token/source review and disposition |
| --- | --- | --- |
| `31efe9c589ef962b92e14fca53b5a8cb3cbf6d1b47e13a2b5c72f69a9f9e3c12` | `f4d5dd9f4eac842647f592748e3ab46906986544b687d366eae298be2740896d` | Same similar pair: BandLinkReviewActivity.content and BandMetadataReviewActivity.content. The linking screen's Back lambda changes only `finish` to `onBackPressed`, retaining the busy-operation guard. Headings, scroll/column construction and distinct refresh/cancel interactions retain separate identity-link and missing-metadata responsibilities. Keep screen-owned layout with existing shared theme primitives. |
| `1f3e817e8ff2e6d4ead7ef80d6bc723aa5bcb7b5a5214a19f498dd62e11baa13` | `cff67dd19a31e192b60220fa2fec2a9c00d971bc7b86f757e8fb11b06b0ea617` | PendingLink.notifyUi joins the four existing retained observer owners: metadata Session, CSV State, sign-in SignInState and music Session. All five normalized bodies are exactly `Runnable $0 = changed; if ($0 != null) $0.run()`. Keep the detachable observer local to each operation lifecycle; a shared event bus would add coupling without sharing business behavior. |

No additional stale-row or isolated-component exception was accepted. The two
historical TASK228 stale authored arrows remain exactly unchanged.

## Scanner diagnostic investigation

| Metric | Accepted | Reviewed current |
| --- | ---: | ---: |
| Operations | 2457 | 2466 |
| Tokenized bodies | 1515 | 1519 |
| Invocations | 12580 | 12601 |
| Override warnings | 259 | 262 |
| Missing external symbol/package facts | 4470 | 4481 |
| Unresolved calls | 9620 | 9636 |

The pinned scanner explicitly selects main source roots, without dependencies,
generated declarations or framework callback binding. None of the 299 scanned
sources is under qaTest. The added QA source set is therefore not the cause.

A controlled disposable clone of the same integration source restored only
BandLinkReviewActivity to its accepted `229682d6` contents. Fresh observations
then returned override warnings to 259 and missing external facts to 4470;
unresolved calls became 9619. Thus the retained linking change contributes all
three override warnings, all eleven missing external facts and seventeen
unresolved calls; the two removed MainActivity calls account for the remaining
minus one unresolved fact and minus two invocations versus the old baseline.
The new override locations are BandLinkReviewActivity lines 83, 85 and 90:
onRetainNonConfigurationInstance, onBackPressed and onDestroy. Their superclass
is Android Activity, absent from the scanner classpath. Source review traces the
added Handler/Looper, Activity lifecycle and executor interactions. These are
investigated scanner limitations, not evidence that the actual Android compiler
failed or succeeded. Every other diagnostic category/count and all 228 deferred
method references remain unchanged.

## Validation and limits

The original CI report reproduces the exact two unreviewed duplicate identities
and three diagnostic increases above. The pinned proposal runs two fresh scans
in a disposable clean clone and proves repeatability without accepting a baseline.
The accepted update preserves pins, semantics and exceptions, replaces only the
two reviewed identities/dispositions, and updates exact observed coverage and
diagnostic values. It grants no generic diagnostic allowance or future exception.

Commands use Bun 1.4.3 and the existing verified Groma cache:

```sh
bun scripts/architecture/verify-groma.mjs --propose-baseline /private/tmp/wacken-stack-integration-baseline.json
bun test scripts/tests/groma-gate.test.ts
bun scripts/architecture/verify-groma.mjs
git diff --check
```

Fresh results on 7 December 2026: all 27 gate fixtures pass (zero failures);
the normal pinned gate exits zero with no errors and two repeatable scans
(created zero, refreshed 96 each), reporting 96 components, 299 owned sources,
13 flows and 83 duplicate groups. Whitespace validation passes. Independent
JSON assertions confirm identical architecture, pins and exceptions and exactly
81 preserved duplicate identities. The remaining warnings are the two historical
TASK228 arrows and the explicitly investigated scanner categories above.
Results are also supplied for TASK-275 notes. Actual Android compile/native,
database and release gates remain separately required by their existing scope.

README impact: none, because no setup, commands or implemented behavior change.
Business requirements impact: none, because this reconciles diagnostic evidence.
Diagram impact: none, because all architecture semantics remain unchanged.
ADR impact: none, because no new architectural decision or boundary is introduced.
