package quotedesk.steps;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

public class ApiSteps {
    private String token;
    private Response response;

    @Given("an API client is signed in")
    public void signIn() {
        token = request().body(Map.of("username", "demo", "password", "demo-pass"))
                .post("/api/login")
                .then().statusCode(200).extract().path("token");
    }

    @When("it posts a quote for age {int} and cover {int}")
    public void postQuote(int age, int cover) {
        response = request().auth().oauth2(token)
                .body(Map.of("name", "Asha Rao", "age", age, "cover", cover))
                .post("/api/quotes");
    }

    @When("a client lists quotes without signing in")
    public void listWithoutToken() {
        response = request().get("/api/quotes");
    }

    @Then("the response status is {int}")
    public void status(int expected) {
        response.then().statusCode(expected);
    }

    @Then("the response premium is {int}")
    public void premium(int expected) {
        response.then().body("premium", equalTo(expected));
    }

    @Then("the response error is {string}")
    public void error(String expected) {
        response.then().body("error", equalTo(expected));
    }

    private static RequestSpecification request() {
        return given().baseUri(TestApp.url()).contentType(ContentType.JSON);
    }
}
