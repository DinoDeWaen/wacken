---
id: TASK-266
title: >-
  REL: Gate publication on candidate evidence, defect retests and owner
  acceptance
status: To Do
assignee: []
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 15:29'
labels:
  - release-quality
  - release-gate
  - domain-release-quality
milestone: m-6
dependencies:
  - TASK-250
  - TASK-265
  - TASK-256
  - TASK-258
  - TASK-259
  - TASK-260
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want time to test and fix defects before release, not discover them after publication. Wire the new evidence/review loop into release readiness and validate it on this milestone. This is a publication gate and rehearsal, not permission to publish without final owner acceptance.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Given a candidate with failed or missing required automation, untested required human cases or unresolved release-blocking defects, publication cannot be marked ready.
- [ ] #2 Given a defect fix, impacted automation and human retests use the fresh candidate; prior results for changed sources/artifacts are invalidated or explicitly justified as unaffected.
- [ ] #3 The owner explicitly accepts the final candidate report before publication; no unattended automation infers approval from silence or a green build.
- [ ] #4 Exceptional deferrals require an explicit named human decision, rationale and visible risk; unaccepted failures or skips never become passes.
- [ ] #5 The first candidate for this milestone exercises the report, human testing, linked defect and retest workflow end to end, with dry-run defects clearly marked and no fabricated human execution.
- [ ] #6 Release-process documentation makes report generation and this review loop mandatory for every future release while retaining existing signed upgrade, backend rollout and distribution checks; no release number/date/publication is invented by this task.
- [ ] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Dependency scheduling clarification: product/rating scenario prerequisites formerly attached to report generation TASK264 are retained directly on this final release gate. This preserves every existing pre-publication prerequisite while allowing reusable report tooling to be implemented independently. No acceptance criterion or human release gate is removed.
<!-- SECTION:NOTES:END -->
