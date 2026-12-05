---
id: TASK-274
title: 'CHORE: Add focused engineering agents with scoped handoffs'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-05 08:52'
updated_date: '2026-12-05 09:47'
labels: []
milestone: m-7
dependencies: []
documentation:
  - backlog/docs/engineering-skill-compatibility.md
modified_files:
  - .codex/agents/wacken-implementer.toml
  - .codex/agents/wacken-debugger.toml
  - .codex/agents/wacken-standards-reviewer.toml
  - .codex/agents/wacken-spec-reviewer.toml
  - backlog/docs/engineering-skill-compatibility.md
  - README.md
  - backlog/docs/engineering-agents.md
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Contributors want skill-specific agents that receive only the context needed for an assigned step. Provide small project agent definitions for implementation, debugging and independent review, plus a supported fallback for sessions without native named-agent selection. Keep the coordinator responsible for task scope, approvals, Backlog mutations and integration. Use the existing Wacken skill mapping and measure prompt/read overhead without claiming unmeasured token savings.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Project role definitions route implementation and test design, hard debugging, Standards review and Spec review to the selected installed skills and Wacken inputs.
- [x] #2 Each handoff uses a fresh context, a bounded assignment, selected sources, explicit output and file ownership, and returns concise evidence. Small local tasks can execute inline when delegation would duplicate work.
- [x] #3 Validate role file syntax against current documented schema and exercise at least one role through this sessions supported dispatch mechanism. Document native-client and CLI compatibility limits.
- [x] #4 README documents role discovery and dispatch fallback. Record actual verification, documentation impacts and any token measurement limitations through the CLI.
- [x] #5 Assess significance before editing. Any significant tooling boundary, dependency or mandatory gate change requires explicit approval and an ADR.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Added four optional project roles, conditional handoff guide and README navigation. Parsed role TOML, verified links and schema fields, and exercised fresh-context Standards/Spec review fallback with no actionable findings. Model/token totals and native discovery remain unmeasured; no new tool, mandatory gate or architecture decision.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary
Added four optional project TOML roles for implementation/test design, debugging, Standards review and Spec review. Added a conditionally loaded handoff guide and README link. Ordinary skill routing carries only a short pointer.
## Acceptance criteria validation
Roles route Superpowers TDD/verification and Matt Pocock test design, diagnosis and two-axis review with Wacken inputs. Fresh-context assignments carry task examples, source/approval scope, selected installed skill paths, check commands, ownership and bounded outputs. Coordinator retains task/approval/integration decisions; implementation workers record immediate Groma file links through the CLI.
Two independent fresh-context agents exercised the review roles using the supported prompt fallback. Standards and Spec both returned no actionable findings. They reran the fixed pilot, checked evidence boundaries, role syntax, instructions and acceptance criteria.
## How to test
### Automated tests
Python tomllib parsed all four files; checked required name/description/developer_instructions, filename/name agreement, medium effort and the supported catalog toggle. All scoped local documentation links exist. git diff --check passed.
The fixed pilot rerun passed five cases and three probes, correctly reporting the retained historical source manifest as STALE after documentation changes.
### Manual validation
Verified required/optional standalone role fields against the current official subagent schema at https://learn.chatgpt.com/docs/agent-configuration/subagents#custom-agent-file-schema. Applied the actual role instructions through fresh-context Standards/Spec dispatch. Native named-role discovery was not available on this session tool and is not claimed. Installed CLI version0.46.0 was observed; native schema support remains unverified there.
## TDD / BDD / approval-test evidence
Instruction/configuration change. Role parser, link checks, independent review and exercised handoffs establish the delivered workflow. No new application behavior.
## Architecture impact
Architecture-significant change: no. Optional agent instructions use existing capabilities and inherit permissions; no new service, tool boundary, dependency or mandatory gate.
Approval received: user explicitly requested skill-specific agents and continuation. Protected .codex installation used the environment approval mechanism.
ADR impact: none, because no runtime/architecture/testing-strategy decision changes.
## README impact
README impact: updated focused-role discovery and supported handoff fallback.
## Business requirements impact
Business requirements impact: none, because optional engineering roles change no product scope or business behavior.
## Diagram impact
Diagram impact: none, because no runtime components or ownership relationships change.
## Commits / logical change list
Four role definitions, conditional role guide, compact skill pointer, README navigation and task evidence.
## Risks and follow-up
Instruction bodies are 1171 implementer,1145 debugger,952 Standards and907 Spec characters. These counts exclude handoffs, source/skill reads, catalog/system/tool overhead and model output. No total-token saving is claimed. Native roles can suppress the automatic skill catalog; prompt fallback applies only the instructions and leaves native settings to the session. Use inline execution when a handoff duplicates a small step. Plugin/client changes trigger relevant role review. Current working-tree application compile failure and successful committed-source163-test baseline are recorded in TASK272; no claim that the current application suite passes.
<!-- SECTION:NOTES:END -->
