package lt.viko.eif.eventsystem.client;

import lt.viko.eif.eventsystem.client.response.TicketmasterEvent;
import lt.viko.eif.eventsystem.client.response.TicketmasterResponse;
import lt.viko.eif.eventsystem.exception.CustomException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class TicketmasterClientTest {
    private static final String ROOT = "https://tm.test/discovery/v2";

    private MockRestServiceServer server;
    private TicketmasterClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new TicketmasterClient(builder.build());
        ReflectionTestUtils.setField(client, "apiKey", "test-key");
        ReflectionTestUtils.setField(client, "rootUrl", ROOT);
    }

    @AfterEach
    void verifyServer() {
        server.verify();
    }

    @Test
    void shouldRequestMusicEventsWithApiKeyAndParseResponse() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(ROOT + "/events.json")))
                .andExpect(method(HttpMethod.GET))
                .andExpect(queryParam("apikey", "test-key"))
                .andExpect(queryParam("size", "100"))
                .andExpect(queryParam("segmentName", "Music"))
                .andExpect(queryParam("countryCode", "US"))
                .andRespond(withSuccess("""
                        {"_embedded":{"events":[{"id":"e1","name":"Jazz Night"}]}}
                        """, MediaType.APPLICATION_JSON));

        TicketmasterResponse response = client.getEvents();

        assertThat(response.getEmbedded().getEvents()).hasSize(1);
        assertThat(response.getEmbedded().getEvents().get(0).getName()).isEqualTo("Jazz Night");
    }

    @Test
    void shouldWrapServerErrorWhenFetchingEvents() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(ROOT + "/events.json")))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.getEvents())
                .isInstanceOf(RestClientException.class)
                .hasMessageContaining("Nepavyko gauti duomenų iš Ticketmaster API");
    }

    @Test
    void shouldReturnEventById() {
        server.expect(requestTo(ROOT + "/events/e1.json?apikey=test-key"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":"e1","name":"Jazz Night","dates":{"start":{"localDate":"2030-01-01"}}}
                        """, MediaType.APPLICATION_JSON));

        TicketmasterEvent event = client.getEventById("e1");

        assertThat(event.getId()).isEqualTo("e1");
        assertThat(event.getDates().getStart().getLocalDate()).isEqualTo("2030-01-01");
    }

    @Test
    void shouldThrowEventNotFoundWhenApiReturns404() {
        server.expect(requestTo(ROOT + "/events/missing.json?apikey=test-key"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.getEventById("missing"))
                .isInstanceOf(CustomException.class)
                .hasMessage("Event not found");
    }

    @Test
    void shouldThrowEventNotFoundWhenBodyIsEmpty() {
        server.expect(requestTo(ROOT + "/events/empty.json?apikey=test-key"))
                .andRespond(withSuccess());

        assertThatThrownBy(() -> client.getEventById("empty"))
                .isInstanceOf(CustomException.class);
    }

    @Test
    void shouldWrapOtherErrorsWhenFetchingEventById() {
        server.expect(requestTo(ROOT + "/events/e1.json?apikey=test-key"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> client.getEventById("e1"))
                .isInstanceOf(RestClientException.class)
                .isNotInstanceOf(CustomException.class)
                .hasMessageContaining("Nepavyko gauti duomenų");
    }
}

