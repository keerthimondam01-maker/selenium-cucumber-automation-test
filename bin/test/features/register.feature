Feature: Register Account
  Scenario: Register account happy path
    Given I open the registration page
    When I register with valid details
    Then I should see account success page

  Scenario: Registration code-first validations
    Given I open the registration page
    When I run code-first registration validations
    Then I should see no validation misses
