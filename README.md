# Selenium + Java BDD framework

[![tests](https://github.com/DShikha11/selenium-java-bdd-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/DShikha11/selenium-java-bdd-framework/actions/workflows/tests.yml)

Browser and API tests written as plain-English scenarios. Built with Selenium WebDriver, Java 21, Cucumber, TestNG and REST Assured.

```gherkin
Scenario: An accepted quote shows its premium and is listed
  Given an agent is signed in
  When they request a quote for "Meera Iyer" aged 52 with cover 100000
  Then the premium shown is 300
  And the list has 1 quote
```

## Run it

You need Java 21, Maven, and Chrome or Firefox.

```bash
mvn test                                  # everything, headless Chrome
mvn test -Dbrowser=firefox
mvn test -Dheaded=true                    # watch the browser
mvn test -Dcucumber.filter.tags=@smoke
mvn test -Dcucumber.filter.tags=@api      # no browser needed
```

The report is written to `target/cucumber-report.html`. Failed browser scenarios have a screenshot attached.

## How it is put together

| Part | Job |
|---|---|
| `features/` | Scenarios a product owner can read |
| `steps/` | Connects scenarios to code. `Browser` opens one browser per UI scenario |
| `pages/` | Page objects: locators and actions |
| `QuoteServer` | A small insurance quote app, started by the tests |

## Design choices

- **Pricing rules are tested through the API, journeys through the browser.** API checks are faster, so boundary values live there.
- **Explicit waits only.** There is no `Thread.sleep` and no implicit wait.
- **The app under test is in the repo.** A red build means a real problem, not a public demo site being down.
- **Each sign in gets its own data.** Scenarios cannot affect each other.

Built with AI assistance (Claude Code). The app and all data are made up for this demo.
