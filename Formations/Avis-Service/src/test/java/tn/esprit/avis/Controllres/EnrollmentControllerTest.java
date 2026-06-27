package tn.esprit.avis.Controllres;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.avis.Repositories.EnrollmentRepository;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class EnrollmentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private EnrollmentController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void isEnrolled_ShouldReturnTrue_WhenExists() throws Exception {
        String email = "test@test.com";
        Long formationId = 1L;

        when(enrollmentRepository.existsByEmailAndFormationIdAndStatus(email, formationId, "COMPLETED"))
                .thenReturn(true);

        mockMvc.perform(get("/api/public/enrollments/check")
                        .param("email", email)
                        .param("formationId", formationId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void isEnrolled_ShouldReturnFalse_WhenNotExists() throws Exception {
        String email = "other@test.com";
        Long formationId = 2L;

        when(enrollmentRepository.existsByEmailAndFormationIdAndStatus(email, formationId, "COMPLETED"))
                .thenReturn(false);

        mockMvc.perform(get("/api/public/enrollments/check")
                        .param("email", email)
                        .param("formationId", formationId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }
}
