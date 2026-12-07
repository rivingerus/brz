package at.example.employment.event;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ApplicationJmsPublisher {
    private static final Logger log = LoggerFactory.getLogger(ApplicationJmsPublisher.class);
    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;
    public ApplicationJmsPublisher(JmsTemplate jmsTemplate, ObjectMapper objectMapper) {
        this.jmsTemplate = jmsTemplate;
        this.objectMapper = objectMapper;
    }
    // Nur erfolgreich abgeschlossene DB-Transaktionen erzeugen JMS-Nachrichten.
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(ApplicationCreatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            jmsTemplate.convertAndSend("application.created", json, message -> {
                message.setStringProperty("eventType", "ApplicationCreated");
                return message;
            });
            log.info("ApplicationCreated published: {}", event.eventId());
        } catch (JsonProcessingException | JmsException e) {
            // DB-Commit ist bereits erfolgt. Outbox wäre für garantierte
            // Wiederholung nötig; diese Lehrversion protokolliert den Fehler.
            log.error("Could not publish event {}", event.eventId(), e);
        }
    }
}
