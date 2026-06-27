package tn.esprit.portfolio.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.portfolio.core.dto.*;
import tn.esprit.portfolio.core.entity.*;
import tn.esprit.portfolio.core.exception.ResourceNotFoundException;
import tn.esprit.portfolio.core.repository.*;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LearnerToolsServiceTest {

    @Mock
    private PortfolioPersonalNoteRepository noteRepository;
    @Mock
    private PortfolioCertificateRatingRepository ratingRepository;
    @Mock
    private PortfolioTodoRepository todoRepository;
    @Mock
    private PortfolioCertificateRepository portfolioRepository;

    @InjectMocks
    private LearnerToolsServiceImpl learnerToolsService;

    private PortfolioCertificate sampleCert;

    @BeforeEach
    void setUp() {
        sampleCert = new PortfolioCertificate();
        sampleCert.setId(1L);
        sampleCert.setLearnerId(100L);
    }

    @Test
    void addNote_ShouldSaveNote_WhenOwned() {
        // Arrange
        when(portfolioRepository.findById(1L)).thenReturn(Optional.of(sampleCert));
        when(noteRepository.save(any(PortfolioPersonalNote.class))).thenAnswer(i -> i.getArgument(0));
        NoteCreateDto dto = new NoteCreateDto();
        dto.setContent("Test Note");

        // Act
        PersonalNoteDto result = learnerToolsService.addNote(100L, 1L, dto);

        // Assert
        assertThat(result.getContent()).isEqualTo("Test Note");
        verify(noteRepository).save(any(PortfolioPersonalNote.class));
    }

    @Test
    void addNote_ShouldThrowException_WhenNotOwned() {
        // Arrange
        when(portfolioRepository.findById(1L)).thenReturn(Optional.of(sampleCert));
        NoteCreateDto dto = new NoteCreateDto();

        // Act & Assert
        assertThatThrownBy(() -> learnerToolsService.addNote(999L, 1L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Accès refusé");
    }

    @Test
    void saveOrUpdateRating_ShouldSaveRating() {
        // Arrange
        when(portfolioRepository.findById(1L)).thenReturn(Optional.of(sampleCert));
        when(ratingRepository.findByLearnerIdAndPortfolioCertificateId(100L, 1L)).thenReturn(Optional.empty());
        when(ratingRepository.save(any(PortfolioCertificateRating.class))).thenAnswer(i -> i.getArgument(0));
        RatingUpdateDto dto = new RatingUpdateDto();
        dto.setRatingValue(5);

        // Act
        CertificateRatingDto result = learnerToolsService.saveOrUpdateRating(100L, 1L, dto);

        // Assert
        assertThat(result.getRatingValue()).isEqualTo(5);
        verify(ratingRepository).save(any(PortfolioCertificateRating.class));
    }

    @Test
    void addTodo_ShouldSaveTodo() {
        // Arrange
        when(todoRepository.save(any(PortfolioTodo.class))).thenAnswer(i -> i.getArgument(0));
        TodoCreateDto dto = new TodoCreateDto();
        dto.setTitle("Sample Task");
        dto.setPriority(TodoPriority.HIGH);

        // Act
        TodoDto result = learnerToolsService.addTodo(100L, dto);

        // Assert
        assertThat(result.getTitle()).isEqualTo("Sample Task");
        assertThat(result.getPriority()).isEqualTo(TodoPriority.HIGH);
    }
}
