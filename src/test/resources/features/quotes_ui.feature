@ui
Feature: Insurance quotes in the browser

  Scenario: Wrong password is refused
    Given an agent is on the sign in page
    When they sign in as "demo" with password "wrong"
    Then the sign in error is "Wrong username or password"

  @smoke
  Scenario: An accepted quote shows its premium and is listed
    Given an agent is signed in
    When they request a quote for "Meera Iyer" aged 52 with cover 100000
    Then the premium shown is 300
    And the list has 1 quote

  Scenario Outline: Invalid details are refused: <case>
    Given an agent is signed in
    When they request a quote for "<name>" aged <age> with cover <cover>
    Then the quote error is "<error>"
    And the list has 0 quotes

    Examples:
      | case       | name | age | cover   | error                          |
      | blank name |      | 35  | 100000  | Customer name is required      |
      | too young  | Asha | 17  | 100000  | Age must be 18 to 70           |
      | too old    | Asha | 71  | 100000  | Age must be 18 to 70           |
      | low cover  | Asha | 35  | 9999    | Cover must be 10000 to 1000000 |
      | high cover | Asha | 35  | 1000001 | Cover must be 10000 to 1000000 |
