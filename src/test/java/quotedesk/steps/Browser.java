package quotedesk.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/** One browser per @ui scenario. PicoContainer shares this object with the step classes. */
public class Browser {
    private WebDriver driver;

    @Before("@ui")
    public void open() {
        boolean headless = !Boolean.getBoolean("headed");
        String name = System.getProperty("browser", "chrome");
        driver = switch (name) {
            case "chrome" -> new ChromeDriver(
                    headless ? new ChromeOptions().addArguments("--headless=new") : new ChromeOptions());
            case "firefox" -> new FirefoxDriver(
                    headless ? new FirefoxOptions().addArguments("-headless") : new FirefoxOptions());
            default -> throw new IllegalArgumentException("Unknown browser: " + name);
        };
    }

    @After("@ui")
    public void close(Scenario scenario) {
        if (driver == null) return;
        if (scenario.isFailed()) {
            scenario.attach(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES), "image/png", "failure");
        }
        driver.quit();
    }

    WebDriver driver() {
        return driver;
    }
}
