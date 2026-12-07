# ADR 0025: Allure testing dashboard and Backlog release documents

## Status

Accepted, 2026-10-28. The owner explicitly approved the standard proposal in
TASK-249: the test cases are accepted and Allure is the selected reporting tool.
This approval does not constitute human acceptance of a release candidate.

## Context

Existing JVM, Android, SQL/API, architecture, lint and upgrade checks produce
different outputs. Owners need attributable results, acceptance gaps and release
review in one workflow. The owner chose HTML for exploration and Backlog.md
documents for release test reports, preferring existing tools over custom UI.

## Decision

Use developer-only Allure Report 3 (initial exact npm version 3.22.1), a small
generated HTML coverage/readiness entry page and versioned JSON evidence bundles.
Keep local retained evidence in ignored storage and retain CI report artifacts.

TASK-263 isolates npm dependencies under `tools/testing` and overrides the
DOMPurify Node dependency to3.4.17. Prebuilt Allure browser assets remain a
documented limitation. The adapter accepts escaped plain text only, excludes
raw HTML/DOM attachments and sanitizer hooks, strips default analytics scripts
and adds a local-only CSP. See the testing guide before expanding report input.
Use Cucumber-JVM on JUnit Platform in the existing application QA source set;
pin a compatible version and keep dependencies out of Android runtime code.

TASK-257 validated Cucumber-JVM7.20.1 with JUnit Platform suite1.11.4 and the
existing JUnit5.11.4 baseline. These exact test-only versions are selected.
The three QA examples execute once through Cucumber; control scenarios are
excluded normally and intentionally selected for runner failure verification.

Use existing test reports where possible. Structured wrappers describe SQL/API,
lint, architecture and upgrade stages without inventing assertion-level detail.
Preserve original case IDs, source revision, run/attempt/environment identity,
missing/skipped/blocked statuses, unavailable values and safe artifact links.
Allure presentation counts never replace the richer readiness policy.

Generate release-candidate reports through supported Backlog document commands.
Preserve human results separately from regenerated automation sections. Defects
use explicit owner actions and supported Backlog task commands. Manual acceptance
is tied to the exact source and APK digest; automation cannot infer it.

Start with local files and downloadable CI artifacts. No hosted database, public
deployment, paid service, new credentials or continuous write server is selected.
The detailed contract and negative controls are in the linked proposal.

## Consequences

Reuse Allure for execution detail, filtering and trends. Maintain only the small
Backlog-specific catalog/coverage and evidence integration. Pin dependencies and
test imports, retries, malformed/missing results and manual-report preservation.
Retained history is bounded and incomplete history is labelled. Published bundles
must exclude secrets/member data and escape untrusted content.

The full milestone retains dependencies on unfinished rating and domain tasks;
those future scenarios stay pending until their behavior exists. No product
behavior or source-of-truth rating rule changes are authorized by this decision.

## Alternatives considered

- Minimal: built-in Gradle/Cucumber reports with a custom index; more bespoke
  work for historical execution views.
- Standard (selected): Allure plus small coverage/report integration.
- Maximum: hosted test management or a custom service/database; unnecessary
  operational and access-control cost for the current owner workflow.

## Links

- TASK-249 and TASK-257–266, milestone Testing dashboard (m-6).
- [Approved proposal](../docs/testing-dashboard-proposal.md).
- [Testing strategy](../docs/testing-strategy.md).
- [Release process](../docs/release-process.md).
