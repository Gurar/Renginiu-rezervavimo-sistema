package lt.viko.eif.eventsystem.steps;

import io.cucumber.java.en.Then;
import io.restassured.path.json.JsonPath;

import static org.assertj.core.api.Assertions.assertThat;

public class EventSteps {
    private final SharedState state;

    public EventSteps(SharedState state) {
        this.state = state;
    }


    private JsonPath events() {
        assertThat(state.response)
                .as("GET events response must not be null")
                .isNotNull();

        assertThat(state.response.statusCode())
                .as("Events API must return HTTP 200")
                .isEqualTo(200);

        return new JsonPath(state.response.asString());
    }


    @Then("response should contain event title")
    public void responseShouldContainEventTitle() {
        assertThat(events().getString("[0].title")).isNotBlank();
    }

    @Then("response should contain event date")
    public void responseShouldContainEventDate() {
        assertThat(events().getString("[0].eventDate")).isNotBlank();
    }

    @Then("response should contain event address")
    public void responseShouldContainEventAddress() {
        assertThat(events().getString("[0].address")).isNotBlank();
    }

    @Then("response should contain event image")
    public void responseShouldContainEventImage() {
        assertThat(events().getString("[0].image")).isNotBlank();
    }

    @Then("response should contain event link")
    public void responseShouldContainEventLink() {
        assertThat(events().getMap("[0]._links")).isNotEmpty();
    }

    @Then("response should contain at least one event")
    public void responseShouldContainAtLeastOneEvent() {
        assertThat(events().getList("")).isNotEmpty();
    }
}
