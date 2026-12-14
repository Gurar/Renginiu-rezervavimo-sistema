package lt.viko.eif.eventsystem.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.RestAssured;
import lt.viko.eif.eventsystem.dto.SignupRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;

public class SignupSteps {
    private final SharedState state;

    public SignupSteps(SharedState state) {
        this.state = state;
    }

    @Given("user already exists with the same username")
    public void userAlreadyExistsWithSameUsername() {
        SignupRequest existing = copyRequest();
        existing.setEmail("existing_" + System.nanoTime() + "@example.com");
        createExistingUser(existing);
    }

    @Given("user already exists with the same email")
    public void userAlreadyExistsWithSameEmail() {
        SignupRequest existing = copyRequest();
        existing.setUsername("existing_" + System.nanoTime());
        createExistingUser(existing);
    }

    private SignupRequest copyRequest() {
        SignupRequest copy = new SignupRequest();
        copy.setUsername(state.request.getUsername());
        copy.setPassword(state.request.getPassword());
        copy.setEmail(state.request.getEmail());
        copy.setFirstName(state.request.getFirstName());
        copy.setLastName(state.request.getLastName());
        return copy;
    }

    private void createExistingUser(SignupRequest signup) {
        var response = RestAssured.given()
                .contentType("application/json")
                .body(signup)
                .post("/api/auth/signup");

        assertThat(response.statusCode())
                .as("Paruošiamasis vartotojas turi būti sukurtas: " + response.asString())
                .isEqualTo(201);
    }

    @Then("response should contain userId")
    public void responseShouldContainUserId() {
        state.response.then().body("userId", notNullValue());
    }

    @Then("response should contain signup link")
    public void responseShouldContainSignupLink() {
        state.response.then().body("links.find { it.rel == 'self' }.href", notNullValue());
    }

    @Then("response should contain signin link")
    public void responseShouldContainSigninLink() {
        state.response.then().body("links.find { it.rel == 'signin' }.href", notNullValue());
    }

    @Then("response content type should be {string}")
    public void responseContentTypeShouldBe(String contentType) {
        state.response.then().contentType(contentType);
    }
}
