---
id: TASK-275
title: 'CHORE: Enforce Backlog task lifecycle with an executable agent harness'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-06 08:56'
updated_date: '2026-12-07 13:17'
labels: []
dependencies: []
modified_files:
  - scripts/tests/test_backlog_harness.py
  - scripts/backlog_harness.py
  - .codex/hooks.json
  - backlog/docs/backlog-harness.md
  - backlog/decisions/0028-backlog-agent-lifecycle-harness.md
  - AGENTS.md
  - backlog/docs/agent-execution-guardrails.md
  - README.md
  - .github/workflows/ci.yml
  - testing/test-map.json
  - tools/testing/package.json
  - tools/testing/package-lock.json
  - tools/groma/architecture-baseline.json
  - backlog/docs/stacked-merge-architecture-review-2026-12-07.md
  - testing/README.md
  - scripts/tests/test_android_smoke_runner.py
  - scripts/verify-android-smoke.sh
  - >-
    backlog/archive/tasks/task-13 -
    US-014-Band-detail-rating-screen-with-music-links.md
  - >-
    backlog/archive/tasks/task-141 -
    US-Export-all-band-ratings-CSV-from-settings.md
  - >-
    backlog/archive/tasks/task-276 -
    US-014-Band-detail-rating-screen-with-music-links.md
  - >-
    backlog/archive/tasks/task-277 -
    US-Export-all-band-ratings-CSV-from-settings.md
  - backlog/config.yml
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Agents currently bypass the explicit Backlog.md workflow. Add an executable harness so task context, progress, file tracking and completion evidence are checked throughout authorized work. All task reads and mutations must use the Backlog CLI. Preserve unrelated dirty work. Scope includes supported enforcement integration, negative regression tests, installation and limitations; no product behavior changes.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given no assigned In Progress task and implementation plan, when implementation is attempted through the harness, then it is rejected with a Backlog CLI recovery command.
- [x] #2 Given active work, when files change or a checkpoint is reached, then the harness checks live Backlog task state and requires changed-file tracking through the CLI.
- [x] #3 Given missing acceptance, validation or required approval evidence, when completion is requested, then the harness rejects completion without claiming semantic approval.
- [x] #4 Automated positive and negative tests cover missing, malformed, stale and bypass attempts; unsupported enforcement surfaces are explicitly documented.
- [x] #5 README documents setup, use, verification and enforcement limitations; canonical documentation impacts and validation evidence are recorded in Backlog.
- [x] #6 Architecture significance is assessed and explicit approval of significant workflow enforcement is recorded before implementation, with an ADR if required.
- [x] #7 All Backlog task discovery, reads, status, plans, progress, file links, acceptance checks and completion updates use the Backlog CLI. The harness never directly writes task files; attempted direct task-file edits are rejected where pre-tool coverage permits and detected at checkpoints otherwise.
- [x] #8 The harness regression suite runs in CI and its tooling boundary and task association are recorded in the existing test inventory.
- [ ] #9 In a supported target client, hooks are explicitly trusted and actual pre-tool denial, post-edit checkpoint recovery and Stop behavior are demonstrated; record this separately from injected-event tests before closing the task.
- [ ] #10 At the user request, merge the harness and all preceding stacked feature work into main, then rebase codex/domain-release-quality onto that main without losing committed or uncommitted work; preserve old branch tips for recovery and verify the resulting ancestry.
- [ ] #11 Any integration gate failures are diagnosed and repaired with focused evidence, including reviewed architecture diagnostic drift and the reporting dependency audit, before merging the stacked branch.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Implemented the user-approved standard local lifecycle harness (approval: 6 December 2026).
1. Diagnosed instruction-only enforcement and recorded design/approval through Backlog CLI.
2. Implemented the dependency-free CLI/hook harness with live task state, session/worktree binding, source-byte baselines, locks, strict single-task CLI mutations, checkpoints, guarded Done, bounded Stop and cancellation recovery. Git stage/commit/new-branch delivery commands retain live task checks.
3. Registered local hooks and added 34 process regressions through red/green slices, including executed Git/ripgrep privacy probes; resolved all independent review findings. Added independent CI job and reviewed tooling inventory association.
4. Added ADR0028, operational guide and concise README/AGENTS/guardrail pointers. Recorded each changed file immediately through CLI.
5. Verified harness tests, Python compilation, hook/test-map JSON and whitespace; clean task-only snapshot passes all six inventory checks. Live real-CLI probe confirmed configuration/script present, with no actual client events/trust established. Unrelated AtomicBandLinkingUseCaseTest has five existing working-copy mapping gaps and was left untouched.
6. Remaining before closure: AC9 actual target-client hook trust and denial/checkpoint/Stop evidence; review applicable task closure gates. No hosted CI run or product/release build is claimed. Keep In Progress.
Standard tooling-only boundary; no production/domain/API/persistence/source-ownership changes. README/workflow documentation updated; business requirements and product diagrams unaffected. ADR0028 records explicit approval.
Deviations: conservative supported-command contracts instead of arbitrary shell parsing; integrity hashes never parse/update task metadata; configuration/event fixtures do not establish activation. Installed codex-cli 0.46.0 and zero actual observed events prevent an activation claim. Commit only task-owned changes on codex/task-275-backlog-harness; preserve unrelated dirty files and hunks.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Diagnosis
The repository currently relies on written instructions and manual checks. TASK-273 deliberately selected a manual prepared-task check; it did not install lifecycle enforcement. No repository-local Codex hooks or Git hooks currently enforce the task lifecycle. Existing unrelated dirty work must be preserved.

## Architecture approval request

Task: TASK-275 - Enforce Backlog task lifecycle with an executable agent harness

### Proposed architectural change
Add a dependency-free Python harness under existing scripts, repository-local Codex lifecycle hook registration, process-level regression tests under scripts/tests, and setup/recovery guidance. Use only the Backlog CLI for task discovery, reads and mutations. Never read or write task Markdown as a task-management shortcut. Bind each session to one explicit task and worktree; capture the starting dirty-file baseline without treating existing changes as new task work.
At session start/resume and before tools, check live CLI state: task exists, assigned, In Progress, and has a plan before implementation. Permit read-only discovery and direct Backlog recovery commands so the gate cannot prevent task creation or repair. Reject direct task-file write tools; fail closed for unsupported or ambiguous mutation requests instead of claiming universal shell parsing. After writes, require changed paths to be recorded using backlog task edit before further implementation. At completion, require checked AC/DoD plus the delivery validation package; evidence presence does not establish semantic approval or successful tests.
Keep discovery/refinement, implementation, checkpoints and completion distinct. Unknown hook payloads, unavailable CLI, invalid task state and stale session binding must produce explicit denial/recovery diagnostics. Checkpoints detect task-file changes outside observed CLI operations; arbitrary same-user scripts and disabled hooks are not a security boundary.

### Why it is needed
The user reports repeated workflow bypasses despite explicit AGENTS.md rules and requests a robust harness. The latest clarification explicitly requires CLI-only Backlog operations and no direct task-file changes.

### Alternatives considered
1. Minimal option: strengthen instructions and add a manually invoked checker. Low cost, but agents can continue to omit it.
2. Standard option: local lifecycle hooks backed by a tested fail-closed harness, live CLI checks and activation diagnostics. Recommended; enforces the supported agent path and reports coverage limits.
3. Maximum option: managed administrator hooks and filesystem/process isolation. Stronger resistance to deliberate bypass, but requires machine policy outside this repository and substantially expands scope.

### Recommended option
Standard option. Add supported lifecycle hooks and explicit activation checks; do not install global policy or change permissions. A separate commit/CI check can check delivery artifacts but cannot prove CLI-only task history; do not claim that it can.

### Impact
- Domain model: none.
- Application layer: none.
- Ports/adapters: no product changes.
- Infrastructure: local development harness and hook configuration only; no new dependencies.
- Tests: positive/negative process fixtures for actual hook payloads, lifecycle transitions, direct edits, malformed input, missing CLI, stale state, dirty baselines and recovery. No Android behavior changes.
- README: installation, hook trust/activation, commands, recovery and limitations.
- Diagrams: none expected; no product runtime boundary changes.
- ADR: record the accepted local workflow enforcement boundary after approval.

### Approval needed
Explicit approval of the standard option is required before implementation because this adds mandatory workflow enforcement affecting future development. No harness source or configuration has been changed. OpenAI hook documentation requires local hook review/trust and distinguishes local from cloud orchestration; activation must be demonstrated on the actual client rather than assumed. Source: https://learn.chatgpt.com/docs/hooks

## Current validation
Confirmed task creation, assignment, plan and this progress note via direct Backlog CLI commands. No implementation tests run because implementation awaits architecture approval. No acceptance criterion is claimed complete.

## Approval received
On 6 December 2026 the user replied approved to the standard lifecycle-hook harness design recorded above. Approval covers local scripts, supported hook registration, regression tests, documentation and an ADR. It does not authorize global administrator policy or application architecture changes. All Backlog task operations remain CLI-only.

TDD slice 1: the no-task implementation test failed because the harness did not exist, then passed with live task binding. Added lifecycle and bypass regression scenarios before expanding implementation. Task approval is explicit in the chat. Architecture-significant change: yes. Approval received: user approved the recorded standard option on 6 December 2026.

TDD slice 2: lifecycle/direct-write regressions failed before implementation, then all 10 passed. Slice 3: completion flag variants, malformed metadata, multi-file edits and live-read checks exposed five failures; after fixes all 19 tests passed. Added further activation/discovery/interactive-transport controls before implementation.

Implementation checkpoint: 19 process-level tests passed after red/green fixes; additional discovery/activation controls are running. The harness explicitly distinguishes observed event fixtures from actual hook trust. A fresh read-only reviewer is checking the implementation under the requesting-code-review skill. New tooling tests will be added to the existing inventory mapping and CI so coverage remains visible.

Independent review found four concrete edge cases: multi-task CLI edits, metadata-only Git history enforcement, tool cwd path resolution, and malformed Stop dependencies. Added public regression tests before fixes. Also adding explicit cancelled-tool recovery that retains every source snapshot and logs the reason via Backlog CLI. The review did not validate client activation.

Review resolution: all four original findings now have failing-then-passing public regressions. Re-review found cwd-relative Git/ripgrep exclusion leakage; two executed-command probes reproduced it, then passed with root-anchored Git exclusions and cwd-aware ripgrep globs. Doctor checks hook registration separately from observed events and never asserts trust from injected events. The actual installed CLI is codex-cli 0.46.0; desktop hook support/trust and client-event activation remain unverified. Keep the task In Progress pending real-client activation evidence; no claim that repository hooks are currently active.

Fresh verification: all 33 harness process tests passed (22.658 seconds); Python compilation, hook/test-map JSON parsing and git diff --check passed. A live read-only TASK-275 bind/check/doctor used the real Backlog CLI and confirmed hookConfigurationComplete=true and hookScriptAvailable=true, with observedEvents empty and activationVerified=false. This named live-probe session is an explicit manual probe, not the actual client session. Independent reviewer rechecked the final exclusion fix, ran all 33 tests and reported no remaining must-fix findings in scope. Full working-copy inventory validation has 5 mapping gaps belonging to the pre-existing unrelated AtomicBandLinkingUseCaseTest.java; verifying a clean task-only snapshot rather than changing that work.

## Implementation summary
Implemented the approved local Backlog lifecycle harness and hook registration. Every task-management read/update uses Backlog CLI. The guard checks live task context, preserves unrelated dirty bytes, requires CLI file checkpoints, correlates pre/post events, rejects direct task operations and unsupported shell/tool paths, guards Done evidence and provides cancellation recovery without baseline resets.

## Acceptance criteria validation
AC1-3: public process tests cover bind/status/assignee/plan, live state, byte checkpoints, approval presence, AC/DoD and validation-package requirements.
AC4: malformed inputs, unavailable CLI, stale state, direct edits, shell camouflage, cwd/symlinks, Git/ripgrep exclusions, async correlation and Stop/recovery are covered. Limits are explicit in the guide.
AC5-7: README/guide/ADR/agent pointers describe setup, recovery and limits; approval is the user message approved in this chat on 6 December 2026. All task changes and file links used CLI exclusively.
AC8: dedicated CI job and tooling inventory feature/source association added. Its exact test command passed locally and in the clean task-only export; hosted CI has not been run here.
AC9: outstanding. No actual target-client activation/trust or lifecycle event observation is established. Task remains In Progress.

## How to test
### Automated tests
python3 scripts/tests/test_backlog_harness.py: 33 passed, 22.658 seconds in working checkout; 33 passed, 22.895 seconds in clean task-only export.
python3 scripts/tests/test_testing_inventory.py: 6 passed in clean task-only export /private/tmp/wacken-275-clean-2ptxbakl. Working checkout has one repository-inventory assertion failure due solely to 5 unmapped definitions in the pre-existing unrelated AtomicBandLinkingUseCaseTest.java; that work was preserved.
python3 -m py_compile scripts/backlog_harness.py scripts/tests/test_backlog_harness.py: passed.
Hook/test-map JSON parsing and git diff --check: passed.
Independent reviewer ran all 33 tests and confirmed no remaining must-fix issues after the final cwd exclusion fix.
### Manual validation
Real CLI probe task-275-live-probe bound TASK-275 and passed check/doctor: hookConfigurationComplete=true, hookScriptAvailable=true, observedEvents=[], eventCoverageObserved=false, activationVerified=false. This named probe is synthetic and is not the actual agent session. The guide specifies actual-client trust, before-bind denial, edit/checkpoint recovery and Stop verification. Installed CLI reports codex-cli 0.46.0; desktop client capabilities remain unverified. Hosted CI and actual client activation are not claimed. No APK/release build was performed for this tooling-only implementation slice; task closure remains outstanding.

## TDD / BDD / approval-test evidence
Given/When/Then lifecycle criteria are exercised through the public CLI/hook process seam. Missing implementation failed first; later behavior slices and each review finding failed before corresponding fixes. Final 33-test runs are green. Git/ripgrep privacy probes execute the rewritten commands against real disposable task files. No product legacy refactor, native BDD or baseline acceptance was claimed.

## Architecture impact
Architecture-significant change: yes.
Approval received: user approved the recorded standard local harness design on 6 December 2026, before implementation.
ADR impact: created backlog/decisions/0028-backlog-agent-lifecycle-harness.md. No production architecture/source ownership changes; no Groma map edits or invented element references.

## README impact
README impact: updated Development Notes with setup/activation, CLI-only task operations, test command and operational guide.

## Business requirements impact
Business requirements impact: none, because this changes agent development workflow without changing product capability or business rules. Existing unrelated edits remain untouched.

## Diagram impact
Diagram impact: none, because product runtime, ownership and collaboration boundaries are unchanged.

## Commits / logical change list
Harness logic and 33 public subprocess regression tests; local hook registration and independent CI job; tooling inventory association; ADR0028/operational guide and agent/README/guardrail pointers; CLI-only task lifecycle, approval, file links and validation evidence. Task-owned changes are isolated on codex/task-275-backlog-harness; unrelated working-copy changes are preserved.

## Risks and follow-up
Actual hook support/trust and lifecycle enforcement must be demonstrated in the target client (AC9). Doctor never promotes injected event coverage into activation. Hooks can be disabled or bypassed by unsupported client paths, missing runtimes/timeouts, hosted tools, stdin transport or same-user tampering. This is a conservative workflow guardrail, not an OS security boundary or approval-authenticity/test-success proof. Extend tool contracts through tested Backlog work rather than wrapping unsupported commands. Recheck source contracts after upgrades. No merge or release publication performed.

Final delivery-path follow-up: added a failing-then-passing regression for Git staging/commit/new task branch commands. These change index/history rather than task metadata, but now require the same live Backlog task and file-checkpoint gate. Task restore/reset shortcuts remain denied. Updated guide and reviewed test-inventory SHA. Final suite now contains 34 tests; refreshing complete verification before commit.

Final verification after delivery-command follow-up: clean task-only snapshot /private/tmp/wacken-275-clean-2ptxbakl passes all 34 harness tests (23.105 seconds) and all 6 inventory tests (0.185 seconds). Python compilation, hook/test-map JSON parsing, working and staged diff whitespace checks pass. These supersede the earlier 33-case totals. Only TASK-275 files and owned AGENTS/README hunks are being committed; no unrelated changes are included. Task remains In Progress solely for actual-client activation and applicable closure evidence.

## Actual usage check - 7 December 2026
User requested verification of whether the harness is being used. Result: repository configuration is installed, but no actual hook execution is evidenced in this chat.
Inspected .local/backlog-harness state metadata without injecting events or binding the actual session. Only one state file exists, last modified 6 December 2026 at 10:09:03 UTC, matching the prior task-275-live-probe. Its observedEvents list is empty and inflight is null. No state file exists for current CODEX_THREAD_ID 01a24a90-70ff-7d33-973f-60f678708088.
A real empty apply_patch invocation reached the tool parser and returned patch rejected: empty patch rather than a Backlog harness denial. No source file was changed. Normal command calls also completed without the harness rejecting their shell syntax.
The project .codex/hooks.json still registers all four events. User config marks the project trusted, has no explicit hooks feature override and no inline hook events. No user or system hooks.json source was found. Installed terminal CLI still reports codex-cli 0.46.0; this does not establish desktop client capability or hook trust.
Conclusion: do not claim the harness is active or universally enforced. AC9 remains unchecked and TASK-275 remains In Progress. Required next validation is hook support/review/trust in the actual target client, then observed SessionStart, pre-tool denial, post-edit checkpoint recovery and Stop. This check made no implementation or hook configuration changes; every task update used Backlog CLI.

## Other-chat usage check - 7 December 2026
Inspected the active Wacken chat titled Start domain clarity work (01a2459c-7a89-7952-bab2-f1132f806ce6) read-only through list_threads/read_thread. Its metadata checkout is /Users/dino/.codex/worktrees/domain-release-quality/wacken. That path has no scripts/backlog_harness.py, .codex/hooks.json or .local/backlog-harness state.
Recent actual command items execute in /Users/dino/Documents/backlog/wacken/.local/domain-release-quality, so checked that checkout separately instead of relying on sidebar metadata. No other-chat instruction or message was sent; no source files or configuration in its checkout were changed. Recent command evidence includes normal source-edit/test execution without harness rejection. Other-chat hook activation is not established, and the task remains In Progress.

Confirmed actual other-chat checkout result: /Users/dino/Documents/backlog/wacken/.local/domain-release-quality exists but has no harness script, hook registration or harness state directory. git merge-base --is-ancestor 27a7d40 HEAD returns false there: the harness implementation commit is not included. The other chat is therefore not using this repository harness in its active checkout.

## Main integration requested - 7 December 2026
User explicitly requested merging the Backlog harness into main after the activation limitations were explained. Proceed with implementation integration while preserving AC9 as unchecked operational follow-up; this request does not establish client activation or task completion. Use a pull request against current origin/main, fresh task-only verification and CI evidence, preserving all unrelated local changes and the older diverged local main branch. No source changes beyond the reviewed harness are planned.

## Branch-history audit requested during integration - 7 December 2026
Fetched current origin refs and verified ancestry. GitHub origin/main remains 33d7310 (release 3.0 PR16). Current harness branch is 23 commits ahead of origin/main: 21 inherited feature commits through f206584 plus the two harness/task-evidence commits. Domain branch is 44 commits ahead and shares the f206584 base; its 23 subsequent commits are separate from the two harness commits. Testing-dashboard and rating-row tips are ancestors of f206584 but are not yet on origin/main. Most older release/fix feature tips are ancestors of origin/main; codex/release-2-33-2 retains one extra validation commit 40e3601. Local main is stale/diverged with four local-only commits and 410 remote-only commits; it must not be reset or silently combined with unrelated changes. Temporary integration branch codex/backlog-harness-main is still clean at 33d7310; no harness merge has occurred. Full read-only graph saved outside the repository at /private/tmp/wacken-git-history-2026-12-07.txt. Treat all non-main branches as feature branches, as clarified by the user.

## Updated integration scope authorized - 7 December 2026
User explicitly requests merging codex/task-275-backlog-harness and all preceding work into main, followed by rebasing domain/rating/release-quality work onto main. This supersedes the earlier harness-only integration attempt. Include the 21 inherited feature commits and harness commits; preserve task activation AC9 as an unchecked operational follow-up, not a merge-completion claim. Save old local main/domain/harness tips before branch updates. Preserve unrelated dirty work in both checkouts. Use a PR and CI for the stacked main integration, then validate rebase ancestry and commit equivalence.

Integration validation: PR17 created for the complete stack at 66f2230. Fresh harness suite passes 34 tests; fresh reporting/evidence suite passes all 25 tests after installing its documented pinned dependencies. CI architecture gate reports two changed duplicate identities and increased Java scanner diagnostics; fixture tests themselves passed. Existing reporting override dompurify3.4.17 now triggers the mandatory high-severity audit gate. Diagnose and repair these bounded integration failures with exact evidence before merge; do not suppress gates or blindly refresh baselines. Domain chat is idle; old branch tips are preserved in archive/2026-12-07 tags and dirty-file hashes captured outside the repository.

Bounded gate repairs: advanced the existing developer-only DOMPurify override3.4.17 to3.5.0 and regenerated only that lock entry; mandatory npm audit --audit-level high now exits zero (remaining moderate advisories are reported, not suppressed). All25 reporting/evidence tests pass after dependency setup; harness34 passed. Architecture specialist independently traced all scanner changes to the earlier approved linking fix, reviewed two exact duplicate replacements, preserved96components/299sources/13flows/83groups/pins/exceptions, and passed27 fixtures plus normal double-scan gate. Evidence is in backlog/docs/stacked-merge-architecture-review-2026-12-07.md. Original CI JVM/realAPI/debugbuild and API36 native gates passed. API23 ran103tests with32CriticalFlows fixture failures: airplane mode was1 before Gradle but0 at test setup. Investigating the native test-runner environment; do not merge on a red gate.

API23 failure investigation: all32 failures are the CriticalFlows offline fixture precondition, before any product fixture writes; other71 tests pass. API36 passes all103, and actual Android compilation/API/JVM gates pass. Existing artifacts start logcat after APK installation and cannot identify the airplane-mode transition between runner precheck and instrumentation. A focused debugger checked AGP/UTP/source evidence and found no proven setter; do not blame Gradle or weaken assertions. Add opt-in passive network diagnostics for the next exact CI run, retaining failure exit codes and restored emulator state. DOMPurify audit repair and architecture evidence are committed only in isolated integration branch; untracked/config user changes remain excluded.

New native trace establishes the failure boundary: airplane mode1 at13:03:47UTC before the cold Gradle download/build; Android SettingsCmd then reports ActivityManager/settings-provider unavailable around13:04:03–12, and flag0 returns at13:04:13, before production compilation (~13:04:30) or instrumentation (~13:05:53). No app test caused the reset. Repair fixture ordering by building both debug APKs before applying/validating offline network state, then run connected tests with existing strict assertions. Add a public cold-build state-reset regression and retain build/test exit codes plus original-network restoration. No runtime product behavior changes or silent network watchdog repairs are proposed.

The newer Backlog1.55 CI reader exposed two historical duplicate IDs between active and archived tasks (13 and141), blocking dashboard task snapshots. Local older1.53 readers had not surfaced this. Backlog1.55 doctor previews a safe CLI-only repair: preserve active13/141 and rename archived records to276/277, retaining their contents and reporting ambiguous references for review. Apply only that deterministic task-ID repair through backlog doctor --fix --yes; no task Markdown edits and no broad documentation-ID migration. Historical task140/142 references must retain their intended active141 meaning.

CLI-only duplicate repair completed: Backlog1.55 doctor renamed only archived13->276 and archived141->277; active13/141 remain unchanged. Doctor exit1 additionally reports existing unaddressable plain docs without frontmatter IDs; those documentation warnings are outside this bounded repair. Backlog1.55 task list --json now exits0 (280active rows). Reviewed historical references reported by doctor: task140/142 refer to the active141 post-show work and remain unchanged. No task Markdown was manually edited. Runner sequencing repair has seven public subprocess cases (cold-build reset, buildexit11, testexit7, restorestartingmode1 and tracecleanup) and six inventory checks passing; next CI verifies actual API23.

Persisted only the isolated checkout configuration migration generated by Backlog CLI: remove redundant empty milestones list and explicitly retain default task_prefix task. All other settings are unchanged. This avoids initial read-time configuration rewrites/provenance drift in fresh CI/hook sessions. The regular checkout already had equivalent CLI-generated changes; none of its unrelated custom work was copied. This is not a task-file manual edit or a lock/config bypass.
<!-- SECTION:NOTES:END -->
