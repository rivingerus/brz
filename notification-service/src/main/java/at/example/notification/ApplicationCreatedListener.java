package at.example.notification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationCreatedListener {
    private static final Logger log = LoggerFactory.getLogger(ApplicationCreatedListener.class);
    private final ObjectMapper objectMapper;
    public ApplicationCreatedListener(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }

    @JmsListener(destination = "application.created")
    public void receive(String message) throws JsonProcessingException {
        var event = objectMapper.readValue(message, ApplicationCreatedEvent.class);
        // Ungültige Events ablehnen. Exception propagieren, damit Redelivery möglich ist.
        if (event == null || event.schemaVersion() != 1 || event.eventId() == null
                || event.applicationId() == null || event.applicantId() == null
                || event.jobOfferId() == null || event.occurredAt() == null) {
            throw new IllegalArgumentException("Invalid or unsupported event");
        }
        // Simulierte Benachrichtigung; kein tatsächlicher E-Mail-Versand.
        log.info("Application notification: event={}, application={}",
            event.eventId(), event.applicationId());
    }
}
