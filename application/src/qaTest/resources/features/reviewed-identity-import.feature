@task-260 @identity-import-bdd
Feature: Reviewed identity and imports preserve existing facts
  Application component tests use controlled catalog/provider/persistence ports.
  Canonical SQL identity, alias seeding, atomicity and Summer Breeze creation are
  established separately by the linked real creation gate, not simulated here.

  Background:
    Given a reviewed identity fixture with a stable festival and retained opinions

  @case-local-csv-explicit-identity @task-285-ac-3 @task-285-ac-7 @br-034
  Scenario Outline: Local CSV import requires an explicit match or separate decision
    When local CSV identity review receives an uppercase spelling and the reviewer chooses <choice>
    Then the local CSV lineup uses <name> while canonical metadata and opinions are preserved
    Examples:
      | choice   | name         |
      | match    | Uploaded Act |
      | separate | UPLOADED ACT! |

  @case-identity-search @task-260-ac-1 @br-107
  Scenario Outline: Searching candidates never silently changes identity
    When identity review searches for <term>
    Then exactly <count> candidates are visible and no identity or opinion is written
    Examples:
      | term       | count |
      | Known      | 2     |
      | NoSuchBand | 0     |

  @case-identity-choice @task-260-ac-1 @br-107
  Scenario: An explicit candidate confirms a canonical link without rewriting lineup facts
    When the identity reviewer chooses Known One
    Then the confirmed link names Known One and the uploaded lineup stays unchanged
    And accepted opinions remain attached to their original identity

  @case-identity-no-match @task-260-ac-1 @br-107
  Scenario: No-match leaves the uploaded identity unresolved
    When the identity reviewer chooses no-match
    Then no confirmed link is stored and the uploaded lineup stays unchanged
    And accepted opinions remain attached to their original identity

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

  @case-local-csv-canonical-review @task-282 @task-282-ac-2 @task-282-ac-3 @task-282-ac-4 @task-282-ac-5 @task-282-ac-9 @task-282-ac-10 @br-034 @br-043 @br-092
  Scenario Outline: An explicitly reviewed spelling retains the canonical lineup
    When the existing lineup is reimported with a different CSV ID and a <spelling> spelling
    Then explicit identity confirmation produces no lineup changes or persistence writes
    And accepted opinions remain attached to their original identity
    Examples:
      | spelling         |
      | internal-spacing |
      | confirmed-alias  |

  @case-local-csv-case-skip @task-283 @task-283-ac-1 @task-283-ac-2 @task-283-ac-4 @br-034 @br-043
  Scenario: A case-only lineup reimport skips existing bands
    When the existing lineup is reimported with a different CSV ID and a capitalisation spelling
    Then the case-only import needs no identity choices and writes nothing
    And accepted opinions remain attached to their original identity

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
