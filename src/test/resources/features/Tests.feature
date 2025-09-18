Feature: Registration and Login Tests

  Background:
    Given I launch the application

  Scenario Outline: Verify user is able to create account with valid details
    When I navigate to Registration page
    And I register with firstname "<firstname>", lastname "<lastname>", email "<email>", telephone "<telephone>", password "<password>", confirm password "<confirm>", and privacy "<privacy>"
    Then I should see "<expected_result>"
    And I should see account success page

    Examples:
      # Positive test case - successful registration
      | firstname | lastname | email        | telephone  | password    | confirm     | privacy | expected_result |
      | John      | Doe      | RANDOM_EMAIL | 1234567890 | Password123 | Password123 | true    | success         |

  Scenario: Registration code-first validations using Strategy Pattern
    When I navigate to Registration page
    When I run code-first registration validations
    Then I should see no validation misses

  Scenario: Login with created account
    When I navigate to Login page
    And I login with created account
    Then I should be logged in

  Scenario: Login code-first validations using Strategy Pattern
    When I navigate to Login page
    And I run code-first login validations
    Then I should see no login validation misses



