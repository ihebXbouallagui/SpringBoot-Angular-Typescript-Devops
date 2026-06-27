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
import tn.esprit.training.DTO.QuizDTO;
import tn.esprit.training.Services.QuizService;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class QuizControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuizService quizService;

    @InjectMocks
    private QuizController quizController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private QuizDTO quizDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(quizController).build();
        
        quizDTO = new QuizDTO();
        quizDTO.setId(1L);
        quizDTO.setTitle("Java Basics Quiz");
        quizDTO.setPassingScore(50);
    }

    @Test
    void createQuiz_ShouldReturn201() throws Exception {
        when(quizService.createQuiz(eq(1L), any(QuizDTO.class))).thenReturn(quizDTO);

        MvcResult result = mockMvc.perform(post("/api/quizzes/module/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quizDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        QuizDTO response = objectMapper.readValue(result.getResponse().getContentAsString(), QuizDTO.class);
        assertThat(response.getTitle()).isEqualTo("Java Basics Quiz");
    }

    @Test
    void getByModule_ShouldReturnList() throws Exception {
        when(quizService.getQuizzesByModule(1L)).thenReturn(Arrays.asList(quizDTO));

        MvcResult result = mockMvc.perform(get("/api/quizzes/module/1"))
                .andExpect(status().isOk())
                .andReturn();

        List<QuizDTO> list = Arrays.asList(objectMapper.readValue(result.getResponse().getContentAsString(), QuizDTO[].class));
        assertThat(list).hasSize(1);
    }

    @Test
    void publishQuiz_ShouldReturnOk() throws Exception {
        quizDTO.setIsPublished(true);
        when(quizService.publishQuiz(1L)).thenReturn(quizDTO);

        MvcResult result = mockMvc.perform(put("/api/quizzes/1/publish"))
                .andExpect(status().isOk())
                .andReturn();

        QuizDTO response = objectMapper.readValue(result.getResponse().getContentAsString(), QuizDTO.class);
        assertThat(response.getIsPublished()).isTrue();
    }
}
