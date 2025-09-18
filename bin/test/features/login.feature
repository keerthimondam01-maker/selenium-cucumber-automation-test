Feature: Login
  Scenario: Login with created account
    Given I open the login page
    When I login with created account
    Then I should be logged in

  Scenario: Login with invalid credentials
    Given I open the login page
    When I login with invalid credentials
    Then I should see login error
