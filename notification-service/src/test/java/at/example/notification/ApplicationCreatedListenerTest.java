package at.example.notification;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ApplicationCreatedListenerTest {
    final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    final ApplicationCreatedListener listener = new ApplicationCreatedListener(mapper);
    @Test void acceptsValidEvent() throws Exception {
        var event = new ApplicationCreatedEvent(UUID.randomUUID(), 1L, 2L, 3L, Instant.now(), 1);
        assertDoesNotThrow(() -> listener.receive(mapper.writeValueAsString(event)));
    }
    @Test void rejectsUnsupportedVersion() throws Exception {
        var event = new ApplicationCreatedEvent(UUID.randomUUID(), 1L, 2L, 3L, Instant.now(), 2);
        // Die Exception muss den Listener verlassen, damit der Broker erneut zustellen kann.
        assertThrows(IllegalArgumentException.class, () -> listener.receive(mapper.writeValueAsString(event)));
    }
    @Test void rejectsMissingFields() {
        assertThrows(IllegalArgumentException.class, () -> listener.receive("{}"));
    }
}
