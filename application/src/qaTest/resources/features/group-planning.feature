@task-259 @planning-bdd
Feature: Current group planning and manual choices remain predictable
  Application component examples execute public GroupPlanning and ManualScheduleChoices.
  Repository fixtures store facts only. Offline recovery here means reopening the
  persisted choice map; separate Room/native evidence proves Android persistence.

  @case-group-preferences @task-259-ac-1 @br-007 @br-008 @br-009 @br-011 @br-012
  Scenario Outline: Exact member preferences determine single-performance selection
    Given one planning performance at 18:00 with member intents <ratings>
    When the public group schedule is generated
    Then the planned decision is <decision> and selected count is <count>
    Examples:
      | ratings | decision | count |
      | 5,1,1   | GO       | 1     |
      | 4,1,0   | GO       | 1     |
      | 4,1,1   | NONE     | 0     |
      | 3,0,0   | OPTIONAL | 1     |
      | 3,1,0   | NONE     | 0     |
      | 2,0,0   | OPTIONAL | 1     |
      | 0,0,0   | NONE     | 0     |

  @case-group-conflicts @task-259-ac-2 @br-013 @br-013a @br-018
  Scenario Outline: Timed alternatives retain current winners and ties
    Given overlapping planning acts Alpha at 18:00-19:00 and Beta at 18:20-19:20
    And Alpha has intents <alpha> and Beta has intents <beta>
    When the public group schedule is generated
    Then Alpha is selected with Beta alternative status <status> and decision <decision>
    Examples:
      | alpha | beta  | status             | decision |
      | 5,0   | 4,0   | LOST ALTERNATIVE   | GO       |
      | 4,3   | 4,3   | ⚖ TIED ALTERNATIVE | GO       |
      | 3,3   | 3,0   | LOST ALTERNATIVE   | OPTIONAL |

  @case-group-walking @task-259-ac-2 @br-022 @br-023
  Scenario Outline: Walking is visible context between consecutive selected acts
    Given consecutive selected planning acts on Harder and <stage> with stored distance <stored>
    When the public group schedule is generated
    Then their walking context is <minutes> minutes
    Examples:
      | stage             | stored | minutes |
      | Louder            | none   | 5       |
      | Headbangers Stage | none   | 15      |
      | Louder            | 9      | 9       |

  @case-group-day-cutoff @task-259-ac-2 @br-069
  Scenario Outline: Two AM is the festival-day boundary
    Given one planning performance at <time> with member intents 5
    When the public group schedule is generated
    Then the selected festival day is <day>
    Examples:
      | time  | day        |
      | 01:59 | 2026-07-29 |
      | 02:00 | 2026-07-30 |

  @case-manual-choice-recovery @task-259-ac-3 @br-068
  Scenario: Manual alternative survives offline reopen and clear restores generation
    Given overlapping planning acts Alpha at 18:00-19:00 and Beta at 18:20-19:20
    And Alpha has intents 5,0 and Beta has intents 4,0
    When the public group schedule is generated
    And Beta is manually selected and the choice map is reopened offline
    Then Beta remains selected for the same festival and foreign festival access is rejected
    When the manual planning choice is cleared
    Then Alpha is visible and the persisted choice map is empty

  @case-planning-role-isolation @task-259-ac-4 @br-094 @br-098
  Scenario: Overall and performance edits cannot change a festival schedule
    Given one planning performance at 18:00 with member intents 5
    When the public group schedule is generated
    And overall opinion and performance quality are changed independently
    Then the complete group schedule remains identical
    When that festival planning intent changes to 1
    Then the public group schedule has no selections
