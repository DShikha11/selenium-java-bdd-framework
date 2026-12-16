package quotedesk.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import quotedesk.pages.LoginPage;
import quotedesk.pages.QuotePage;

public class UiSteps {
    private final Browser browser;

    public UiSteps(Browser browser) {
        this.browser = browser;
    }

    @Given("an agent is on the sign in page")
    public void openSignIn() {
        login().open(TestApp.url());
    }

    @Given("an agent is signed in")
    public void signedIn() {
        openSignIn();
        signIn("demo", "demo-pass");
        quotes().waitUntilReady();
    }

    @When("they sign in as {string} with password {string}")
    public void signIn(String username, String password) {
        login().signIn(username, password);
    }

    @When("they request a quote for {string} aged {word} with cover {word}")
    public void requestQuote(String name, String age, String cover) {
        quotes().requestQuote(name, age, cover);
    }

    @Then("the sign in error is {string}")
    public void signInError(String text) {
        login().waitForError(text);
    }

    @Then("the premium shown is {word}")
    public void premiumShown(String premium) {
        quotes().waitForPremium(premium);
    }

    @Then("the quote error is {string}")
    public void quoteError(String text) {
        quotes().waitForError(text);
    }

    @Then("the list has {int} quote(s)")
    public void listHas(int count) {
        quotes().waitForRows(count);
    }

    private LoginPage login() {
        return new LoginPage(browser.driver());
    }

    private QuotePage quotes() {
        return new QuotePage(browser.driver());
    }
}
