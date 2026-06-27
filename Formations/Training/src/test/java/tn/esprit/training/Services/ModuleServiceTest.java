package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Repositories.FormationRepository;
import tn.esprit.training.Repositories.ModuleRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ModuleServiceTest {

    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private FormationRepository formationRepository;

    @InjectMocks
    private ModuleService moduleService;

    private Formation formation;
    private TrainingModule module;

    @BeforeEach
    void setUp() {
        formation = Formation.builder().id(1L).title("Java Course").build();
        module = TrainingModule.builder()
                .id(1L)
                .title("Spring Basics")
                .content("Introduction to Spring")
                .orderIndex(1)
                .build();
    }

    @Test
    void create_ShouldReturnSavedModule() {
        when(formationRepository.findById(1L)).thenReturn(Optional.of(formation));
        when(moduleRepository.save(any(TrainingModule.class))).thenReturn(module);

        TrainingModule saved = moduleService.create(1L, new TrainingModule());

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Spring Basics");
        verify(moduleRepository).save(any(TrainingModule.class));
    }

    @Test
    void create_WhenFormationNotFound_ShouldReturnNull() {
        when(formationRepository.findById(1L)).thenReturn(Optional.empty());

        TrainingModule result = moduleService.create(1L, new TrainingModule());

        assertThat(result).isNull();
    }

    @Test
    void getAllByFormation_ShouldReturnList() {
        when(moduleRepository.findByFormationId(1L)).thenReturn(Arrays.asList(module));

        List<TrainingModule> result = moduleService.getAllByFormation(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Spring Basics");
    }

    @Test
    void update_ShouldReturnUpdatedModule() {
        TrainingModule newData = TrainingModule.builder()
                .title("Advanced Spring")
                .content("New content")
                .orderIndex(2)
                .build();

        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(moduleRepository.save(any(TrainingModule.class))).thenReturn(module);

        TrainingModule updated = moduleService.update(1L, newData);

        assertThat(updated.getTitle()).isEqualTo("Advanced Spring");
        assertThat(updated.getOrderIndex()).isEqualTo(2);
    }
}
