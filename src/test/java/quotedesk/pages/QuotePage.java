package quotedesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class QuotePage extends BasePage {
    private static final By DESK = By.id("desk");
    private static final By NAME = By.id("name");
    private static final By AGE = By.id("age");
    private static final By COVER = By.id("cover");
    private static final By GET_QUOTE = By.id("get-quote");
    private static final By PREMIUM = By.id("premium");
    private static final By ERROR = By.id("quote-error");
    private static final By ROWS = By.cssSelector("#quotes tbody tr");

    public QuotePage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilReady() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(DESK));
    }

    public void requestQuote(String name, String age, String cover) {
        type(NAME, name);
        type(AGE, age);
        type(COVER, cover);
        click(GET_QUOTE);
    }

    public void waitForPremium(String premium) {
        waitForText(PREMIUM, premium);
    }

    public void waitForError(String text) {
        waitForText(ERROR, text);
    }

    public void waitForRows(int count) {
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, count));
    }
}
