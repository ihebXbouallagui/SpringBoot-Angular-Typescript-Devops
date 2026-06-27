package tn.esprit.certifications.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.repository.NotificationRecordRepository;
import tn.esprit.certifications.core.service.*;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CertificationController.class)
class CertificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CertificationService certificationService;

    @MockBean
    private DocumentGenerationService documentGenerationService;

    @MockBean
    private ExpirationAndRenewalService expirationAndRenewalService;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private AuditService auditService;

    @MockBean
    private NotificationRecordRepository notificationRecordRepository;

    private Certification sampleCert;

    @BeforeEach
    void setUp() {
        sampleCert = new Certification();
        sampleCert.setId(1L);
        sampleCert.setName("Java Spring Professional");
        sampleCert.setOwnerEmail("learner1@example.com");
        sampleCert.setIssueDate(LocalDate.now());
        sampleCert.setExpiryDate(LocalDate.now().plusDays(365));
        sampleCert.setPublicToken("abc-123");
    }

    @Test
    void create_ShouldReturnOk() throws Exception {
        when(certificationService.create(any(Certification.class))).thenReturn(sampleCert);

        mockMvc.perform(post("/api/certifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleCert)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Java Spring Professional"))
                .andExpect(jsonPath("$.ownerEmail").value("learner1@example.com"));
    }

    @Test
    void getAll_ShouldReturnList() throws Exception {
        when(certificationService.getAll()).thenReturn(Collections.singletonList(sampleCert));

        mockMvc.perform(get("/api/certifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getById_ShouldReturnCertification() throws Exception {
        when(certificationService.getById(1L)).thenReturn(sampleCert);

        mockMvc.perform(get("/api/certifications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_ShouldReturnUpdatedCertification() throws Exception {
        when(certificationService.update(eq(1L), any(Certification.class))).thenReturn(sampleCert);

        mockMvc.perform(put("/api/certifications/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleCert)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void delete_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/certifications/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void verifyPublic_ShouldReturnCertification() throws Exception {
        when(certificationService.getByPublicToken("abc-123")).thenReturn(sampleCert);

        mockMvc.perform(get("/api/certifications/public/abc-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicToken").value("abc-123"));
    }
}
