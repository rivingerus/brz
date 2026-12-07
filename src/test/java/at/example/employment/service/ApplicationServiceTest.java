package at.example.employment.service;
import java.util.Optional;
import at.example.employment.client.*;
import at.example.employment.event.ApplicationCreatedEvent;
import at.example.employment.exception.*;
import at.example.employment.model.*;
import at.example.employment.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Geschäftslogik isoliert prüfen, ohne Datenbank, HTTP oder Broker.
@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock ApplicationRepository applicationRepository;
    @Mock ApplicantRepository applicantRepository;
    @Mock JobOfferClient jobOfferClient;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks ApplicationService service;
    Applicant applicant;
    @BeforeEach void setup() {
        applicant = new Applicant("Anna", "anna@example.com");
        ReflectionTestUtils.setField(applicant, "id", 1L);
    }
    void existingApplicant() {
        when(applicantRepository.findById(1L)).thenReturn(Optional.of(applicant));
    }
    @Test void createsApplicationAndPublishesEvent() {
        existingApplicant();
        when(jobOfferClient.findById(2L)).thenReturn(new JobOfferSnapshot(2L, true));
        // Simuliert eine von PostgreSQL vergebene ID.
        when(applicationRepository.save(any(Application.class))).thenAnswer(invocation -> {
            Application saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 3L);
            return saved;
        });
        Application saved = service.create(1L, 2L);
        assertEquals(3L, saved.getId());
        assertEquals(1L, saved.getApplicantId());
        assertEquals(2L, saved.getJobOfferId());
        assertEquals(ApplicationStatus.SUBMITTED, saved.getStatus());
        // Inhalt des veröffentlichten lokalen Events überprüfen.
        var captor = ArgumentCaptor.forClass(ApplicationCreatedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        var event = captor.getValue();
        assertEquals(3L, event.applicationId());
        assertEquals(1L, event.applicantId());
        assertEquals(2L, event.jobOfferId());
        assertNotNull(event.eventId());
        assertNotNull(event.occurredAt());
        assertEquals(1, event.schemaVersion());
    }
    @Test void rejectsDuplicateBeforeNetworkCall() {
        existingApplicant();
        when(applicationRepository.existsByApplicant_IdAndJobOfferId(1L, 2L)).thenReturn(true);
        assertThrows(ResourceConflictException.class, () -> service.create(1L, 2L));
        verifyNoInteractions(jobOfferClient, eventPublisher);
        verify(applicationRepository, never()).save(any());
    }
    @Test void rejectsInactiveOffer() {
        existingApplicant();
        when(jobOfferClient.findById(2L)).thenReturn(new JobOfferSnapshot(2L, false));
        assertThrows(ResourceConflictException.class, () -> service.create(1L, 2L));
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
    @Test void rejectsUnknownApplicant() {
        when(applicantRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.create(99L, 2L));
        verifyNoInteractions(applicationRepository, jobOfferClient, eventPublisher);
    }
    @Test void rejectsUnknownOffer() {
        existingApplicant();
        when(jobOfferClient.findById(99L)).thenThrow(new ResourceNotFoundException("Offer missing"));
        assertThrows(ResourceNotFoundException.class, () -> service.create(1L, 99L));
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
    @Test void rejectsUnavailableService() {
        existingApplicant();
        when(jobOfferClient.findById(2L)).thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE));
        var error = assertThrows(ResponseStatusException.class, () -> service.create(1L, 2L));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
    @Test void updatesStatusWithoutNetworkCall() {
        var application = new Application(applicant, 2L);
        when(applicationRepository.findById(3L)).thenReturn(Optional.of(application));
        service.updateStatus(3L, ApplicationStatus.ACCEPTED);
        assertEquals(ApplicationStatus.ACCEPTED, application.getStatus());
        verifyNoInteractions(jobOfferClient, eventPublisher);
    }
}
