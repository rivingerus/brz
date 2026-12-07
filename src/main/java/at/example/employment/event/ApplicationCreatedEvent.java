package at.example.employment.event;

import java.time.Instant;
import java.util.UUID;
// Sprachunabhängiger JSON-Vertrag; keine JPA-Entity.
public record ApplicationCreatedEvent(UUID eventId, Long applicationId,
    Long applicantId, Long jobOfferId, Instant occurredAt, int schemaVersion) {}
