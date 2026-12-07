package at.example.employment.event;
import java.time.Instant;
import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;
import static org.mockito.Mockito.*;

class ApplicationJmsPublisherTest {
    @Test void serializesAndSendsTextMessage() throws Exception {
        var jms = mock(JmsTemplate.class);
        var mapper = new ObjectMapper().findAndRegisterModules();
        var event = new ApplicationCreatedEvent(UUID.randomUUID(), 1L, 2L, 3L, Instant.now(), 1);
        new ApplicationJmsPublisher(jms, mapper).publish(event);
        // Testet JSON und Zielqueue, nicht die tatsächliche Commit-Phase oder Zustellung.
        verify(jms).convertAndSend(eq("application.created"), eq(mapper.writeValueAsString(event)),
            any(MessagePostProcessor.class));
    }
}
