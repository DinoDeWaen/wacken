@control
Feature: Intentional runner failures
  These negative controls are excluded from ordinary QA execution.

  @undefined
  Scenario: Undefined steps fail the build
    When an intentionally undefined control step is executed

  @pending
  Scenario: Pending steps fail the build
    When an intentionally pending control step is executed

  @failure
  Scenario: Assertion failures fail the build
    When an intentionally failing control assertion is executed
