---
type: Groma Flow
title: Archive and propose overall opinions
groma:
  id: archive-and-establish-personal-opinions
---

MainActivity runs the supplied archive command on a worker. AppRepositories first synchronizes rating/lock work and refuses unresolved direct/review operations. Model2 V020/V021 archive authority atomically initializes missing overall opinions from positive final performance assessments, preserves existing accepted opinions and proposes differences. Equal/reset/missing values create no proposal; immutable archive receipts make retries safe. Complete own accepted/after snapshots publish under a pending guard. A post-commit read refreshes own proposals without sending decisions; failure retains the confirmed archive and explicit review Refresh recovery. MainActivity then opens the own review list. TASK254/doc-2.

## Steps

| From | To | Action |
| --- | --- | --- |
| [Attendee](../actors/festival-attendee.md) | [mainactivity](../systems/wacken/containers/android-application/components/mainactivity.md) | Archive completed active festival |
| [mainactivity](../systems/wacken/containers/android-application/components/mainactivity.md) | [archivefestivalaction](../systems/wacken/containers/android-application/components/archivefestivalaction.md) | Execute archive worker |
| [archivefestivalaction](../systems/wacken/containers/android-application/components/archivefestivalaction.md) | [addfestivalusecase](../systems/wacken/containers/android-application/components/addfestivalusecase.md) | Invoke supplied command |
| [addfestivalusecase](../systems/wacken/containers/android-application/components/addfestivalusecase.md) | [festivalarchivegateway](../systems/wacken/containers/android-application/components/festivalarchivegateway.md) | Archive selected active festival |
| [festivalarchivegateway](../systems/wacken/containers/android-application/components/festivalarchivegateway.md) | [apprepositories](../systems/wacken/containers/android-application/components/apprepositories.md) | Run supplied pre-sync gateway callback |
| [apprepositories](../systems/wacken/containers/android-application/components/apprepositories.md) | [supabasefestivalarchivegateway](../systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md) | Refuse pending work then call archive |
| [supabasefestivalarchivegateway](../systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md) | [supabasemasterdataclient](../systems/wacken/containers/android-application/components/supabasemasterdataclient.md) | Commit authenticated archive RPC |
| [supabasefestivalarchivegateway](../systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md) | [supabaseratingstateclient](../systems/wacken/containers/android-application/components/supabaseratingstateclient.md) | Fetch acknowledged own rating snapshots |
| [supabasefestivalarchivegateway](../systems/wacken/containers/android-application/components/supabasefestivalarchivegateway.md) | [roomfestivalarchivecache](../systems/wacken/containers/android-application/components/roomfestivalarchivecache.md) | Publish validated snapshot |
| [roomfestivalarchivecache](../systems/wacken/containers/android-application/components/roomfestivalarchivecache.md) | [wackendatabase](../systems/wacken/containers/android-application/components/wackendatabase.md) | Atomically publish unless new pending work exists |
