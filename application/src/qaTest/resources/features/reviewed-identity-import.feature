@task-260 @identity-import-bdd
Feature: Reviewed identity and imports preserve existing facts
  Application component tests use controlled catalog/provider/persistence ports.
  Canonical SQL identity, alias seeding, atomicity and Summer Breeze creation are
  established separately by the linked real creation gate, not simulated here.

  Background:
    Given a reviewed identity fixture with a stable festival and retained opinions

  @case-local-csv-case-only @task-289-ac-1 @task-289-ac-2 @br-034
  Scenario: Case-only names reuse the catalog while new bands are imported
    When local CSV contains a case-only existing name and a new band
    Then the lineup contains the original canonical band and the new band

  @case-local-csv-explicit-identity @task-285-ac-3 @task-285-ac-7 @br-034
  Scenario Outline: Local CSV import requires an explicit decision for a different spelling
    When local CSV identity review receives a different spelling and the reviewer chooses <choice>
    Then the local CSV lineup uses <name> while canonical metadata and opinions are preserved
    Examples:
      | choice   | name         |
      | match    | Uploaded Act |
      | separate | Uploaded Actt |

  @case-identity-search @task-260-ac-1 @br-107
  Scenario Outline: Searching candidates never silently changes identity
    When identity review searches for <term>
    Then exactly <count> candidates are visible and no identity or opinion is written
    Examples:
      | term       | count |
      | Known      | 2     |
      | NoSuchBand | 0     |

  @case-identity-choice @task-260-ac-1 @br-107
  Scenario Outline: An explicit candidate or no-match controls the lineup
    When the identity reviewer chooses <choice>
    Then the lineup uses <name> and retains uploaded label Uploaded Act
    And accepted opinions remain attached to their original identity
    Examples:
      | choice    | name         |
      | Known One | Known One    |
      | no-match  | Uploaded Act |

  @case-metadata-evidence @task-260-ac-2 @br-111 @br-112
  Scenario Outline: Metadata evidence is proposed before explicit acceptance
    When the metadata provider returns a sourced image proposal and the reviewer chooses <choice>
    Then the image is <image> while existing biography and music link are retained
    And the proposal retains its provider source URL and candidate name
    Examples:
      | choice | image                       |
      | accept | https://images.test/reviewed |
      | cancel | none                        |

  @case-metadata-stale-link-protected @task-260-ac-2 @br-111
  Scenario: An accepted stale metadata proposal cannot overwrite an existing link
    When an existing music link receives a replacement metadata proposal
    Then the original music link is retained and the replacement is skipped

  @case-import-known-new @task-260-ac-3 @br-034 @br-035
  Scenario: Accepting a new lineup band preserves rejected removal and canonical metadata
    When CSV review adds New Act and the reviewer accepts only its addition
    Then both uploaded and new bands remain in the festival with known catalog metadata retained
    And accepted opinions remain attached to their original identity

  @case-import-rejection @task-260-ac-3 @br-033 @br-034
  Scenario Outline: Rejected or invalid import rows preserve existing data
    When CSV review receives <kind> rows and the reviewer attempts <choice>
    Then no catalog lineup or opinion data changes
    Examples:
      | kind      | choice |
      | valid     | reject |
      | invalid   | accept |
      | duplicate | accept |

  @case-import-persistence-failure @task-260-ac-3 @br-034
  Scenario: A failed import transaction cannot report success
    When the import transaction is unavailable before persistence
    Then the import fails and no catalog lineup or opinion data changes

  @case-stable-reference-rename @task-260-ac-4 @br-106 @br-108
  Scenario: Metadata and festival renaming preserve canonical rating references
    When accepted metadata changes and the active festival is renamed
    Then the canonical band and festival references remain stable with retained opinions

  @case-verified-music-evidence @task-260-ac-1 @task-260-ac-2 @br-036 @br-111 @br-112
  Scenario Outline: Corroborated artist evidence and approval govern missing music links
    When music discovery receives <evidence> evidence and the reviewer chooses <choice>
    Then music review state is <state> and the missing Spotify profile is <saved>
    And the original biography and existing YouTube profile remain unchanged
    Examples:
      | evidence    | choice | state     | saved |
      | verified    | accept | REVIEW    | yes   |
      | verified    | cancel | REVIEW    | no    |
      | name-only   | accept | REVIEW    | no    |
      | ambiguous   | accept | REVIEW    | no    |
      | absent      | accept | NO_MATCH  | no    |
      | interrupted | accept | CANCELLED | no    |
