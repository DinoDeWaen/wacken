---
type: Groma Flow
title: Review own archive proposals
groma:
  id: review-own-archive-proposals
---

A member explicitly reviews own archive differences without changing festival intent or performance quality. Preparation captures the displayed own eligible snapshot before sending bounded immutable batches. Every Accepted, Kept or Conflict outcome is retained before current-state refresh. Partial interruption retries only unconfirmed original batches; unseen arrivals wait. Refresh, Back, theme changes and recreation send no decisions. Local direct drafts and current revision thresholds require explicit reconciliation before outcomes close. TASK255/doc-2.

## Steps

| From | To | Action |
| --- | --- | --- |
| [Attendee](../actors/festival-attendee.md) | [Review](../systems/wacken/containers/android-application/components/opinionreviewactivity.md) | Inspect own cached proposals |
| [Review](../systems/wacken/containers/android-application/components/opinionreviewactivity.md) | [Opinion assembly](../systems/wacken/containers/android-application/components/opinionservices.md) | Choose Accept, Keep or Accept all reviewed |
| [Opinion assembly](../systems/wacken/containers/android-application/components/opinionservices.md) | [Durable review](../systems/wacken/containers/android-application/components/opinionreviewjournal.md) | Retain the original own snapshot and immutable request through the supplied store |
| [Opinion assembly](../systems/wacken/containers/android-application/components/opinionservices.md) | [Review sync](../systems/wacken/containers/android-application/components/opinionreviewsync.md) | Explicitly submit or retry retained batches |
| [Review sync](../systems/wacken/containers/android-application/components/opinionreviewsync.md) | [Review transport](../systems/wacken/containers/android-application/components/supabaseopinionreviewclient.md) | Send exact reviewed revisions and decisions |
| [Review transport](../systems/wacken/containers/android-application/components/supabaseopinionreviewclient.md) | [Supabase](../externals/supabase.md) | Validate and commit per-row outcomes with an immutable receipt |
| [Review sync](../systems/wacken/containers/android-application/components/opinionreviewsync.md) | [Durable review](../systems/wacken/containers/android-application/components/opinionreviewjournal.md) | Retain confirmation before publishing fresh current state |
| [Durable review](../systems/wacken/containers/android-application/components/opinionreviewjournal.md) | [Room](../systems/wacken/containers/android-application/components/wackendatabase.md) | Store original context, outcomes and explicit recovery state atomically |

