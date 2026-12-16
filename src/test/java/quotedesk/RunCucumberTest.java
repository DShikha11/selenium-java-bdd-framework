package quotedesk;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "classpath:features",
        glue = "quotedesk.steps",
        plugin = {"pretty", "html:target/cucumber-report.html", "junit:target/cucumber-junit.xml"})
public class RunCucumberTest extends AbstractTestNGCucumberTests {
}
