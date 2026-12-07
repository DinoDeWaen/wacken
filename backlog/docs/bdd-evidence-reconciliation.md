# Historical BDD evidence reconciliation

TASK-257, 2026-10-28. Reconstructed through Backlog CLI reads of all completed tasks:
exactly16 (excluding TASK-9 baseline and TASK-249 design) have BDD-related acceptance
criteria. No original audit document was found; this is a reproducible reconstruction,
not a claim to have recovered that document. `testing/catalog.json` retains criterion
text and revision. Historical Done status is not rewritten as current test evidence.

The three original QA examples are retained. TASK267 adds 23 application-component
scenarios for already implemented behavior and two opt-in system/API contract
scenarios. The default QA run executes 26 cases; the two system/API cases execute
the unchanged real PostgreSQL/PostgREST scripts in their mandatory CI API gates.
They check existing contracts, including canonical creation/seeding, rollback,
replay and the 4→5/3→archive3→next3 lifecycle; they are not future domain changes. The old JUnit helpers
remain for characterization but the QA task selects only the Cucumber suite, so
those examples are not counted a second time. Native/API/unit tests remain separate.

| Task | Historical BDD criterion | Current reconciliation |
| --- | --- | --- |
| TASK-32 | #8 | No new Cucumber mapping. Historical completed task evidence is retained. Generic QA execution does not establish feature-specific Cucumber coverage. Existing native/unit/API evidence remains separate; no new validation claimed. Older lifecycle/prefill/UI rules may be superseded by ADR0016 and release3.0. |
| TASK-33 | #12 | `case-list-detail-rating`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-69 | #6 | No new Cucumber mapping. Criterion explicitly permits focused domain/application tests instead of BDD. Existing ScheduleManualSelectionsTest and native CriticalFlowsAndroidTest must be shown at their actual levels; future ownership refactor remains TASK259 in the domain milestone. |
| TASK-150 | #5 | `case-archive-start`, `case-archive-absent`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-151 | #6 | `case-creation-name`, `case-creation-exact-names`, `case-creation-conflict`, `case-api-creation`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-153 | #5 | `case-planning-scope`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-154 | #4 | `case-api-creation`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-155 | #5 | `case-archive-start`, `case-after-archive-rejected`, `case-archive-history`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-216 | #5 | `case-after-isolation`, `case-after-reset`, `case-after-outside-lineup`, `case-api-rating`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-217 | #5 | `case-api-creation`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-218 | #5 | `case-archive-failure`, `case-api-rating`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-220 | #5 | `case-correction-member`, `case-correction-active`, `case-api-rating`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |
| TASK-241 | #4 | `case-link-no-match`, `case-link-confirmed`, `case-metadata-missing-only`, `case-csv-invalid`, `case-csv-stale`, `case-csv-selective`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-207 | #5 | `case-band-without-time`, `case-detail-unknown-links`. Current application-component BDD added; inspect each case scope. Historical Done status is not new SQL/native/UI/release evidence. Old 0–4/hover, latest-history prefill and unconditional read-only assumptions may be superseded by current requirements. |
| TASK-213 | #1 | No new Cucumber mapping. Historical release gate combines unit/BDD/integration/native and human acceptance. New application BDD cannot retrospectively certify that release or fabricate human review. |
| TASK-238 | #4 | `case-export-separate-values`, `case-api-rating`. Executable application and/or real SQL/HTTP system-contract BDD now linked. System-contract scenarios run only when explicitly selected and in their mandatory CI API gates. Native/UI/release evidence remains separate; older superseded requirements are not restored. |

Later ADR0016/release3.0 behavior supersedes some older lifecycle/prefill/UI rules.
Preserve those historical criteria rather than executing obsolete expectations.
TASK-258–260 now belong to the domain milestone and expand future business
features after their product dependencies. Existing native assertions such as
CriticalFlowsAndroidTest, FestivalArchiveAndroidTest and AppearanceAndroidTest
remain separate; application BDD cannot certify layouts, focus, scrolling,
font scaling, actual Room migration or physical usability. Missing coverage remains visible. None of these gaps is reported as an automated pass.

