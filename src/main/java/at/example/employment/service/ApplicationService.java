package at.example.employment.service;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Objects;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import at.example.employment.client.JobOfferClient;
import at.example.employment.event.ApplicationCreatedEvent;
import at.example.employment.exception.ResourceConflictException;
import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.Application;
import at.example.employment.model.ApplicationStatus;
import at.example.employment.repository.ApplicantRepository;
import at.example.employment.repository.ApplicationRepository;

@Service
public class ApplicationService {
    private final ApplicationRepository applicationRepository;
    private final ApplicantRepository applicantRepository;
    private final JobOfferClient jobOfferClient;
    private final ApplicationEventPublisher eventPublisher;

    public ApplicationService(ApplicationRepository applicationRepository,
            ApplicantRepository applicantRepository, JobOfferClient jobOfferClient,
            ApplicationEventPublisher eventPublisher) {
        this.applicationRepository = applicationRepository;
        this.applicantRepository = applicantRepository;
        this.jobOfferClient = jobOfferClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Application create(long applicantId, long jobOfferId) {
        // Lokale Validierungen vor dem Netzwerkzugriff durchführen.
        var applicant = applicantRepository.findById(applicantId).orElseThrow(() ->
            new ResourceNotFoundException("Applicant not found: " + applicantId));
        if (applicationRepository.existsByApplicant_IdAndJobOfferId(applicantId, jobOfferId)) {
            throw new ResourceConflictException("Duplicate application");
        }
        // Stellenangebote gehören dem separaten Microservice.
        var offer = jobOfferClient.findById(jobOfferId);
        if (!offer.active()) {
            throw new ResourceConflictException("Job offer not active: " + jobOfferId);
        }
        var application = applicationRepository.save(new Application(applicant, jobOfferId));
        // Lokales Spring Event; JMS-Senden erfolgt erst nach dem Commit.
        eventPublisher.publishEvent(new ApplicationCreatedEvent(UUID.randomUUID(),
            application.getId(), applicantId, jobOfferId, Instant.now(), 1));
        return application;
    }

    public Optional<Application> findById(Long id) { return applicationRepository.findById(id); }
    public List<Application> findAll() { return applicationRepository.findAll(); }

    @Transactional
    public void updateStatus(Long id, ApplicationStatus status) {
        var application = applicationRepository.findById(id).orElseThrow(() ->
            new ResourceNotFoundException("Application not found: " + id));
        // Hibernate Dirty Checking schreibt die Änderung beim Commit.
        application.setStatus(Objects.requireNonNull(status));
    }
    public List<Application> find(Long applicantId, Long offerId, ApplicationStatus status) {
        return applicationRepository.findFiltered(applicantId, offerId, status);
    }
}
