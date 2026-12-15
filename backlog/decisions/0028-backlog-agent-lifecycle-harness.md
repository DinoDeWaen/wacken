# ADR0028: Enforce Backlog lifecycle through local agent hooks

## Status

Accepted. On 6 December 2026 the user replied “approved” to the standard option
recorded in TASK-275's architecture approval request, after explicitly requiring
Backlog CLI use and no direct task-file edits. This approves repository-local
scripts, supported hook registration, regression tests and workflow documentation.
It does not approve global administrator policy or application architecture changes.

## Context

Agents have bypassed explicit task-management instructions. TASK-273 previously
chose manual prepared-task checks; that decision supplied no executable lifecycle
enforcement. Further instructions alone leave the reported failure possible.
Backlog must remain authoritative for task state, plans, progress and closure.

## Decision

Add a Python standard-library harness under existing `scripts/`, with local
Codex SessionStart, PreToolUse, PostToolUse and Stop command hooks. Read task state
using the Backlog CLI's versioned JSON view and perform every task mutation
through the CLI. Task Markdown is neither parsed nor edited for task management.

Bind one task, assignee, session and Git worktree. Capture a byte-level baseline
that preserves unrelated dirty work, serialize mutations, and correlate pre/post
events. Require live assigned In Progress task context, a plan and recorded
architecture assessment before implementation. Permit CLI discovery and repair.
Conservatively deny unclassified tools/opaque shell grammar and direct task-path
operations; a post-event cannot undo completed writes. Hash task bytes solely to
detect unobserved task-file changes, without using them as metadata.

After each source edit, require a CLI checkpoint covering every changed path.
Require checked acceptance/DoD plus the delivery validation package before Done.
Evidence presence never supplies approval authenticity, successful tests or
semantic acceptance. Allow an In Progress session to stop for user input/progress;
avoid repeated Stop loops while preserving an explicit unresolved result.

Keep state under ignored `.local/backlog-harness/`. Recovery from a lost post-event
logs a specific cancellation/inspection reason through the CLI and clears only
the outstanding event; pending source snapshots remain enforced. Do not recover
unexplained task-file integrity failures by resetting the baseline.

## Consequences

- Positive: checks run at supported lifecycle boundaries; task metadata stays on
  the CLI; negative process fixtures protect workflow recovery and bypass cases.
- Positive: no product/runtime dependency, domain, persistence or API change.
- Trade-off: a conservative command allowlist needs tested extensions for new
  tools. The initial locking adapter targets macOS/Linux.
- Trade-off: local hooks require client support and explicit trust. Hosted or
  specialized tools, cloud orchestration and hook timeouts/failures can leave
  gaps. Activation must be demonstrated in the real client.
- Limit: same-user scripts can race or tamper with local hooks/state. This is a
  workflow guardrail, not an operating-system security boundary or retrospective
  proof of CLI-only history. Doctor reports configuration/event observations
  separately from manual activation evidence.

## Alternatives considered

- Strengthen instructions/manual check: insufficient for the reported omissions.
- Local lifecycle harness: selected for enforcement within the repository's
  supported agent path and a bounded implementation without new dependencies.
- Managed administrator hooks plus filesystem isolation: outside the approved
  scope; appropriate only for a later explicit machine-policy decision.

## Approved recovery amendment (2026-12-14, TASK-285)

The owner instructed repair of a missing-client-event deadlock while completing
the CSV workflow. Add explicit `reconcile` for the exact CLI-reported active-task
path and reviewed SHA-256, with a specific owner-approved reason recorded via
Backlog CLI. Reject unrelated task deltas, stale fingerprints and outstanding
operations; retain pending source edits and observed-event history unchanged.

For clients without working hooks, `task-edit` executes the real Backlog CLI under
the existing lock and checkpoints only source paths recorded in live modifiedFiles.
It retains completion gates and task-only mutation checks. This manual path does
not establish automatic interception or activation. It avoids either inventing
hook events or resetting a baseline to recover a legitimate CLI update. Human
inspection remains necessary for historical provenance. Existing hook behavior
and real-client activation requirements remain in force.

## References

- TASK-275 (read using `backlog task 275 --plain`).
- [Harness setup, recovery and limits](../docs/backlog-harness.md).
- [Agent guardrails](../docs/agent-execution-guardrails.md).
- [Delivery governance](../docs/delivery-governance.md).
- [Official hook contract](https://learn.chatgpt.com/docs/hooks).
