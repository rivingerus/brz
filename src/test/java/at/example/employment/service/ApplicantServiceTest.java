package at.example.employment.service;
import java.util.Optional;
import at.example.employment.exception.ResourceConflictException;
import at.example.employment.model.Applicant;
import at.example.employment.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicantServiceTest {
    @Mock ApplicantRepository repository;
    @Mock ApplicationRepository applicationRepository;
    @InjectMocks ApplicantService service;
    @Test void deletesApplicantWithoutApplications() {
        var applicant = new Applicant("Anna", "anna@example.com");
        when(repository.findById(1L)).thenReturn(Optional.of(applicant));
        assertTrue(service.delete(1L));
        verify(repository).delete(applicant);
    }
    @Test void rejectsDeletionWithApplications() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Applicant("Anna", "anna@example.com")));
        when(applicationRepository.existsByApplicant_Id(1L)).thenReturn(true);
        // Referenzielle Integrität fachlich schützen.
        assertThrows(ResourceConflictException.class, () -> service.delete(1L));
        verify(repository, never()).delete(any());
    }
    @Test void returnsFalseForUnknownApplicant() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertFalse(service.delete(99L));
        verifyNoInteractions(applicationRepository);
    }
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" ", "   ", "\t"})
    void rejectsBlankName(String name) {
        assertThrows(IllegalArgumentException.class, () -> service.create(name, "anna@example.com"));
        verifyNoInteractions(repository);
    }
}
