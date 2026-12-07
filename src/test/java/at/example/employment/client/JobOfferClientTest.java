package at.example.employment.client;
import at.example.employment.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class JobOfferClientTest {
    MockRestServiceServer server;
    JobOfferClient client;
    @BeforeEach void setup() {
        var builder = RestClient.builder().baseUrl("http://offers.test");
        // Bindet eine simulierte HTTP-Gegenstelle an den Builder.
        server = MockRestServiceServer.bindTo(builder).build();
        client = new JobOfferClient(builder.build());
    }
    @Test void readsSnapshot() {
        server.expect(requestTo("http://offers.test/api/job-offers/2"))
            .andRespond(withSuccess("""
                {"id":2,"active":true,"title":"Developer"}
                """, MediaType.APPLICATION_JSON));
        assertEquals(new JobOfferSnapshot(2L, true), client.findById(2L));
        server.verify();
    }
    @Test void maps404WithoutOpeningCircuit() {
        for (int i = 0; i < 4; i++) {
            server.expect(requestTo("http://offers.test/api/job-offers/2")).andRespond(withStatus(HttpStatus.NOT_FOUND));
        }
        for (int i = 0; i < 4; i++) {
            assertThrows(ResourceNotFoundException.class, () -> client.findById(2L));
        }
        server.verify();
    }
    @Test void opensCircuitAfterThreeFailures() {
        for (int i = 0; i < 3; i++) {
            server.expect(requestTo("http://offers.test/api/job-offers/2")).andRespond(withServerError());
        }
        for (int i = 0; i < 3; i++) {
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE,
                assertThrows(ResponseStatusException.class, () -> client.findById(2L)).getStatusCode());
        }
        // Vierter Aufruf darf gar nicht beim HTTP-Mock ankommen.
        assertEquals("Job offer service temporarily unavailable",
            assertThrows(ResponseStatusException.class, () -> client.findById(2L)).getReason());
        server.verify();
    }
}
