package at.example.employment.controller;
import java.util.List;
import at.example.employment.model.Applicant;
import at.example.employment.service.ApplicantService;
import at.example.employment.exception.ResourceConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.http.MediaType;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// MVC-Slice: REST-Vertrag, Validierung und Fehlerantworten ohne echte DB.
@WebMvcTest(ApplicantController.class)
class ApplicantControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean ApplicantService service;
    Applicant persistedApplicant() {
        var applicant = new Applicant("Anna", "anna@example.com");
        ReflectionTestUtils.setField(applicant, "id", 1L);
        return applicant;
    }
    @Test void listsApplicants() throws Exception {
        when(service.findAll()).thenReturn(List.of(persistedApplicant()));
        mvc.perform(get("/api/applicants")).andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("Anna"));
    }
    @Test void createsApplicant() throws Exception {
        when(service.create("Anna", "anna@example.com")).thenReturn(persistedApplicant());
        mvc.perform(post("/api/applicants").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"Anna","email":"anna@example.com"}
                """))
            .andExpect(status().isCreated()).andExpect(header().string("Location", "/api/applicants/1"))
            .andExpect(jsonPath("$.id").value(1));
    }
    @Test void rejectsInvalidInput() throws Exception {
        mvc.perform(post("/api/applicants").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"name":"","email":"invalid"}
                """))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
    @Test void returnsConflict() throws Exception {
        when(service.delete(1L)).thenThrow(new ResourceConflictException("Applicant has existing applications"));
        mvc.perform(delete("/api/applicants/1")).andExpect(status().isConflict())
            .andExpect(jsonPath("$.detail").value("Applicant has existing applications"));
    }
}
