---
id: TASK-266
title: >-
  REL: Gate publication on candidate evidence, defect retests and owner
  acceptance
status: To Do
assignee:
  - '@codex'
created_date: '2026-10-27 06:55'
updated_date: '2026-10-28 19:48'
labels:
  - release-quality
  - release-gate
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-250
  - TASK-265
  - TASK-256
  - TASK-258
  - TASK-259
  - TASK-260
modified_files:
  - scripts/tests/test_testing_gate.py
  - scripts/testing_gate.py
  - scripts/tests/test_testing_evidence.py
  - scripts/testing.py
  - scripts/tests/test_testing_release.py
  - scripts/testing_release.py
  - testing/README.md
  - backlog/docs/release-process.md
  - README.md
  - backlog/docs/business-requirements.md
  - scripts/tests/test_testing_dashboard.py
  - scripts/testing_dashboard.py
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As the release owner, I want time to test and fix defects before release, not discover them after publication. Wire the new evidence/review loop into release readiness and validate it on this milestone. This is a publication gate and rehearsal, not permission to publish without final owner acceptance.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Given a candidate with failed or missing required automation, untested required human cases or unresolved release-blocking defects, publication cannot be marked ready.
- [x] #2 Given a defect fix, impacted automation and human retests use the fresh candidate; prior results for changed sources/artifacts are invalidated or explicitly justified as unaffected.
- [x] #3 The owner explicitly accepts the final candidate report before publication; no unattended automation infers approval from silence or a green build.
- [x] #4 Exceptional deferrals require an explicit named human decision, rationale and visible risk; unaccepted failures or skips never become passes.
- [ ] #5 The first candidate for this milestone exercises the report, human testing, linked defect and retest workflow end to end, with dry-run defects clearly marked and no fabricated human execution.
- [x] #6 Release-process documentation makes report generation and this review loop mandatory for every future release while retaining existing signed upgrade, backend rollout and distribution checks; no release number/date/publication is invented by this task.
- [x] #7 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #8 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Completed candidate-readiness assessment and named owner decisions at the CLI/Backlog document boundary.
2. Added exact source/APK/report binding, retained blocking defect closure+fresh human retest checks, named risk deferrals and nondeferrable delivery prerequisites.
3. Implemented candidate APK before/after binding in the collector and public-boundary failure controls.
4. Updated mandatory release process, README, testing guide and current requirements; validated 19 reporting controls and dependency audit/YAML/diff hygiene.
5. Still required: finish product/BDD prerequisites; run real signed candidate, human cases, actual linked defect/retest rehearsal, exact-candidate validation and explicit owner review before Done/merge/publication.
Approved ADR0025. Deviation: reusable gate tooling delivered independently; real candidate rehearsal cannot be truthfully completed before prerequisites and human execution.

Continuation: validate the reusable gate/dashboard against broader real local JVM, Android unit, coverage and lint suites; retain missing native/backend/candidate evidence honestly. Await scope clarification before entering the separate domain/rating prerequisite milestone.

End-to-end validation exposed a duplicate Automation filter/section HTML ID; add a failing navigation regression before renaming the filter binding and revalidate the browser route.

Completed navigation regression/fix and browser verification, including sticky-header landing position; preserve broad local suite evidence and regenerate against the final committed tooling source. Real candidate/human rehearsal and product prerequisite work remain outstanding.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Implementation summary

Implemented the reusable publication-readiness and explicit owner-decision tooling. Missing/failed/skipped automation, incomplete required human cases, unresolved blocking defects, missing fresh-candidate retests and unfinished delivery prerequisites block readiness. Native/upgrade evidence requires an unchanged candidate APK binding. Owner decisions bind exact source/APK/report digest; report changes invalidate approval. Named risk deferrals remain visible without changing failures into passes.

TASK266 remains In Progress: the real first candidate/human rehearsal (criterion5) and exact-candidate validation remain outstanding. TASK250/256/258/259/260 are unfinished delivery prerequisites and remain enforced. No candidate, release date/version, human execution, acceptance, tag or publication was invented.

## Acceptance criteria validation

1–4: automated failure controls and real isolated Backlog CLI integration validate conservative readiness, fresh-artifact retests, explicit owner decision and named source/report-bound deferrals. Unfinished delivery prerequisites cannot be deferred.
5: NOT COMPLETE. Only explicit synthetic fixture executions/decisions exist; a real signed candidate and owner execution are still required.
6–7: release process and README require the gate before every future tag/publication while retaining all existing upgrade/backend/distribution checks. Business requirements reconcile current tooling versus unfinished rehearsal.
8: reporting controls pass; real candidate validation remains open.

## How to test

### Automated tests

python3 -m unittest discover -s scripts/tests -p 'test_testing*.py'
19 tests passed, including real temporary Backlog docs/tasks, explicit fixture candidate fail/defect/retest, fixture owner review, readiness and invalidation on report edit. Test SDK/APK/owner values are clearly synthetic.
git diff --check passed. CI YAML parsed with Ruby YAML. npm audit --prefix tools/testing --omit=dev reports0 vulnerabilities in installed dependency graph; this does not fix the documented prebuilt Allure browser asset limitation.

### Manual validation

Public CLI integration exercises temporary Backlog documents and tasks. The dashboard was inspected in browser, including case filtering, Allure case detail/steps and attached plaintext log. Final preview refresh will retain real local runs and visibly missing other suites. Remote CI has not run; no actual candidate report/owner decision exists.

## TDD / BDD / approval-test evidence

Added gate BDD-oriented tests before implementation (red: missing module), then implemented assessment. Added artifact-binding failure control before collector support (red: unrecognized option), then captured before/after APK digest. Added CLI review/readiness integration before gate-task support (red: unrecognized option). Green controls cover missing/failed/skipped/dirty/wrong-source/wrong-artifact evidence, incomplete manual outcomes, absent owner decision, closed defect without fresh retest, incomplete deferral, nondeferrable prerequisite, changed artifact during a test and changed report after approval.

## Architecture impact

Architecture-significant change: within the approved evidence/report/explicit-action contracts.
Approval received: owner approved standard Allure proposal and cases.
ADR: accepted ADR0025.
ADR impact: none, because no new runtime dependency, application/domain layer or browser write service was added.

## README impact

README impact: updated publication readiness, explicit review, exact-artifact and remaining rehearsal status; full guide in testing/README.md.

## Business requirements impact

Business requirements impact: updated implemented review/gate behavior and explicitly outstanding real candidate/product-specific prerequisites.

## Diagram impact

Diagram impact: none, because the existing tooling-to-Backlog boundary and deployment remain unchanged.

## Commits / logical change list

Gate assessment and owner-decision digest; unchanged candidate artifact binding; named deferrals; isolated CLI and failure controls; mandatory release-process/README/requirements updates.

## Risks and follow-up

Do not mark this task Done or merge/publish on fixture tests. Complete TASK250/256/258/259/260, designate a clean signed candidate and run all required suites/manual cases plus genuine defect/retest rehearsal, then obtain explicit owner acceptance. Candidate registries, artifacts, report documents and evidence must travel together. Commands record trusted explicit owner actions; they do not authenticate identities or publish releases. Avoid concurrent document editing because Backlog has no atomic independent-editor CAS. Existing prebuilt Allure DOMPurify limitation remains restricted/documented. Remote CI still requires a pushed branch and actual run.

Continuation requested by the owner after reconfirming the standard proposal. The remaining BDD prerequisites remain To Do. Continuing independent real-suite collection and dashboard validation; asking whether the separate prerequisite product work should also be included. This is not release-candidate acceptance.

Broader local validation completed: application 163/163 and infrastructure 29/29 passed. Android debug and release unit variants each reported 257 passed and 16 skipped backend-fixture cases; skips remain skipped under the documented fixture policy. Domain/application JaCoCo reports and configured test-finalizer coverage verification passed; line coverage was 374/439 and 1530/1709 respectively. Android lint passed. Smoke-runner safety 3 tests, signed-upgrade runner safety 8 tests and test-image safety 6 tests passed. These checks are not native device/backend execution or a real signed-candidate rehearsal. Exact records and sanitized logs are retained in .local/testing-evidence. A final collection after this progress commit will align the preview to one unchanged source state. The separate prerequisite scope question remains pending.

End-to-end dashboard validation found duplicate HTML IDs on the Automation filter and section: the navigation anchor landed on the filter. Added a public generated-HTML regression requiring unique IDs and exactly one semantic content target per navigation fragment (red: 13 IDs versus 12 unique). Renamed the filter/JavaScript binding and offset section anchors below sticky filters. Browser verification confirms one SECTION target, visible heading below filters and working manual/all automation filtering (0 then 3 visible catalog cases). Full reporting controls passed (19 tests); diff hygiene passed. README impact: none for this navigation correction, because existing documented navigation and filtering remain the intended behavior. Business requirements impact: none for this correction, because no business policy changed. Diagram impact: none, because reporting boundaries are unchanged. ADR impact: none, because this is a presentation bug fix within ADR0025. Evidence import rehearsal successfully preserved all 23 retained real records and logs. No additional application/runtime changes were made.

Owner scope clarification: move the product-dependent final release/candidate rehearsal to the domain/release-quality milestone. Reusable dashboard/review tooling is implemented; genuine candidate/human acceptance and existing product dependencies remain unchanged. Independent retrospective BDD and test inventory work continue in Testing dashboard.
<!-- SECTION:NOTES:END -->
