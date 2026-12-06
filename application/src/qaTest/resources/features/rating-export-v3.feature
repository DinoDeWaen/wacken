@application-component @rating-export-v3
Feature: Own cached export explains rating roles without changing existing contracts
  Public export use cases run with controlled cached read ports.
  These examples do not assert database, device or human candidate acceptance.

  @case-export-v3-decisions
  Scenario Outline: Proposed outcomes remain separate from accepted overall taste
    Given an own cached export with overall 3 festival intent 5 and performance 4
    When the member exports schema 3 with a <outcome> proposal outcome
    Then the export separates accepted 3 intent 5 quality 4 proposed 4 and pending 2
    And the proposal row is <outcome> and contains no accepted rating
    And own original dates and correction audit remain and private rows are absent
    And lifecycle schema 2 still has its exact 22-column contract

    Examples:
      | outcome  |
      | pending  |
      | kept     |
      | accepted |
      | conflict |

  @case-export-v3-missing
  Scenario: Missing cached values never become accepted or proposed opinions
    Given an own cached export with overall 3 festival intent 5 and performance 4
    And the cached overall opinion and performance assessment are missing
    When the member exports schema 3 with a none proposal outcome
    Then no accepted or proposed opinion is invented and performance stays blank
    And lifecycle schema 2 still has its exact 22-column contract
