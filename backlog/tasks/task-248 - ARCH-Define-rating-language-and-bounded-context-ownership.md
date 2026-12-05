---
id: TASK-248
title: 'ARCH: Define rating language and bounded-context ownership'
status: Done
assignee:
  - '@codex'
created_date: '2026-10-27 06:53'
updated_date: '2026-12-05 10:44'
labels:
  - ddd
  - ratings
  - domain-release-quality
milestone: m-5
dependencies: []
modified_files:
  - backlog/docs/domain-rating-ownership-proposal.md
  - backlog/decisions/0027-rating-language-and-context-ownership.md
  - GLOSSARY.md
  - README.md
  - backlog/docs/business-requirements.md
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a product owner, I want precise business language and ownership so overall taste, desire to attend and performance quality cannot be confused. Capture the user-approved bulk-validation behavior and refine the prior DDD analysis accordingly. Scope is a reviewable glossary/context and decision proposal, not a rewrite, new service or migration.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given Slipknot has overall band rating3 and festival intent5, then the model and examples preserve both meanings independently from its performance assessment.
- [x] #2 Given no overall band rating, archiving a valid positive performance assessment initializes it without a confirmation; a differing existing opinion produces a proposal, an equal value needs no review and missing/reset performance never replaces an opinion.
- [x] #3 Given proposed changes after archive, a member can accept individual changes, keep current opinions or Accept all; existing opinions remain unchanged until accepted.
- [x] #4 Given Band Catalog, Band Preferences, Festival Experience, Group Planning and thin Group Access responsibilities, ownership and contracts explicitly distinguish independent overall opinions from festival-scoped intent/assessments; closely coupled transaction boundaries are justified rather than mechanically splitting every concept.
- [x] #5 Existing ADR0016 promotion/correction and legacy rules are explicitly superseded only where the accepted new behavior requires it; initialization timing, source-aware corrections, proposal ordering and direct opinion editing have concrete examples.
- [x] #6 A proposed ADR, context map and minimal/standard alternatives receive explicit architecture approval before implementation changes boundaries or persistence; approval of this planning task alone is not coding approval.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [x] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed current source/ADR and milestone dependency inspection; preserved pre-existing dirty work on codex/release-3.1.
2. Created the standard-depth decision package with three alternatives, logical ownership/contracts, independent rating examples, ordering/replay/correction/bulk rules and compatibility scope.
3. Extended the glossary and linked the decision from README and business requirements. Recorded all five files immediately through the CLI; changed no curated runtime map or implementation.
4. Owner selected standard on 2026-12-05. Recorded accepted ADR0027 and the three highlighted policies; downstream concrete package/API/persistence approval remains scoped to each task.
5. Passed whitespace/link/status checks, rendered and visually inspected the corrected C4 logical map, and completed the required clean release APK build. Final hashes, commands, applicable exclusions and unsigned-build limitations are in notes.
6. All planning acceptance criteria reconciled; completed documentation decision only. No application behavior, schema, runtime boundary, service, dependency or release changed.
Deviation: temporary Mermaid tooling was isolated under /private/tmp; initial unsupported width flag and browser sandbox failure were corrected and final render passed. No behavior tests were invented for documentation. Logical change list avoids staging pre-existing shared/untracked work.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Completed the TASK-248 planning decision. On 5 December 2026 the owner replied “standard” to the concrete approval request, accepting the standard logical ownership, latest-source proposal ordering, per-row Accept all outcomes and unchanged-source correction exception. ADR0027 records the accepted direction. No product implementation or migration is part of this task.

## Acceptance criteria validation

AC1: independent Slipknot overall3/intent5/assessment4 example.
AC2: archive truth table for missing, equal, differing and reset assessments, with initialization timing.
AC3: individual Accept, Keep current and snapshot-scoped Accept all; accepted opinions stay unchanged until acceptance.
AC4: five logical responsibilities and narrow public contracts; server/cache atomic lifecycle boundaries retained.
AC5: precise partial ADR0016/0017 supersession, direct provenance, correction eligibility and deterministic ordering examples; legacy accepted values preserved.
AC6: explicit owner selection “standard”, 5 December 2026; accepted ADR0027. Concrete package/API/persistence implementation still requires task-specific approval, as stated in the reviewed proposal.
AC7: README and business requirements distinguish accepted future design from deployed behavior; glossary and C4 logical map reconciled.
AC8: document validation, rendered-map inspection and repository-required clean release build completed; evidence and applicable exclusions below. These criteria validate a decision package, not delivery of future rating features.

## How to test

### Automated tests

2026-12-05:
- git diff --check: exit0.
- Read-only Python pathlib/re/hashlib checks: exit0. Relative links in the new decision package and ADR resolve; accepted status/date/scope agree; no stale approval-pending text in those records; all five files have no trailing whitespace and end with newlines.
- Mermaid CLI rendering: exit0 after adapting the installed CLI to --size instead of -w and allowing Chrome outside the sandbox. Command: PUPPETEER_SKIP_DOWNLOAD=true npm exec --cache /private/tmp/wacken-task248-npm --yes --package @mermaid-js/mermaid-cli -- mmdc -p /private/tmp/wacken-task248-validation/puppeteer.json -i /private/tmp/wacken-task248-validation/context.mmd -o /private/tmp/wacken-task248-validation/context.png --size 1800. Tool/cache/config live only under /private/tmp; no repository dependency added.
- JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew :app:clean :app:assembleRelease: BUILD SUCCESSFUL, 53 actionable tasks (46 executed, 7 up-to-date). Sandbox first rejected the Gradle cache lock; the authorized outside-sandbox retry passed. :app:clean removed the prior generated release output before rebuilding.
- Fresh app/build/outputs/apk/release/app-release-unsigned.apk SHA-256: db86b9598281cffccb17dec36bc3a8f81c59370de05b838469855bc6ffbbbaad. This is an unsigned local build, not a designated signed candidate or published release.

Final documentation SHA-256 snapshots:
- backlog/docs/domain-rating-ownership-proposal.md: ed393b8a4ca1b34acc6a00d381d08e638fb3bf29327b8bfb37de0427af2b58e1
- backlog/decisions/0027-rating-language-and-context-ownership.md: 8754f757fa77be7a0888e63c82e13460f1f39b7c8651e34e319b0d1597466cf4
- GLOSSARY.md: 237790faad817c232b6fcd4a29e99cb458aaf0a2d38c7a5db4844aa9d246bcdd
- README.md: 2eb3d5bc17bfefe86c0c2e568d9543bc05d1726129238f39ee45257012ad278d
- backlog/docs/business-requirements.md: 2cfaf2db111a45a5ba5c34dbff3facf910f95b8fe2db4fc0508da12cbb0dcf47

### Manual validation

Compared each planning criterion with the decision package and inspected current PersonalBandRating, archive gateway/use case, correction use case, GroupDecisionPolicy and V016/V017 authority. Current archive still overwrites existing opinions; new behavior is consistently marked implementation-pending.
Rendered and visually inspected /private/tmp/wacken-task248-validation/context.png. Initial long labels overlapped; shortened labels and adjusted offsets, then re-rendered and inspected the final map. Generic logical Boundary avoids misrepresenting application/domain modules as a deployed container. Five responsibilities and six collaboration arrows remain intact; details live in the adjacent contract table.

## TDD / BDD / approval-test evidence

Documentation-only decision work changes no behavior or legacy structure, so product red/green, characterization and mutation controls are not applicable here. No runtime tests are claimed as executed. The accepted package specifies independent expected values, future failure controls and boundary-specific evidence on TASK250-260; TASK266 retains the signed candidate and human acceptance gates. The release build is build evidence only.

## Architecture impact

- Architecture-significant change: accepted future logical ownership and opinion lifecycle; no runtime boundary, API or persistence change implemented.
- Approval received: owner “standard” on 2026-12-05, in response to the concrete TASK248 decision request and its three highlighted policies.
- ADR: accepted ADR0027. Supersedes only conflicting design direction from ADR0016/0017; deployed semantics remain until compatible implementation.
- Groma: instructions read; no Groma-owned file or runtime source ownership changed, so no rescan, baseline refresh or fabricated element reference. Future structural tasks retain their semantic gate.

## README impact

README impact: updated with the accepted standard decision and exact implementation/approval scope; deployed lifecycle retained.

## Business requirements impact

Business requirements impact: updated with accepted future direction and precise BR-099/113 replacement and BR-116 extension; existing rule rows explicitly retain deployed semantics until implementation.

## Diagram impact

Diagram impact: updated with a rendered and visually inspected C4 logical context map in the decision package; curated current-runtime Groma map unchanged.

## ADR impact

ADR impact: created and accepted ADR0027 with dated owner evidence and limited supersession scope.

## Commits / logical change list

1. Decision package and accepted ADR0027.
2. Additive glossary entries, preserving pre-existing canonical/linking terms.
3. README and business requirement accepted-direction pointers.
4. CLI task assignment, plan, acceptance and validation evidence.

No merge or release publication. Logical change list supplied rather than staging pre-existing shared/untracked work, including the original glossary and task file. Baseline f206584264a99f395bc0faee610b99f66df9fc69 on codex/release-3.1; unrelated dirty work preserved.

## Risks and follow-up

TASK250 is the next dependency-ready structural task; it must present its exact moves and contracts before implementation. TASK253-255 require concrete compatible schema/API approval and real SQL/RLS/HTTP, Room/native, pending-work and upgrade checks. No future feature, clean release candidate, production rollout or human release acceptance is claimed by this planning completion.
<!-- SECTION:NOTES:END -->
