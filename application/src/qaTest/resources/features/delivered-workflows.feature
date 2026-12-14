@delivered @application-component
Feature: Delivered festival workflows retain their existing safeguards
  These examples execute public application use cases with controlled ports.
  SQL atomicity, actual devices and presentation require their separate suites.

  Background:
    Given a delivered festival fixture with an active and an archived festival

  @case-band-without-time
  Scenario: An imported band without a performance remains available for rating
    When the member opens the delivered band list without scheduled performances
    Then the uploaded band is visible with unrated 0 and not-scheduled context

  @case-detail-unknown-links
  Scenario: Unknown music metadata does not invent links
    When the member opens the uploaded band's detail without fallback links
    Then both music links are absent and the original biography is readable

  @case-list-detail-rating
  Scenario: List and detail show the same saved planning rating
    When the member saves planning rating 5 and reopens list and detail
    Then both views show explicit planning rating 5

  @case-after-isolation
  Scenario: Recording an after-rating preserves other members and festivals
    When the member records an after-rating of 3 for the active festival
    Then the active after-rating is 3 while the old festival stays 4 and the friend stays 5

  @case-after-reset
  Scenario: Resetting an after-rating records an explicit new operation
    When the member records an after-rating of 3 and then resets it
    Then the reset has value 0 with a new operation and the controlled timestamp

  @case-after-archive-rejected
  Scenario: Normal after-rating edits cannot change an archive
    When the member attempts a normal after-rating edit in the archived festival
    Then the rating is rejected and all stored after-ratings are unchanged

  @case-after-outside-lineup
  Scenario: A band outside the selected lineup cannot receive an after-rating
    When the member rates a band outside the active lineup
    Then the rating is rejected and all stored after-ratings are unchanged

  @case-planning-scope
  Scenario: Editing festival planning cannot change established or after-ratings
    When the member saves planning rating 5 in the active festival
    Then planning is 5 only in that festival while established is 4 and after is 3

  @case-archive-failure
  Scenario: A failed archive transaction cannot claim status-only success
    When the archive gateway fails before acknowledgement
    Then the failure is surfaced and the festival remains active

  @case-archive-absent
  Scenario: An archive request without an active festival does not reach persistence
    When the owner archives after all festivals are already archived
    Then the request is rejected before the archive gateway

  @case-creation-name
  Scenario: A blank festival name cannot reach creation persistence
    When the member submits a blank new festival name
    Then creation is rejected without calling the gateway

  @case-creation-exact-names
  Scenario: Creation preserves exact distinct names for authoritative identity review
    When creation receives duplicated exact names and a case-different name
    Then one gateway request contains two exact distinct names and the trimmed festival name

  @case-creation-conflict
  Scenario: A server-side active-festival conflict is not shown as success
    When creation persistence reports an existing active festival
    Then the returned creation result retains the conflict

  @case-archive-history
  Scenario: Archived history keeps its context and is read-only by default
    When the member opens archived festival history
    Then the archive is read-only and shows the retained planning rating and festival name

  @case-link-no-match
  Scenario: Choosing no match keeps the uploaded band separate
    When the member confirms no matching band
    Then the uploaded lineup identity and metadata stay unchanged

  @case-link-confirmed
  Scenario: Confirmed linking reuses the selected existing metadata
    When the member explicitly links the uploaded band to the catalog candidate
    Then the confirmed link names the existing catalog band and leaves the uploaded lineup unchanged

  @case-metadata-missing-only
  Scenario: Catalog enrichment fills missing fields and preserves a nonempty biography
    When the member enriches missing metadata from the local catalog
    Then the original biography remains and missing music links are filled

  @case-csv-invalid
  Scenario: Invalid CSV review does not silently remove existing data
    When the member reviews a CSV with an invalid band row
    Then no removal is proposed and no master data has been written

  @case-csv-stale
  Scenario: A changed import baseline requires a fresh review
    When master data changes after a valid CSV review
    Then applying the earlier review is rejected without replacing bands

  @case-csv-selective
  Scenario: Accepting an addition preserves a rejected removal and existing metadata
    When the member accepts only the new-band proposal
    Then both uploaded and catalog bands remain with their existing metadata

  @case-export-separate-values
  Scenario: Export keeps established, planning and after-ratings separate
    When the member exports established 4 planning 5 and after 3
    Then the CSV has separate typed rows with exact values and member scope

  @case-correction-member
  Scenario: Another member's archived review cannot be submitted
    When the member submits an archived correction reviewed for someone else
    Then the correction is rejected before the correction gateway

  @case-correction-active
  Scenario: Active festival edits cannot enter archived correction mode
    When the member requests archived correction review for the active festival
    Then the correction is rejected before the correction gateway
