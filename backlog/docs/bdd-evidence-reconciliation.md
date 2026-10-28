# Historical BDD evidence reconciliation

TASK-257, 2026-10-28. Reconstructed through Backlog CLI reads of all completed tasks:
exactly16 (excluding TASK-9 baseline and TASK-249 design) have BDD-related acceptance
criteria. No original audit document was found; this is a reproducible reconstruction,
not a claim to have recovered that document. `testing/catalog.json` retains criterion
text and revision. Historical Done status is not rewritten as current test evidence.

The three original QA examples now run as Cucumber scenarios. They establish
listing/rating, invalid input and archive start-state only. The old JUnit helpers
remain for characterization but the QA task selects only the Cucumber suite, so
those examples are not counted a second time. Native/API/unit tests remain separate.

| Task | Historical BDD criterion | Reconciliation |
| --- | --- | --- |
| TASK-32 | #8 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-33 | #12 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-69 | #6 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-150 | #5 | Archive start-state partially mapped to case-archive-start; full UI/history/invariant coverage is not claimed. |
| TASK-151 | #6 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-153 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-154 | #4 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-155 | #5 | Archive start-state partially mapped to case-archive-start; full UI/history/invariant coverage is not claimed. |
| TASK-216 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-217 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-218 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-220 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-241 | #4 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-207 | #5 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-213 | #1 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |
| TASK-238 | #4 | Feature-specific Cucumber gap; generic QA3 does not validate this criterion. Existing unit/native/API evidence must be linked separately. |

Later ADR0016/release3.0 behavior supersedes some older lifecycle/prefill/UI rules.
Preserve those historical criteria rather than executing obsolete expectations.
TASK-258–260 expand business features after their product dependencies; missing
coverage remains visible. None of these gaps is reported as an automated pass.

