package at.example.employment.controller;
import at.example.employment.model.JobOffer;
import at.example.employment.service.JobOfferService;
import at.example.employment.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(JobOfferController.class)
class JobOfferControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean JobOfferService service;
    @Test void deactivatesWithResponseDto() throws Exception {
        var offer = new JobOffer("Developer", "Company");
        ReflectionTestUtils.setField(offer, "id", 1L);
        offer.setActive(false);
        when(service.deactivate(1L)).thenReturn(offer);
        // Deaktivierung liefert 200 mit DTO, nicht 204.
        mvc.perform(patch("/api/job-offers/1/deactivate")).andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false));
    }
    @Test void returnsNotFound() throws Exception {
        when(service.deactivate(99L)).thenThrow(new ResourceNotFoundException("Offer missing"));
        mvc.perform(patch("/api/job-offers/99/deactivate")).andExpect(status().isNotFound());
    }
}
