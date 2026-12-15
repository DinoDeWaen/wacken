# Backlog agent harness

TASK-275 and [ADR0028](../decisions/0028-backlog-agent-lifecycle-harness.md)
add executable checks around the existing workflow. Backlog.md remains the task
source of truth. Use `backlog task list --plain`, `backlog search ... --plain`
and `backlog task TASK-ID --plain` to discover and read tasks. Use
`backlog task create` and `backlog task edit` for every task mutation, including
plans, progress, modified files, acceptance checks and completion. The harness
reads structured task state using `backlog task TASK-ID --json`; it never parses
or writes task Markdown for task management.

## Install and activate

Requirements: Python 3.9+ on macOS/Linux, Git, and Backlog.md with the version-1
`task-view` JSON contract (tested with 1.55.0). No Python packages are needed.
Windows needs a different locking adapter; the current harness uses `fcntl`.

The repository includes `.codex/hooks.json` with SessionStart, PreToolUse,
PostToolUse and Stop command hooks. Start a **new local Codex session** in this
trusted project. In a client with hook support, inspect `/hooks` and review/trust
the exact repository hooks. Changed hook definitions need review again. Confirm
that the source points to this checkout and the events are enabled. The installed
CLI and desktop client can differ; a configuration file alone proves neither
client support nor activation.

SessionStart prints the session ID in developer context. Replace `SESSION_ID`
and `TASK-ID` in the following commands with the actual values. Set up the task
through the CLI before binding:

```bash
backlog task TASK-ID --plain
backlog task edit TASK-ID -s "In Progress" -a @codex
backlog task edit TASK-ID --plan "The agreed implementation and validation steps"
backlog task edit TASK-ID --append-notes "Architecture-significant change: no"
python3 scripts/backlog_harness.py bind --session SESSION_ID --task TASK-ID --assignee @codex
python3 scripts/backlog_harness.py doctor --session SESSION_ID
```

For significant changes, record `Architecture-significant change: yes` and
`Approval received: ...` with the actual human decision and scope, before bind.
The harness checks that an assessment and evidence are present. Review their
meaning against the actual decision; a string never supplies approval.

Use the **real client** to try an empty `apply_patch` before binding: PreToolUse
must reject it with a bind recovery command. Confirm a direct CLI task read
works. Once bound, make one task-owned source edit and confirm PostToolUse asks
for a file checkpoint. Record it through the CLI as below and confirm work can
continue. A final progress response should invoke Stop. Inspect the client hook
results and run doctor again: `observedEvents` should include all four events.
Injected test events can produce the same list, so doctor deliberately reports
`activationVerified: false` and states the required client review. Record that
manual activation evidence in the task before claiming enforcement is active.

## Work and checkpoints

Run commands individually from the repository root. Read-only discovery and
direct Backlog recovery commands remain usable before bind. The supported tool
contracts are canonical `Bash` (`tool_input.command`) and `apply_patch`
(`tool_input.command` containing the patch). Hook registrations match all tools;
unknown tool paths receive an explicit denial rather than an implicit exemption.

Before each implementation tool, the harness rereads live CLI state and requires
the assigned task to be In Progress with a plan and architecture assessment.
Task recovery can repair metadata while it is unready. Change one source file at
a time through `apply_patch`. Immediately record the complete modified-file list:

```bash
backlog task edit TASK-ID --modified-file prior/file.py --modified-file new/file.py
backlog task edit TASK-ID --append-notes "Progress, observed test result, and next step."
python3 scripts/backlog_harness.py check --session SESSION_ID
```

Preserve existing paths and add applicable real Groma element IDs with
`--add-ref`, following `groma agent-instructions backlog`. The harness checks file
coverage; it cannot infer which architecture responsibilities a change affects.
CLI checkpoint updates acknowledge the current source bytes only when every
pending path is in the task's live `modifiedFiles`. Deletions, renames, file mode
changes and later edits to files already dirty at bind remain detectable. Bind
preserves the starting byte baseline and rejects attempts to erase pending work
by rebinding. One task is bound per session/worktree; use a new session for the
next task.

Shell commands use a deliberately small allowlist. Direct Backlog operations,
ordinary source reads, safe Git metadata/diff queries, `rg`, Groma instructions
and views, and harness checks support discovery. Task paths, symlink aliases and
paths relative to tool cwd are protected. Git diff and ripgrep reads exclude
task trees. Implementation checks admit `./gradlew`, `npm test`/`npm run`, direct
Python test files under `scripts/tests/`, and Groma commands after binding. Shell
operators, expansions, interpreter snippets, interactive TTYs and unclassified
tools are denied. Extend a supported command contract with tests in a Backlog
task when another project tool is needed; do not disguise it in an admitted
script. CLI text arguments are literal quoted data, with real newlines.

After CLI file checkpoints, `git add -- PATH...`, `git commit -m "MESSAGE"` and
`git switch -c codex/BRANCH` also require live task context. Staging a CLI-managed
task file changes the Git index, not its task metadata. Stage only task-owned
changes; mixed existing hunks may need human staging because interactive TTYs are
outside this command contract. Restore/reset task-file shortcuts remain denied.

An outstanding write must finish and deliver its matching PostToolUse before
another write. Polling a noninteractive process can deliver that original event.
If the client loses the post-event after a failed/cancelled tool, first confirm
the original process has terminated and inspect its changes, then run:

```bash
python3 scripts/backlog_harness.py recover --session SESSION_ID --reason "Cancelled original tool; inspected termination and retained changes."
```

Recovery appends the reason through the Backlog CLI, clears only the outstanding
event and retains pending source bytes. It refuses to erase unexplained task-file
changes. Record the pending file list through the CLI before further work.

## Clients without observed hooks (TASK-285)

A client without lifecycle events cannot acknowledge a direct CLI mutation.
An otherwise legitimate update then appears as an unobserved task-file change.
Do not inject hook events, reset/rebind the snapshot or claim enforcement.
After inspecting the task through Backlog CLI and obtaining owner approval for
recovery, calculate the current active task file SHA-256 (raw bytes only) and run:

```bash
python3 scripts/backlog_harness.py reconcile --session SESSION_ID --task-sha256 SHA256 --reason "Owner-approved recovery; describe inspected CLI updates and missing client events."
```

Reconciliation accepts only that exact active-task fingerprint, rejects unrelated
task changes and outstanding operations, and adds an audit note through Backlog
CLI. It leaves every source edit pending and never sets observed hook events.
Thereafter use the deterministic CLI checkpoint path:

```bash
python3 scripts/backlog_harness.py task-edit --session SESSION_ID -- --modified-file prior/file.py --modified-file new/file.py
python3 scripts/backlog_harness.py check --session SESSION_ID
```

`task-edit` runs `backlog task edit` for the bound task under the harness lock.
Use the same path for plans, notes, criteria and status; flags after `--` are
literal Backlog arguments. All pending source paths must be present in the
CLI-managed modified-file list before they are checkpointed. Missing paths,
unrelated task changes and premature Done remain errors. Failed checkpoints keep
unacknowledged source bytes pending. This is explicit validation, not interception
of other tools. Normal client activation evidence is still required to claim
automatic enforcement. Recovery does not prove historical CLI-only provenance;
the reviewed owner reason records that decision.

## Completion gates

Before changing status to Done:

1. Validate and check all AC/DoD through the CLI.
2. Finalize the plan and write the full [validation package](delivery-governance.md)
   through `backlog task edit --notes`, including canonical impact notes.
3. Run `python3 scripts/backlog_harness.py complete --session SESSION_ID`.
4. Use `backlog task edit TASK-ID -s Done` only when actual validation supports it.

PreToolUse guards the Done mutation, including short and equals flag forms.
`complete` is a read-only check, not a status mutation or proof of test success.
Stop checks pending changes and live task state; an In Progress task may stop for
a progress update or user decision without being marked Done. Done tasks must
have complete acceptance and evidence. A failed Stop requests one continuation;
if still unresolved on the repeated Stop, it stops with an explicit unresolved
reason instead of looping. The task remains incomplete.

## Verification and maintenance

```bash
python3 scripts/tests/test_backlog_harness.py
```

The tests execute the public CLI/hook boundary in disposable Git repositories
with a controlled Backlog executable. They cover lifecycle, malformed input,
direct edits, shell camouflage, cwd/symlinks, source checkpoints, completion,
concurrency and cancelled-tool recovery. CI runs them independently of Android.
The test inventory classifies this as tooling, not native/product acceptance.

Repository maintainers own the scripts, hooks and command allowlist. Recheck the
wire contract and actual client activation after Codex or Backlog upgrades. State
and lock files live under ignored `.local/backlog-harness/`, bound to the exact
Git root and a hash of the session ID. Do not copy or reset them to bypass a
failure. Integrity failures require inspection and reconciliation; CLI task reads
remain available for diagnosis.

## Enforcement limits

This is a local agent workflow guardrail. Supported pre-events reject operations
before execution. Post-events detect changes after execution and cannot roll them
back. Raw task-file byte hashes are used only for integrity checks, never for
task metadata reads or updates. A task-file change without an observed direct
CLI mutation is rejected at checkpoints. Arbitrary same-user scripts can race or
tamper with hooks/state and are outside this boundary.

Hook trust, disabled hooks, missing runtimes, client timeout/failure behavior,
hosted tools, specialized paths that opt out of hooks, stdin transport and cloud
orchestration can leave coverage gaps. A denied hook result must appear in the
actual client before it is treated as enforced. Repository hooks are not managed
administrator policy, filesystem isolation, or a proof that every historical task
change used the CLI. They do not prove scope quality, approval authenticity,
architecture meaning, successful tests, merge readiness or human acceptance.

Contract source checked 6 December 2026:
[OpenAI hook documentation](https://learn.chatgpt.com/docs/hooks).
