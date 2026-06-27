package tn.esprit.training.Controllres;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.training.DTO.LessonDTO;
import tn.esprit.training.Services.LessonService;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class LessonControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LessonService lessonService;

    @InjectMocks
    private LessonController lessonController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private LessonDTO lessonDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(lessonController).build();
        lessonDTO = LessonDTO.builder()
                .id(1L)
                .title("MVC Pattern")
                .content("Model View Controller")
                .build();
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        when(lessonService.create(eq(1L), any(LessonDTO.class))).thenReturn(lessonDTO);

        MvcResult result = mockMvc.perform(post("/api/lessons/module/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lessonDTO)))
                .andExpect(status().isCreated())
                .andReturn();

        LessonDTO response = objectMapper.readValue(result.getResponse().getContentAsString(), LessonDTO.class);
        assertThat(response.getTitle()).isEqualTo("MVC Pattern");
    }

    @Test
    void getByModule_ShouldReturnList() throws Exception {
        when(lessonService.getAllByModule(1L)).thenReturn(Arrays.asList(lessonDTO));

        MvcResult result = mockMvc.perform(get("/api/lessons/module/1"))
                .andExpect(status().isOk())
                .andReturn();

        List<LessonDTO> list = Arrays.asList(objectMapper.readValue(result.getResponse().getContentAsString(), LessonDTO[].class));
        assertThat(list).hasSize(1);
    }

    @Test
    void uploadPdf_ShouldReturnOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "dummy data".getBytes());
        when(lessonService.uploadPdf(eq(1L), any())).thenReturn(lessonDTO);

        MvcResult result = mockMvc.perform(multipart("/api/lessons/1/upload-pdf").file(file))
                .andExpect(status().isOk())
                .andReturn();

        LessonDTO response = objectMapper.readValue(result.getResponse().getContentAsString(), LessonDTO.class);
        assertThat(response).isNotNull();
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/lessons/1"))
                .andExpect(status().isNoContent());
    }
}
