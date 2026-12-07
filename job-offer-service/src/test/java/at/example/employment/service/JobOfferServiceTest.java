package at.example.employment.service;
import java.util.Optional;
import at.example.employment.model.JobOffer;
import at.example.employment.repository.JobOfferRepository;
import at.example.employment.exception.ResourceNotFoundException;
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
class JobOfferServiceTest {
    @Mock JobOfferRepository repository;
    @InjectMocks JobOfferService service;
    @ParameterizedTest @NullAndEmptySource @ValueSource(strings = {" ", "   "})
    void rejectsInvalidTitle(String title) {
        // Validierung muss vor der Speicherung stattfinden.
        assertThrows(IllegalArgumentException.class, () -> service.create(title, "Company"));
        verifyNoInteractions(repository);
    }
    @Test void deactivatesOffer() {
        var offer = new JobOffer("Developer", "Company");
        when(repository.findById(1L)).thenReturn(Optional.of(offer));
        assertSame(offer, service.deactivate(1L));
        assertFalse(offer.isActive());
    }
    @Test void rejectsUnknownOffer() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.deactivate(99L));
    }
}
