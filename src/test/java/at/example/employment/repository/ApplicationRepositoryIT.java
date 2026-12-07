package at.example.employment.repository;
import at.example.employment.model.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

// Nur separat mit Docker ausführen: mvn -Dtest=ApplicationRepositoryIT test
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class ApplicationRepositoryIT {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17");
    @Autowired ApplicantRepository applicants;
    @Autowired ApplicationRepository applications;
    @Autowired EntityManager entityManager;
    @Test void queriesExternalOfferIds() {
        var applicant = applicants.save(new Applicant("Anna", "anna@example.com"));
        // Keine JobOffer-Tabelle im Core; nur die externe ID speichern.
        var submitted = applications.save(new Application(applicant, 10L));
        var accepted = new Application(applicant, 20L);
        accepted.setStatus(ApplicationStatus.ACCEPTED);
        applications.saveAndFlush(accepted);
        entityManager.clear();
        var result = applications.findFiltered(applicant.getId(), null, ApplicationStatus.SUBMITTED);
        assertEquals(1, result.size());
        assertEquals(submitted.getId(), result.getFirst().getId());
        assertTrue(applications.existsByApplicant_IdAndJobOfferId(applicant.getId(), 10L));
        assertEquals(2, applications.findFiltered(null, null, null).size());
    }
}
