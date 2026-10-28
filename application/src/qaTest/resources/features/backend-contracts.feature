@system-api @opt-in
Feature: Authoritative delivered lifecycle contracts
  These scenarios execute the existing real PostgreSQL/PostgREST assertion suites.
  They are system/API checks, not application fakes or native-device validation.

  @case-api-creation
  Scenario: Real creation preserves canonical reuse, own seeding, rollback and replay
    When the isolated real festival creation contract is executed
    Then every existing creation SQL and HTTP assertion passes

  @case-api-rating
  Scenario: Real archive and corrections preserve the delivered four-five-three lifecycle
    When the isolated real rating lifecycle contract is executed
    Then every existing rating SQL and HTTP assertion passes
