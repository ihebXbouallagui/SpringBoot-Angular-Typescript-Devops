package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.training.DTO.ProcessSuggestionDTO;
import tn.esprit.training.DTO.SuggestionDTO;
import tn.esprit.training.DTO.SuggestionResponseDTO;
import tn.esprit.training.Entities.FormationSuggestion;
import tn.esprit.training.Entities.SuggestionStatus;
import tn.esprit.training.Repositories.FormationSuggestionRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SuggestionServiceTest {

    @Mock
    private FormationSuggestionRepository suggestionRepository;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private SuggestionService suggestionService;

    private FormationSuggestion suggestion;
    private SuggestionDTO suggestionDTO;

    @BeforeEach
    void setUp() {
        suggestion = FormationSuggestion.builder()
                .id(1L)
                .title("New React Course")
                .clientEmail("client@example.com")
                .status(SuggestionStatus.PENDING)
                .build();
        
        suggestionDTO = new SuggestionDTO();
        suggestionDTO.setTitle("New React Course");
        suggestionDTO.setClientEmail("client@example.com");
    }

    @Test
    void createSuggestion_ShouldSaveAndSendEmail() {
        when(suggestionRepository.save(any(FormationSuggestion.class))).thenReturn(suggestion);

        SuggestionResponseDTO result = suggestionService.createSuggestion(suggestionDTO);

        assertThat(result.getTitle()).isEqualTo("New React Course");
        verify(suggestionRepository).save(any(FormationSuggestion.class));
        verify(emailService).sendSuggestionConfirmation(any(FormationSuggestion.class));
    }

    @Test
    void processSuggestion_ShouldUpdateStatusAndSendEmail() {
        ProcessSuggestionDTO processDTO = new ProcessSuggestionDTO();
        processDTO.setStatus(SuggestionStatus.APPROVED);
        processDTO.setAdminComment("Looks good");

        when(suggestionRepository.findById(1L)).thenReturn(Optional.of(suggestion));
        when(suggestionRepository.save(any(FormationSuggestion.class))).thenReturn(suggestion);

        SuggestionResponseDTO result = suggestionService.processSuggestion(1L, processDTO);

        assertThat(result.getStatus()).isEqualTo(SuggestionStatus.APPROVED.toString());
        verify(emailService).sendApprovedNotification(any(FormationSuggestion.class));
    }

    @Test
    void getAllSuggestions_ShouldReturnSortedList() {
        when(suggestionRepository.findAllOrderedByPriority()).thenReturn(Arrays.asList(suggestion));

        List<SuggestionResponseDTO> list = suggestionService.getAllSuggestions();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getTitle()).isEqualTo("New React Course");
    }
}
