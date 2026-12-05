# Prepared-task pilot: historical TASK-216 example

Historical observation: **5 December 2026, Europe/Brussels**. TASK-272 rehearses
preparation and verification of one application-isolation example from completed
TASK-216. It preserves TASK-216's CLI acceptance criteria and history in
[fixtures.json](agent-workflow-pilot/fixtures.json). The fixture records Git baseline
`3ec48a866c968db98c742e396145887f54bd0fd0` and full-file SHA-256 digests of the
actual working-tree sources, including uncommitted changes. This is retained
historical evidence, not current authorization for implementing TASK-216 again.

## Outcome and boundaries

Given `me/old=4` and `friend/new=5` for the shared band, when `me` rates the active
`new` festival after-rating as `3`, then `me/new=3`, `me/old=4`, `friend/new=5`, and
exactly three scoped records exist. These independent expected values match
`FestivalAfterRatingIsolationTest.givenAnotherFestivalAndMemberWhenAfterRatingChangesThenOnlyTheSelectedKeyChanges`
in `application/src/test/java/be/wacken/planner/application/FestivalAfterRatingIsolationTest.java`.
The fixture records that source and `application/build.gradle` byte hashes.

This test uses application fake repositories. It does not assert preservation of
planning or established ratings, SQL/RLS, Room, sync, native controls, signed
upgrades or release behavior. Those claims retain their own required checks.
No runtime code, production implementation, new architecture decision or required
development gate is introduced by this pilot.

ADR-0016 `## Status` records explicit 17 October 2026 approval through TASK-215.
`### Concepts and ownership` and `### Active festival` constrain the example to
member/festival-scoped values. Reusing the approved design within scope does not
authorize a new persistence strategy or ownership change.

## Reproduce the fixed experiment

From the repository root:

```sh
python3 backlog/docs/agent-workflow-pilot/run.py
python3 backlog/docs/agent-workflow-pilot/run.py > /private/tmp/wacken-pilot-current.json
```

The standard-library runner prints JSON to stdout and writes only temporary source
copies, which it removes automatically. It accepts no arbitrary packet inputs.
It is a fixed experiment, not the validator considered by TASK-273. Retained raw
output is [results.json](agent-workflow-pilot/results.json); reruns produce a new
observation without rewriting it. Timestamps vary. Changed source hashes are
reported as historical manifest drift; each synthetic fresh case is rebuilt from
current copied bytes. Do not interpret that synthetic freshness as refreshing the
historical packet, approval or manual review.

The runner checks required fields, full-file hashes, exact Markdown headings,
selected business table rows and the presence of every required manifest path.
It checks a missing-field probe, an absent-heading probe and required-ADR deletion.
The retained run returned `INVALID_FIELDS`, `MISSING_HEADING_OR_ROW` and
`INCOMPLETE`, respectively. All five case outcomes matched expectations:

| Fixture input | Expected and observed | Consequence |
| --- | --- | --- |
| Current temporary source copies with complete current digests | `FRESH` | Read current selected rules and inspect scope before use. |
| Append one newline to the temporary business source after hashing | `STALE` | Inspect current canonical content, reread affected sections and repair through CLI. |
| Delete required ADR manifest entry from a copied packet | `INCOMPLETE` | Recover current ADR, scope and approval evidence before use. |
| Retain completed TASK-216's historical label with matching bytes | `HISTORICAL_NOT_CURRENT_AUTHORIZATION` | Keep historical evidence; prepare any new task against current sources. |
| Matching digests, but propose overwriting `friend/new` and `me/old` when changing `me/new` | Technical `FRESH`; **MANUAL_REJECT** | Matching bytes establish integrity, not approval or acceptable behavior. |

For the last row, the pilot author manually read ADR-0016 `### Active festival`:
“Editing/resetting either cannot change the other role, another festival or the
current band rating.” Its ownership table also scopes festival after-ratings by
user/festival/band. The fixture retains the manual reviewer, observation date,
source, heading, excerpt and rejection. The script **does not infer this semantic
verdict**; it reproduces the retained human-reviewed verdict beside its independent
technical result. A future source change requires new manual review.

## Declared reading routes and measurements

The stages compared are refinement/plan and verification/review/delivery of the
same narrow example. Each selected section is counted once across those stages;
no implementation stage or hypothetical discovery rereads are added. These are
**declared text-load proxies**, not actual agent consumption, measured token usage,
latency or a controlled contributor study. Character count divided by four is only
an arithmetic proxy. UTF-8 bytes are separately recorded.

Both routes retain the same mandatory documents and selected sections. The exact
path, heading, row selection, applicable rule and full-file digest are in the
fixture manifest; per-source character and byte counts appear in raw results.

| Source selection, identical for both routes | Exact selection |
| --- | --- |
| AGENTS and README | Entire files, starting `# Agent Instructions` and `# Wacken Planner 2026`; conservative entry-point reading. No nested instruction applies to these application/test and documentation paths. |
| Workflow and guardrails | Entire `development-ways-of-working.md` and `agent-execution-guardrails.md`. |
| Testing and quality | Entire `testing-strategy.md` and `technical-quality-guidelines.md`. |
| Skills and review | Entire `engineering-skill-compatibility.md` and `code-review-checklist.md`. |
| Architecture approval and delivery screening | Entire `architecture-guidelines.md`, `architecture-decision-rules.md` and `delivery-governance.md`. |
| Business requirements | `## Read Me First`, `### Workflow 8: Record a real post-show rating`, `### Approved lifecycle rules (ADR-0016; pending implementation)`, and BR-078/079 rows under `## Business rules`. The historical-looking lifecycle heading is preserved exactly; current implemented-capability/status paragraphs govern interpretation. |
| ADR-0016 | `## Status`, `### Concepts and ownership`, `### Active festival`, `### Archiving`, `## Validation`. |

The ordinary route uses those canonical sources directly. The prepared route adds
the canonical JSON packet projection and the entire prepared-task template,
including its freshness checks. Neither route drops mandatory reading. The packet
projection is explicitly defined in `run.py`; it includes packet content, source
manifest, skill identities and snapshot metadata. Historical CLI output and the
fixture harness are excluded from that projection and not hidden in the totals.

Selected installed skills are reported separately and loaded equally by both
routes: Superpowers **7.0.1** `writing-plans` and
`verification-before-completion`. Their installation paths and current hashes are
in the fixture. They support the two measured stages. No TDD implementation load
is claimed because this experiment adds no product behavior. Wacken skill routing
and approval rules continue to govern actual implementation.

| Retained measurement | Characters | UTF-8 bytes | Characters / 4 proxy |
| --- | ---: | ---: | ---: |
| Same mandatory selection | 170,100 | 170,204 | 42,525 |
| Same selected skill loads | 13,915 | 13,981 | 3,478.75 |
| Ordinary total including skills | 184,015 | 184,185 | 46,003.75 |
| Prepared fresh total including skills, packet and template | 196,015 | 196,189 | 49,003.75 |
| Prepared additional packet/template load | 12,000 | 12,004 | 3,000 |
| Repair example: additional selected business-source reread | 21,062 | 21,080 | 5,265.5 |

The prepared route adds about **6.5%** to this conservative fresh-use proxy.
Repair rereading is separate, not included in the fresh-use total. Its single-source
reread estimate does not quantify CLI repair effort or prove all repairs cost the
same. No fabricated full-business-document baseline or assumed repeated discovery
reading inflates the ordinary route.

Excluded from both routes: code entrypoint contents, CLI output, discovery reads,
Groma guide/tool output, hashes/computation overhead, chat/system instructions,
actual agent token totals and elapsed time. The author actually consumed source
excerpts, CLI output and code while building this experiment; those discovery
reads are not represented as a clean A/B route run. The runner reads bytes to
compute counts; that is not proof an agent understood or consumed those tokens.

## Application verification boundary

The template's focused entry point is valid against the current Gradle setup:

```sh
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :application:test --tests '*FestivalAfterRatingIsolationTest'
```

`application/build.gradle` finalizes `test` with
`jacocoTestCoverageVerification` at 70% full-application instruction coverage.
The focused class can pass while the overall command fails coverage; report both
rather than suppress the finalizer. A complete application run preserves that gate:

```sh
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :application:test --rerun-tasks
```

The current working-tree application run stopped at `compileTestJava` with four
errors in the pre-existing, untracked `AtomicBandLinkingUseCaseTest.java`.
It references the absent `ImportedBandLinkGateway` and a four-argument
`FestivalLineupEntry` constructor. No tests ran in that attempt.

A disposable `git archive` of committed source
`4a4862f88188b413164396ade4bac299cfe499da` was extracted into
`/private/tmp/wacken-agent-workflow-baseline`. The same full application command,
with `--no-daemon --max-workers=2`, passed there, including the coverage finalizer.
JUnit XML reports 163 tests across 33 suites, with zero failures, errors or skips.
The selected isolation class contributes five passing tests.
The historical isolation test source matches the fixture hash in both locations.
This establishes execution against that committed snapshot. The current working
tree retains the recorded compilation failure. No database or device claim follows
from this application run.

Reproduce the committed-source check in a new disposable directory with
`git archive 4a4862f88188b413164396ade4bac299cfe499da | tar -x -C <directory>`.
Run the full application command there with Java 21 and
`ANDROID_HOME=/Users/dino/Library/Android/sdk` on this machine. Inspect
`application/build/test-results/test/TEST-*.xml` alongside the command exit code.

## Decision, ownership and refresh

Recommend the **manual path** for now. Objective checks demonstrated stale-byte,
missing-entry and heading/field detection, but this single example demonstrates no
reading savings and cannot decide scope or approval. Keep TASK-273 conditional;
no new required validator or gate follows from this report.

The manual path is to read current AGENTS and the CLI task; compare each manifest
file with `shasum -a 256`; confirm exact headings and current affected rules; inspect
ADR status, approval evidence and scope; repair stale/missing packet entries through
`backlog task edit`; then assign, inspect, plan, test and deliver using existing
Wacken gates. Read `Read Me First` and relevant business sections in both routes.
Matching hashes never replace the semantic/approval review.

Repository maintainers own the prepared template and this example/runner. Refiners
own current task packets; plugin maintainers own installed skill contents, with
repository maintainers owning skill routing. Refresh affected task manifests when
source bytes, criteria, approval scope or selected installed skills change. Plugin
upgrades trigger routing review. Preserve this historical fixture and raw results;
create a separately dated observation for future measurements. Broader tasks can
require broader business reading under AGENTS. A representative single task and
text proxies cannot establish general savings or avoided-error rates.

README impact: none, because this report adds optional pilot evidence without
changing setup, public behavior, architecture or required commands.

Business requirements impact: none, because rating behavior and product scope are
unchanged.

Diagram impact: none, because no responsibility, runtime boundary or relationship
changes.

ADR impact: none, because this is evidence under the existing accepted model and
introduces no architecture or required test-strategy change.
