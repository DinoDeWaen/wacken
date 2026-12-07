# Focused engineering agents

Use a focused agent when the work benefits from a separate investigation or review,
or a bounded implementation assignment. Keep a small local step inline when a
handoff would duplicate its work. The coordinator retains the active task, plan,
scope, approval evidence, integration and final validation package.

| Project role | Assignment and selected skills |
| --- | --- |
| [wacken-implementer](../../.codex/agents/wacken-implementer.toml) | One approved behavior slice. Superpowers TDD and verification, with Matt Pocock test design. Only explicitly assigned files are writable. Record Groma file links immediately through the CLI. |
| [wacken-debugger](../../.codex/agents/wacken-debugger.toml) | One reproduction and diagnosis. Matt Pocock for hard failures; Superpowers systematic debugging for a routine failure. Repository changes return to the coordinator. |
| [wacken-standards-reviewer](../../.codex/agents/wacken-standards-reviewer.toml) | Read-only Standards axis using Matt Pocock's review guidance and Wacken standards. |
| [wacken-spec-reviewer](../../.codex/agents/wacken-spec-reviewer.toml) | Read-only Spec axis against the CLI task criteria, business rules and decision scope. |

Resolve the relevant installed skill paths before dispatch and supply them with the
assignment. Read the selected body and its active references. Each native role
sets `skills.include_instructions = false` to omit the automatic skill instruction
catalog while retaining the explicit skill reads. Model choice follows the parent
configuration; the role requests medium reasoning. Choose an available model for
the task's complexity if the caller supports that choice.

## Handoff

Use a fresh context (`fork_turns="none"` on this session's dispatch tool). Send the
role file and the information needed for its assignment:

- Task ID, exact acceptance examples and bounded question or implementation slice.
- Current source paths/headings and approval evidence with scope and limitations.
- Selected installed skill paths, existing test seams and exact check commands.
- Verified review baseline and diff command, including named new/working-copy files.
- Owned writable files for an implementer, or an explicit read-only assignment.
- Expected evidence and a concise result, usually at most 400 words.

Carry mandatory AGENTS and project checks into each assignment. Keep task mutations
with the coordinator except an implementer's immediate Groma file-link updates.
Read a worker's returned evidence, resolve findings and run the applicable combined
checks before closing the task. Reuse an implementer for related fix rounds.
Run the two review axes independently when doing a formal Matt Pocock review, then
retain both assessments. A review worker returns its assigned axis directly.

## Client support and context cost

Current official documentation describes native project roles in `.codex/agents/`.
This chat's `spawn_agent` exposes no role selector. Here the coordinator reads the
role file, includes its `developer_instructions` in the dispatch message and passes
the bounded handoff using a fresh context. Native TOML settings, including the
catalog toggle and reasoning setting, need client support and do not take effect
through that message fallback. Installed CLI `0.46.0` was observed during this
work; native discovery has not been verified there.

Measure the role prompt, handoff, selected documents and skill loads separately
from root context. Actual model tokens also include tool output and system/catalog
overhead. Fresh handoffs reduce copied conversation history. Delegation adds its
own work, so use observed evidence before claiming lower total token use. The
[prepared-task pilot](agent-workflow-pilot-report.md) found additional text overhead
under equal mandatory reading and retains the manual verification path.

Repository maintainers own these optional roles. Refresh affected instructions
after plugin or client schema changes. The
[official subagent schema](https://learn.chatgpt.com/docs/agent-configuration/subagents#custom-agent-file-schema)
documents required fields, inheritance and supported skill settings.
