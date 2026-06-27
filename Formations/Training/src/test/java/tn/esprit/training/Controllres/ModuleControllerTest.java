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
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Services.ModuleService;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class ModuleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ModuleService moduleService;

    @InjectMocks
    private ModuleController moduleController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private TrainingModule module;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(moduleController).build();
        module = TrainingModule.builder()
                .id(1L)
                .title("Spring Core")
                .content("Foundations")
                .build();
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        when(moduleService.create(eq(1L), any(TrainingModule.class))).thenReturn(module);

        MvcResult result = mockMvc.perform(post("/api/modules/formation/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(module)))
                .andExpect(status().isCreated())
                .andReturn();

        TrainingModule response = objectMapper.readValue(result.getResponse().getContentAsString(), TrainingModule.class);
        assertThat(response.getTitle()).isEqualTo("Spring Core");
    }

    @Test
    void getByFormation_ShouldReturnList() throws Exception {
        when(moduleService.getAllByFormation(1L)).thenReturn(Arrays.asList(module));

        MvcResult result = mockMvc.perform(get("/api/modules/formation/1"))
                .andExpect(status().isOk())
                .andReturn();

        List<TrainingModule> list = Arrays.asList(objectMapper.readValue(result.getResponse().getContentAsString(), TrainingModule[].class));
        assertThat(list).hasSize(1);
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/modules/1"))
                .andExpect(status().isNoContent());
    }
}
