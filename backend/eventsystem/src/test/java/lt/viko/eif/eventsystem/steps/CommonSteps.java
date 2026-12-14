package lt.viko.eif.eventsystem.steps;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import lt.viko.eif.eventsystem.dto.SignupRequest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CommonSteps {
    private static final String BASE_URI = "http://localhost:8080";
    private final SharedState state;

    public CommonSteps(SharedState state) {
        this.state = state;
    }

    @Before
    public void setUp() {
        RestAssured.reset();
        RestAssured.baseURI = BASE_URI;
        state.request = new SignupRequest();
        state.response = null;
        state.token = null;
        state.eventId = null;
        state.username = null;
        state.password = null;
        state.email = null;
    }

    @Given("registered user exists in the system")
    public void registeredUserExistsInTheSystem() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        state.username = "cucumber_" + suffix;
        state.password = "Test1234";
        state.email = "cucumber_" + suffix + "@example.com";

        SignupRequest signup = new SignupRequest();
        signup.setUsername(state.username);
        signup.setPassword(state.password);
        signup.setEmail(state.email);
        signup.setFirstName("Cucumber");
        signup.setLastName("Tester");

        Response signupResponse = RestAssured.given()
                .contentType("application/json")
                .body(signup)
                .post("/api/auth/signup");

        assertThat(signupResponse.statusCode())
                .as("Testinio vartotojo registracija: " + signupResponse.asString())
                .isEqualTo(201);
    }

    @Given("user provides username {string}")
    public void userProvidesUsername(String username) {
        state.request.setUsername(state.username != null && "admin".equals(username) ? state.username : uniqueIfSignup(username));
    }

    @Given("user provides password {string}")
    public void userProvidesPassword(String password) {
        state.request.setPassword(state.password != null && "1234".equals(password) ? state.password : password);
    }

    @Given("user provides email {string}")
    public void userProvidesEmail(String email) {
        state.request.setEmail(uniqueEmail(email));
    }

    @Given("user provides first name {string}")
    public void userProvidesFirstName(String firstName) {
        state.request.setFirstName(firstName);
    }

    @Given("user provides last name {string}")
    public void userProvidesLastName(String lastName) {
        state.request.setLastName(lastName);
    }


    @When("user sends POST request to {string}")
    public void userSendsPostRequest(String endpoint) {
        var request = RestAssured.given()
                .contentType("application/json");

        if (endpoint.equals("/api/reservation")) {

            System.out.println("JWT exists: "
                    + (state.token != null && !state.token.isBlank()));

            if (state.token == null || state.token.isBlank()) {
                throw new AssertionError(
                        "JWT token is missing before reservation request!"
                );
            }

            request.header("Authorization", "Bearer " + state.token);

            request.body(java.util.Map.of("eventId", state.eventId));

        } else {
            request.body(state.request);
        }

        state.response = request.post(endpoint);
    }



    @When("user sends GET request to {string}")
    public void userSendsGetRequest(String endpoint) {

        var request = RestAssured.given()
                .baseUri(BASE_URI)
                .accept("application/json");

        if (state.token != null && !state.token.isBlank()) {
            request.header("Authorization", "Bearer " + state.token);
        }

        state.response = request
                .when()
                .get(endpoint);
    }


    @Then("response status should be {int}")
    public void responseStatusShouldBe(int status) {
        assertThat(state.response)
                .as("Užklausa turi būti išsiųsta prieš tikrinant statusą")
                .isNotNull();
        state.response.then().statusCode(status);
    }

    @Then("response should contain message {string}")
    public void responseShouldContainMessage(String message) {
        state.response.then().body("message", equalTo(message));
    }

    @Then("response should contain validation errors")
    public void responseShouldContainValidationErrors() {
        state.response.then().body("errors", notNullValue());
    }


    @Then("response should contain validation error {string}")
    public void responseShouldContainValidationError(String message) {
        state.response.then().body("errors", org.hamcrest.Matchers.hasItem(message));
    }
    private String uniqueIfSignup(String value) {
        if (value == null || value.isBlank()) return value;
        return value + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private String uniqueEmail(String value) {
        if (value == null || value.isBlank() || !value.contains("@")) return value;
        int at = value.indexOf('@');
        return value.substring(0, at) + "_" +
                UUID.randomUUID().toString().substring(0, 8) + value.substring(at);
    }
}
