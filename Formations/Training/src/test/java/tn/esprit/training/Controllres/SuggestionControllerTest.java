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
import tn.esprit.training.DTO.SuggestionDTO;
import tn.esprit.training.DTO.SuggestionResponseDTO;
import tn.esprit.training.Services.SuggestionService;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class SuggestionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SuggestionService suggestionService;

    @InjectMocks
    private SuggestionController suggestionController;

    private ObjectMapper objectMapper = new ObjectMapper();
    private SuggestionResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(suggestionController).build();
        responseDTO = new SuggestionResponseDTO();
        responseDTO.setId(1L);
        responseDTO.setTitle("Suggest 1");
        responseDTO.setStatus("PENDING");
    }

    @Test
    void create_ShouldReturn201() throws Exception {
        SuggestionDTO dto = new SuggestionDTO();
        dto.setTitle("Suggest 1");
        dto.setClientName("Test User");
        dto.setClientEmail("test@example.com");
        dto.setClientPhone("12345678");

        when(suggestionService.createSuggestion(any(SuggestionDTO.class))).thenReturn(responseDTO);

        MvcResult result = mockMvc.perform(post("/api/suggestions/client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn();

        SuggestionResponseDTO response = objectMapper.readValue(result.getResponse().getContentAsString(), SuggestionResponseDTO.class);
        assertThat(response.getTitle()).isEqualTo("Suggest 1");
    }

    @Test
    void getAll_ShouldReturnList() throws Exception {
        when(suggestionService.getAllSuggestions()).thenReturn(Arrays.asList(responseDTO));

        MvcResult result = mockMvc.perform(get("/api/suggestions/admin"))
                .andExpect(status().isOk())
                .andReturn();

        List<SuggestionResponseDTO> list = Arrays.asList(objectMapper.readValue(result.getResponse().getContentAsString(), SuggestionResponseDTO[].class));
        assertThat(list).hasSize(1);
    }
}
