package tn.esprit.portfolio.core.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.VisibilityUpdateDto;
import tn.esprit.portfolio.core.entity.Visibility;
import tn.esprit.portfolio.core.service.PortfolioService;
import tn.esprit.portfolio.core.service.ShareService;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PortfolioService portfolioService;

    @MockBean
    private ShareService shareService;

    @Test
    void getLearnerCertificates_ShouldReturnList() throws Exception {
        PortfolioCertificateDto dto = new PortfolioCertificateDto();
        dto.setId(1L);
        dto.setCertificateTitle("Test Cert");

        when(portfolioService.getLearnerCertificates(100L)).thenReturn(Collections.singletonList(dto));

        mockMvc.perform(get("/api/portfolio/100/certificates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].certificateTitle").value("Test Cert"));
    }

    @Test
    void updateVisibility_ShouldReturnUpdatedDto() throws Exception {
        PortfolioCertificateDto dto = new PortfolioCertificateDto();
        dto.setId(1L);
        dto.setVisibility(Visibility.PUBLIC);

        VisibilityUpdateDto updateDto = new VisibilityUpdateDto();
        updateDto.setVisibility(Visibility.PUBLIC);

        when(portfolioService.updateVisibility(eq(1L), eq(100L), any(Visibility.class))).thenReturn(dto);

        mockMvc.perform(put("/api/portfolio/certificates/1/visibility")
                .param("learnerId", "100")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visibility").value("PUBLIC"));
    }

    @Test
    void deleteFromPortfolio_ShouldReturnOk() throws Exception {
        mockMvc.perform(delete("/api/portfolio/certificates/1")
                .param("learnerId", "100"))
                .andExpect(status().isOk());
    }
}
