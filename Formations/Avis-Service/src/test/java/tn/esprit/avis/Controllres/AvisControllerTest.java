package tn.esprit.avis.Controllres;

import com.fasterxml.jackson.core.type.TypeReference;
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
import tn.esprit.avis.Entities.Avis;
import tn.esprit.avis.Services.AvisService;


import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class AvisControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AvisService service;

    @InjectMocks
    private AvisController controller;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Avis avis;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        
        avis = Avis.builder()
                .id(1L)
                .formationId(100L)
                .studentEmail("john@esprit.tn")
                .studentName("John Doe")
                .rating(5)
                .comment("Great!")
                .likes(0)
                .dislikes(0)
                .build();
    }

    @Test
    void create_ShouldReturn201_WithAssertJ() throws Exception {
        // Arrange
        when(service.create(any(Avis.class))).thenReturn(avis);

        // Act
        MvcResult result = mockMvc.perform(post("/api/avis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(avis)))
                .andExpect(status().isCreated())
                .andReturn();

        // Assert (AssertJ)
        Avis created = objectMapper.readValue(result.getResponse().getContentAsString(), Avis.class);
        assertThat(created.getStudentName()).isEqualTo("John Doe");
        assertThat(created.getRating()).isEqualTo(5);
    }

    @Test
    void getAverageRating_ShouldReturnDouble_WithAssertJ() throws Exception {
        // Arrange
        when(service.getAverageRating(100L)).thenReturn(4.5);

        // Act
        MvcResult result = mockMvc.perform(get("/api/avis/formation/100/average"))
                .andExpect(status().isOk())
                .andReturn();

        // Assert (AssertJ)
        Double avg = Double.valueOf(result.getResponse().getContentAsString());
        assertThat(avg).isEqualTo(4.5);
    }

    @Test
    void getDistribution_ShouldReturnMap_WithAssertJ() throws Exception {
        // Arrange
        Map<Integer, Long> dist = new HashMap<>();
        dist.put(5, 1L);
        when(service.getRatingDistribution(100L)).thenReturn(dist);

        // Act
        MvcResult result = mockMvc.perform(get("/api/avis/formation/100/distribution"))
                .andExpect(status().isOk())
                .andReturn();

        // Assert (AssertJ)
        Map<String, Integer> responseMap = objectMapper.readValue(result.getResponse().getContentAsString(), new TypeReference<Map<String, Integer>>() {});
        assertThat(responseMap).containsKey("5");
        assertThat(responseMap.get("5")).isEqualTo(1);
    }

    @Test
    void delete_ShouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/avis/1"))
                .andExpect(status().isNoContent());
    }
}
