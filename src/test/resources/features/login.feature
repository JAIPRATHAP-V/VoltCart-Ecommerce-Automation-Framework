Feature: Login
  Scenario: Valid user logs in
    Given the user is on the login page
    When the user logs in with "demo@shop.test" and "Demo@123"
    Then the signed in user is "demo@shop.test"

  Scenario Outline: Login is rejected
    Given the user is on the login page
    When the user logs in with "<email>" and "<password>"
    Then the login error is "<message>"

    Examples:
      | email          | password  | message                         |
      | demo@shop.test | Wrong@123 | Invalid email or password       |
      |                |           | Email and password are required |
