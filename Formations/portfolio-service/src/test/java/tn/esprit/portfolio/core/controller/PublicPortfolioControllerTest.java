package tn.esprit.portfolio.core.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.service.ShareService;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicPortfolioController.class)
class PublicPortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ShareService shareService;

    @Test
    void getPublicCertificate_ShouldReturnOk() throws Exception {
        PublicCertificateResponseDto dto = new PublicCertificateResponseDto();
        dto.setCertificateTitle("Official Java Cert");
        dto.setLearnerName("John Doe");

        when(shareService.getPublicCertificateByToken(eq("token-123"), anyString(), anyString())).thenReturn(dto);

        mockMvc.perform(get("/api/public/certificates/share/token-123")
                .header("User-Agent", "Mozilla/5.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificateTitle").value("Official Java Cert"))
                .andExpect(jsonPath("$.learnerName").value("John Doe"));
    }
}
