@system-api @opt-in @rating-model2 @task-258
Feature: Authoritative overall opinions remain independent from festival intent and performance
  Each example asserts named actual observations from the rollback-only PostgreSQL
  fixture. The same fresh isolated gate also runs HTTP ownership, concurrency,
  replay and failure controls. It does not represent native or human testing.

  @case-opinion-archive-matrix @task-258-ac-1 @task-258-ac-2 @br-078 @br-113 @br-114
  Scenario Outline: Archive and explicit decisions produce exact independent values
    Given the authoritative model2 observation <case>
    When the fresh real rating gate observations are loaded
    Then observation overall is <overall> intent is <intent> performance is <performance>
    And the observation has <count> pending proposals with proposed value <proposed>

    Examples:
      | case                | overall | intent | performance | count | proposed |
      | differing           | 3       | 5      | 4           | 1     | 4        |
      | accepted_four       | 4       | 5      | 4           | 0     | none     |
      | initialized         | 2       | none   | 2           | 0     | none     |
      | equal               | 4       | none   | 4           | 0     | none     |
      | reset               | 2       | none   | 0           | 0     | none     |
      | missing_performance | 3       | none   | none        | 0     | none     |
      | kept                | 3       | 5      | 4           | 0     | none     |

  @case-opinion-all-fresh @task-258-ac-2 @br-118
  Scenario: Accept all applies both eligible reviewed rows exactly once
    Given the authoritative model2 observation all_fresh
    When the fresh real rating gate observations are loaded
    Then observation metric overall equals 4
    And observation metric second_overall equals 5
    And observation metric applied equals 2
    And observation metric replay_safe equals true

  @case-opinion-once-seed @task-258-ac-3 @br-099 @br-100 @br-116
  Scenario Outline: New festival intent uses accepted opinions once
    Given the authoritative model2 observation <case>
    When the fresh real rating gate observations are loaded
    Then observation metric overall equals <overall>
    And observation metric seeded equals <seeded>

    Examples:
      | case                  | overall | seeded |
      | seed_before_review    | 3       | 3      |
      | seed_after_accept     | 5       | 3      |
      | seed_after_direct     | 2       | 3      |
      | seed_after_correction | 2       | 3      |
      | seed_latest_accepted  | 1       | 1      |

  @case-opinion-recovery @task-258-ac-4 @br-105a @br-115 @br-117 @br-119
  Scenario Outline: Real failures and races preserve deterministic recovery invariants
    Given the authoritative model2 observation <case>
    When the fresh real rating gate observations are loaded
    Then observation metric <key1> equals <value1>
    And observation metric <key2> equals <value2>
    And observation metric <key3> equals <value3>

    Examples:
      | case                  | key1          | value1 | key2           | value2 | key3           | value3 |
      | archive_rollback      | overall       | 3      | proposals      | 0      | active         | true   |
      | bulk_rollback         | opinions_same | true   | proposals_same | true   | receipt_absent | true   |
      | archive_retry         | same_receipt  | true   | same_pending   | true   | copies         | 3      |
      | bulk_retry            | applied       | 1      | conflicts      | 1      | same_receipt   | true   |
      | member_scope          | owner         | 1      | friend         | 2      | outsider       | 403    |
      | concurrent_review     | winners       | 1      | replay_safe    | true   | coherent       | true   |
      | concurrent_correction | replay_safe   | true   | coherent       | true   | owner_only     | true   |
      | batch_bound           | status        | 400    | unchanged      | true   | receipt_absent | true   |
