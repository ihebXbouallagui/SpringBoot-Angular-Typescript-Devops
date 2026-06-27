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
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Services.FormationService;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class FormationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private FormationService service;

    @InjectMocks
    private FormationController controller;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Formation formation;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        
        formation = Formation.builder()
                .id(1L)
                .title("Java Spring Boot")
                .description("Advanced course")
                .level("ADVANCED")
                .price(99.0)
                .active(true)
                .build();
    }

    @Test
    void create_ShouldReturn201_WithAssertJ() throws Exception {
        // Arrange
        when(service.create(any(Formation.class))).thenReturn(formation);

        // Act
        MvcResult result = mockMvc.perform(post("/api/formations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(formation)))
                .andExpect(status().isCreated())
                .andReturn();

        // Assert (AssertJ)
        String content = result.getResponse().getContentAsString();
        Formation created = objectMapper.readValue(content, Formation.class);
        assertThat(created.getTitle()).isEqualTo("Java Spring Boot");
    }

    @Test
    void getAll_ShouldReturnList_WithAssertJ() throws Exception {
        // Arrange
        when(service.getAll()).thenReturn(Arrays.asList(formation));

        // Act
        MvcResult result = mockMvc.perform(get("/api/formations"))
                .andExpect(status().isOk())
                .andReturn();

        // Assert (AssertJ)
        List<Formation> formations = Arrays.asList(objectMapper.readValue(result.getResponse().getContentAsString(), Formation[].class));
        assertThat(formations).hasSize(1);
        assertThat(formations.get(0).getTitle()).isEqualTo("Java Spring Boot");
    }

    @Test
    void getById_WhenExists_ShouldReturn200_WithAssertJ() throws Exception {
        // Arrange
        when(service.getById(1L)).thenReturn(formation);

        // Act
        MvcResult result = mockMvc.perform(get("/api/formations/1"))
                .andExpect(status().isOk())
                .andReturn();

        // Assert (AssertJ)
        Formation found = objectMapper.readValue(result.getResponse().getContentAsString(), Formation.class);
        assertThat(found.getId()).isEqualTo(1L);
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/formations/1"))
                .andExpect(status().isNoContent());
    }
}
