# Engineering skills in Wacken

Choose the skill for the current step. Use the active Backlog task, current project guidance and applicable ADRs as inputs. Wacken owns scope, the testing strategy, architecture approval and delivery gates. Use the installed catalog to locate skills. If an optional skill is unavailable, follow the corresponding Wacken guidance.

## Planning and refinement

- **Settled task or multi-step plan** — Apply `superpowers:writing-plans` to break approved scope into testable steps. Save and reconcile the plan in Backlog through the CLI. Wacken overrides the skill's default plan file and separate plan approval for authorized work with settled scope. For example, plan an agreed band-detail regression with the existing test boundary and checks in the defect task, then execute it through the normal gates.
- **Open design** — Use `superpowers:brainstorming` when a material approach remains open. Start from the task, relevant business rules and accepted ADRs. Capture the options and decision in Backlog. Wacken uses Backlog for the design decision and plan in place of the skill's default committed design file. For example, a proposal that changes how festival creation persists shared data requires the architecture approval format and explicit approval before implementation.
- **Unresolved owner choices** — Use `mattpocock-skills:grilling` to resolve a concrete set of decisions. Gather repository facts first. Use its decision rounds for the choices still open, within the active task. For example, clarify a new bulk rating interaction while carrying forward established rating ownership. Reopen a prior decision only when the new behavior or boundary exceeds its scope.

## Implementation and debugging

- **New behavior or a fix** — Use `superpowers:test-driven-development` for red → green → refactor. Use `mattpocock-skills:tdd` for public test boundaries, independent expected values and vertical slices. Wacken keeps refactoring in the green cycle despite Matt Pocock's review-stage default. Reuse documented, approved seams within their scope. Seek a decision when the seam is materially unresolved or would change approval scope. Apply Wacken's BDD and boundary checks. For example, prove a rating edit through its existing use-case boundary and check the adapter if the change crosses it.
- **Legacy refactoring** — Start from passing Wacken approval or characterization evidence of current behavior before restructuring. This takes precedence over applying the Superpowers failing-test rule to a behavior-preserving change. For example, characterize the existing CSV review outcome before extracting private logic and rerun the same checks afterward.
- **Ordinary failure** — Use `superpowers:systematic-debugging` for root cause, one tested hypothesis at a time, and verified repair. For example, confirm a failed Gradle task's actual cause from its output and rerun the affected command after the fix.
- **Hard, intermittent or performance failure** — Lead with `mattpocock-skills:diagnosing-bugs` for a fast reproduction that fails on the reported symptom. Use one diagnosis loop. For example, an Android crash during imported-band approval needs a reproduction that reaches the failing approval path. Capture the command and failing observation, then prove the fix with regression evidence. If no valid seam reaches the symptom, record attempts and the evidence gap. Apply Wacken's decision and closure gates before claiming the defect is resolved.

## Review and delivery

- **Review a change** — Use `mattpocock-skills:code-review` for separate Standards and Spec assessments. Resolve the baseline from the PR, branch or task evidence and verify the actual diff, including working-copy changes when requested. Use the CLI task acceptance criteria as the spec and the Wacken review checklist and validation package as standards inputs. The skill asks for a baseline when the user omitted it. Ask only when the available evidence leaves it ambiguous. For example, verify an Android PR's merge base and distinguish a missed acceptance criterion from a layer-boundary violation.
- **Request implementation review** — Use `superpowers:requesting-code-review` for review timing and the handoff. If a formal two-axis review already covers the change, use its findings for that checkpoint. Give the reviewer the verified diff range, task criteria and applicable guidance. For example, a major change gets a branch review with the full task diff, even when its final commit is small.
- **Verify completion** — Use `superpowers:verification-before-completion` to run the checks that support each claim and inspect their output. Record commands, results, manual evidence and remaining gaps through Backlog. For example, a green use-case suite supports a use-case claim. Device workflow and architecture claims require their applicable checks. Follow Wacken's delivery governance for merge readiness and task closure.

## Focused agents

When delegating implementation, diagnosis or review, read the
[role and handoff guide](engineering-agents.md). It maps the selected skills to
four project roles and describes fresh-context dispatch and client support.

## Sources and ownership

Routing checked against Superpowers **7.0.1** (`brainstorming`, Written Design and Hard Gate; `writing-plans`, Execution Handoff; `test-driven-development`, Iron Law; `systematic-debugging`, Four Phases; `requesting-code-review`, When to Request Review; `verification-before-completion`, Gate Function) and mattpocock-skills **1.3.2** (`grilling`, decision rounds; `tdd`, Seams and Rules of the Loop; `diagnosing-bugs`, Feedback Loop; `code-review`, Pin the Fixed Point and Identify the Spec Source). The repository maintains this routing. Plugin maintainers own the skills. Recheck the affected guidance after plugin upgrades.

Wacken references: [ways of working](development-ways-of-working.md), [testing strategy](testing-strategy.md), [architecture decisions](architecture-decision-rules.md), [review checklist](code-review-checklist.md), [delivery governance](delivery-governance.md).
