package quotedesk.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By SIGN_IN = By.id("sign-in");
    private static final By ERROR = By.id("login-error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(String url) {
        driver.get(url);
    }

    public void signIn(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(SIGN_IN);
    }

    public void waitForError(String text) {
        waitForText(ERROR, text);
    }
}
