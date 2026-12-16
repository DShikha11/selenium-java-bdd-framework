@api
Feature: Insurance quotes API

  @smoke
  Scenario Outline: Premium is right at each pricing boundary
    Given an API client is signed in
    When it posts a quote for age <age> and cover <cover>
    Then the response status is 201
    And the response premium is <premium>

    Examples:
      | age | cover   | premium |
      | 18  | 100000  | 200     |
      | 49  | 100000  | 200     |
      | 50  | 100000  | 300     |
      | 70  | 100000  | 300     |
      | 35  | 10000   | 20      |
      | 35  | 1000000 | 2000    |

  Scenario Outline: Values outside the limits are refused
    Given an API client is signed in
    When it posts a quote for age <age> and cover <cover>
    Then the response status is 422
    And the response error is "<error>"

    Examples:
      | age | cover   | error                          |
      | 17  | 100000  | Age must be 18 to 70           |
      | 71  | 100000  | Age must be 18 to 70           |
      | 35  | 9999    | Cover must be 10000 to 1000000 |
      | 35  | 1000001 | Cover must be 10000 to 1000000 |

  Scenario: Listing quotes needs a sign in
    When a client lists quotes without signing in
    Then the response status is 401
