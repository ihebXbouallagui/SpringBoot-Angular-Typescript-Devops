package tn.esprit.training.Controllres;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.training.DTO.QuizResultDTO;
import tn.esprit.training.DTO.QuizSubmissionDTO;
import tn.esprit.training.Services.QuizAttemptService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class QuizAttemptControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuizAttemptService attemptService;

    @InjectMocks
    private QuizAttemptController quizAttemptController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(quizAttemptController).build();
    }

    @Test
    void submitQuiz_ShouldReturnOk() throws Exception {
        QuizSubmissionDTO submission = new QuizSubmissionDTO();
        submission.setQuizId(1L);
        submission.setUserId(100L);

        QuizResultDTO resultDTO = new QuizResultDTO();
        resultDTO.setScore(85);
        resultDTO.setPassed(true);

        when(attemptService.submitQuiz(any(QuizSubmissionDTO.class))).thenReturn(resultDTO);

        MvcResult mvcResult = mockMvc.perform(post("/api/quiz-attempts/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submission)))
                .andExpect(status().isOk())
                .andReturn();

        QuizResultDTO response = objectMapper.readValue(mvcResult.getResponse().getContentAsString(), QuizResultDTO.class);
        assertThat(response.getScore()).isEqualTo(85);
        assertThat(response.getPassed()).isTrue();
    }

    @Test
    void getLastAttempt_ShouldReturnResult() throws Exception {
        QuizResultDTO resultDTO = new QuizResultDTO();
        resultDTO.setScore(40);
        resultDTO.setPassed(false);

        when(attemptService.getLastAttempt(100L, 1L)).thenReturn(resultDTO);

        MvcResult mvcResult = mockMvc.perform(get("/api/quiz-attempts/last/100/1"))
                .andExpect(status().isOk())
                .andReturn();

        QuizResultDTO response = objectMapper.readValue(mvcResult.getResponse().getContentAsString(), QuizResultDTO.class);
        assertThat(response.getPassed()).isFalse();
    }
}
