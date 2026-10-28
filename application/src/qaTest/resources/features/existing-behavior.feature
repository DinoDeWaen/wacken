Feature: Existing band rating and festival archive behavior
  These examples preserve the three original application QA checks.
  Native, database and ownership gates remain separate evidence.

  @case-list-rate @task-9
  Scenario: A saved planning rating appears when the band list is reopened
    Given the existing listing and rating application example
    When the attendee rates a band and reopens the list
    Then the list retains the chosen five-star rating

  @case-invalid-rating @task-9
  Scenario: Invalid input leaves the existing rating unchanged
    Given the existing listing and rating application example
    When the attendee submits a rating outside zero through five
    Then the rating is rejected and the list stays unrated

  @case-archive-start @task-150
  Scenario: Archiving the active festival shows the archived start state
    When the owner archives the active festival
    Then the start state has a read-only archive and allows adding a festival
