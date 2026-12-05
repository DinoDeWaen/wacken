---
id: TASK-256
title: 'US: Explain and export overall taste, festival intent and performance quality'
status: To Do
assignee: []
created_date: '2026-10-27 06:54'
labels:
  - ratings
  - exports
  - android
  - domain-release-quality
milestone: m-5
dependencies:
  - TASK-253
  - TASK-255
priority: high
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
As a member, I want screens and CSV reports to explain which question each rating answers. Align wording and read models with the accepted domain model while preserving independent values and export compatibility.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Band/detail/archive views label overall band preference, selected-festival desire to attend and performance assessment distinctly; Slipknot3/5 remains understandable.
- [ ] #2 Accepted values and pending proposed changes are distinguishable; a declined or unresolved proposal never appears as an accepted opinion.
- [ ] #3 Own cached exports retain established contracts or offer an explicitly versioned alternative with the three roles and appropriate provenance; other members private history is not exported.
- [ ] #4 Existing snapshot values, original event dates and correction audit remain intact across direct opinion edits and proposal acceptance.
- [ ] #5 BDD and native/export contract tests cover missing values, archived context, accepted/kept proposals and offline export without changing scheduling input.
- [ ] #6 README documents the resulting behavior, commands or architecture; business requirements, diagram and ADR impacts are reconciled with current sources and recorded using canonical delivery-governance wording.
- [ ] #7 Relevant BDD/TDD or pre-refactor characterization and meaningful failure controls pass; reproducible manual checks, exact-source results, finalized plan and the complete validation package are recorded before merge or Done.
<!-- AC:END -->
