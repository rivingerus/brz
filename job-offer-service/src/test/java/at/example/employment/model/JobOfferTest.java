package at.example.employment.model;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JobOfferTest {
    @Test void newOfferIsActive() {
        // Fachlicher Initialzustand.
        assertTrue(new JobOffer("Developer", "Company").isActive());
    }
    @Test void deactivatesOffer() {
        var offer = new JobOffer("Developer", "Company");
        offer.setActive(false);
        assertFalse(offer.isActive());
    }
}
