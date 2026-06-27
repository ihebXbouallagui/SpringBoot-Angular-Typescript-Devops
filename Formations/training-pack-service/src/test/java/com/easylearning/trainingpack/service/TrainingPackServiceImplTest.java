package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.TrainingPackRequest;
import com.easylearning.trainingpack.dto.TrainingPackResponse;
import com.easylearning.trainingpack.entity.TrainingPack;
import com.easylearning.trainingpack.repository.TrainingPackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrainingPackServiceImplTest {

    @Mock
    private TrainingPackRepository trainingPackRepository;

    @InjectMocks
    private TrainingPackServiceImpl trainingPackService;

    private TrainingPack trainingPack;
    private TrainingPackRequest trainingPackRequest;

    @BeforeEach
    void setUp() {
        // Initialiser les données de test
        trainingPack = TrainingPack.builder()
                .idTrainingPack(1L)
                .titlePack("Java Fundamentals")
                .descriptionPack("Learn Java basics")
                .createdDateP(LocalDateTime.now())
                .expireDate(LocalDateTime.now().plusMonths(6))
                .build();

        trainingPackRequest = TrainingPackRequest.builder()
                .titlePack("Java Fundamentals")
                .descriptionPack("Learn Java basics")
                .expireDate(LocalDateTime.now().plusMonths(6))
                .build();
    }

    @Test
    void testFindAll_ShouldReturnAllTrainingPacks() {
        // Given
        TrainingPack pack2 = TrainingPack.builder()
                .idTrainingPack(2L)
                .titlePack("Spring Boot")
                .descriptionPack("Learn Spring Boot")
                .createdDateP(LocalDateTime.now())
                .build();

        List<TrainingPack> packs = Arrays.asList(trainingPack, pack2);
        when(trainingPackRepository.findAll()).thenReturn(packs);

        // When
        List<TrainingPackResponse> result = trainingPackService.findAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Java Fundamentals", result.get(0).getTitlePack());
        assertEquals("Spring Boot", result.get(1).getTitlePack());
        verify(trainingPackRepository, times(1)).findAll();
    }

    @Test
    void testFindAll_ShouldReturnEmptyList_WhenNoPacksExist() {
        // Given
        when(trainingPackRepository.findAll()).thenReturn(Arrays.asList());

        // When
        List<TrainingPackResponse> result = trainingPackService.findAll();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(trainingPackRepository, times(1)).findAll();
    }

    @Test
    void testFindById_ShouldReturnTrainingPack_WhenIdExists() {
        // Given
        when(trainingPackRepository.findById(1L)).thenReturn(Optional.of(trainingPack));

        // When
        TrainingPackResponse result = trainingPackService.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getIdTrainingPack());
        assertEquals("Java Fundamentals", result.getTitlePack());
        assertEquals("Learn Java basics", result.getDescriptionPack());
        verify(trainingPackRepository, times(1)).findById(1L);
    }

    @Test
    void testFindById_ShouldThrowException_WhenIdDoesNotExist() {
        // Given
        when(trainingPackRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            trainingPackService.findById(999L);
        });

        assertTrue(exception.getMessage().contains("Training Pack non trouvé"));
        verify(trainingPackRepository, times(1)).findById(999L);
    }

    @Test
    void testCreate_ShouldCreateAndReturnTrainingPack() {
        // Given
        when(trainingPackRepository.save(any(TrainingPack.class))).thenReturn(trainingPack);

        // When
        TrainingPackResponse result = trainingPackService.create(trainingPackRequest);

        // Then
        assertNotNull(result);
        assertEquals("Java Fundamentals", result.getTitlePack());
        assertEquals("Learn Java basics", result.getDescriptionPack());
        assertNotNull(result.getExpireDate());
        verify(trainingPackRepository, times(1)).save(any(TrainingPack.class));
    }

    @Test
    void testCreate_ShouldSetCreatedDate() {
        // Given
        TrainingPack savedPack = TrainingPack.builder()
                .idTrainingPack(1L)
                .titlePack("Java Fundamentals")
                .descriptionPack("Learn Java basics")
                .createdDateP(LocalDateTime.now())
                .expireDate(LocalDateTime.now().plusMonths(6))
                .build();

        when(trainingPackRepository.save(any(TrainingPack.class))).thenReturn(savedPack);

        // When
        TrainingPackResponse result = trainingPackService.create(trainingPackRequest);

        // Then
        assertNotNull(result);
        assertNotNull(result.getCreatedDateP());
        verify(trainingPackRepository, times(1)).save(any(TrainingPack.class));
    }

    @Test
    void testUpdate_ShouldUpdateAndReturnTrainingPack_WhenIdExists() {
        // Given
        TrainingPackRequest updateRequest = TrainingPackRequest.builder()
                .titlePack("Advanced Java")
                .descriptionPack("Advanced Java concepts")
                .expireDate(LocalDateTime.now().plusYears(1))
                .build();

        TrainingPack updatedPack = TrainingPack.builder()
                .idTrainingPack(1L)
                .titlePack("Advanced Java")
                .descriptionPack("Advanced Java concepts")
                .createdDateP(trainingPack.getCreatedDateP())
                .expireDate(updateRequest.getExpireDate())
                .build();

        when(trainingPackRepository.findById(1L)).thenReturn(Optional.of(trainingPack));
        when(trainingPackRepository.save(any(TrainingPack.class))).thenReturn(updatedPack);

        // When
        TrainingPackResponse result = trainingPackService.update(1L, updateRequest);

        // Then
        assertNotNull(result);
        assertEquals("Advanced Java", result.getTitlePack());
        assertEquals("Advanced Java concepts", result.getDescriptionPack());
        verify(trainingPackRepository, times(1)).findById(1L);
        verify(trainingPackRepository, times(1)).save(any(TrainingPack.class));
    }

    @Test
    void testUpdate_ShouldThrowException_WhenIdDoesNotExist() {
        // Given
        when(trainingPackRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            trainingPackService.update(999L, trainingPackRequest);
        });

        assertTrue(exception.getMessage().contains("Training Pack non trouvé"));
        verify(trainingPackRepository, times(1)).findById(999L);
        verify(trainingPackRepository, never()).save(any(TrainingPack.class));
    }

    @Test
    void testDeleteById_ShouldDeleteTrainingPack_WhenIdExists() {
        // Given
        when(trainingPackRepository.existsById(1L)).thenReturn(true);
        doNothing().when(trainingPackRepository).deleteById(1L);

        // When
        trainingPackService.deleteById(1L);

        // Then
        verify(trainingPackRepository, times(1)).existsById(1L);
        verify(trainingPackRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteById_ShouldThrowException_WhenIdDoesNotExist() {
        // Given
        when(trainingPackRepository.existsById(anyLong())).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            trainingPackService.deleteById(999L);
        });

        assertTrue(exception.getMessage().contains("Training Pack non trouvé"));
        verify(trainingPackRepository, times(1)).existsById(999L);
        verify(trainingPackRepository, never()).deleteById(anyLong());
    }

    @Test
    void testLevelCalculation_Debutant() {
        // Given - Pack with 0 content (will be "Non défini")
        TrainingPack packWithNoContent = TrainingPack.builder()
                .idTrainingPack(1L)
                .titlePack("Test Pack")
                .descriptionPack("Test")
                .createdDateP(LocalDateTime.now())
                .build();

        when(trainingPackRepository.findById(1L)).thenReturn(Optional.of(packWithNoContent));

        // When
        TrainingPackResponse result = trainingPackService.findById(1L);

        // Then
        assertEquals("Non défini", result.getLevel());
        assertEquals(0, result.getContentCount());
    }
}
