---
id: doc-1
title: Release candidate test report template
type: specification
created_date: '2026-10-28 15:29'
updated_date: '2026-10-28 15:35'
---
# Release candidate test report template

Status: TEMPLATE ONLY — no candidate APK, automated execution, human test or release approval is claimed.

## Candidate identity

- Candidate ID and version: populated from an explicitly designated build.
- Source SHA: exact clean build record.
- APK SHA256, package, versionCode and signer: verified from the signed APK.
- Baseline: same signer/package, lower versionCode, verified digest.
- Installation: link to the exact candidate artifact; verify its digest.

<!-- testing:auto:start -->
## Automated evidence

Generated from exact-source evidence only. Each required suite is Passed, Failed, Error, Skipped, Blocked, Missing or another explicit retained outcome. Unavailable assertion values stay unavailable. Logs and measured units/denominators link to the HTML dashboard. No result is supplied by this template.
<!-- testing:auto:end -->

## Human checklist

For each changed-feature or regression case, include safe fixture data, preconditions, device/API/appearance, concrete steps and expected result. Include cached startup, rating/list return, offline recovery and supported signed upgrade.

| Case | Result | Tester | UTC date | Environment | Actual outcome | Evidence | Defect | Retest of |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Example only | Not run | | | | | | | |

## Defects and retests

Failed cases create linked Backlog defects only through an explicit command/action. Fixes require a fresh candidate and retained retest evidence. Earlier failures remain visible.

## Owner acceptance

Not accepted. Required automation, human cases and blocking defects must be resolved before explicit owner acceptance of the final source/APK. No publication is authorized by this template.

## Usage

Generate a real document with the candidate command documented in testing/README.md. Regeneration replaces only the automated section and preserves human sections. Every rebuild/fix uses a new candidate ID.
