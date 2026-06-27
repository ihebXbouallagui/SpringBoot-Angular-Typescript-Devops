package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Repositories.FormationRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FormationServiceTest {

    @Mock
    private FormationRepository repository;

    @InjectMocks
    private FormationService formationService;

    private Formation formation;

    @BeforeEach
    void setUp() {
        formation = Formation.builder()
                .id(1L)
                .title("Java Spring Boot")
                .description("Professional course on microservices")
                .level("ADVANCED")
                .price(99.99)
                .active(true)
                .build();
    }

    @Test
    void create_ShouldReturnSavedFormation() {
        when(repository.save(any(Formation.class))).thenReturn(formation);

        Formation saved = formationService.create(new Formation());

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Java Spring Boot");
        verify(repository, times(1)).save(any(Formation.class));
    }

    @Test
    void getById_WhenIdExists_ShouldReturnFormation() {
        when(repository.findById(1L)).thenReturn(Optional.of(formation));

        Formation found = formationService.getById(1L);

        assertThat(found).isEqualTo(formation);
    }

    @Test
    void getById_WhenIdDoesNotExist_ShouldThrowException() {
        when(repository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> formationService.getById(2L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Formation not found");
    }

    @Test
    void getAll_ShouldReturnList() {
        List<Formation> formations = Arrays.asList(formation, new Formation());
        when(repository.findAll()).thenReturn(formations);

        List<Formation> result = formationService.getAll();

        assertThat(result).hasSize(2);
        verify(repository, times(1)).findAll();
    }

    @Test
    void delete_WhenIdExists_ShouldDelete() {
        when(repository.findById(1L)).thenReturn(Optional.of(formation));

        formationService.delete(1L);

        verify(repository, times(1)).delete(formation);
    }

    @Test
    void update_ShouldReturnUpdatedFormation() {
        Formation newData = Formation.builder()
                .title("Updated Title")
                .description("Updated Desc")
                .level("BEGINNER")
                .price(49.99)
                .active(false)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(formation));
        when(repository.save(any(Formation.class))).thenReturn(formation);

        Formation updated = formationService.update(1L, newData);

        assertThat(updated.getTitle()).isEqualTo("Updated Title");
        assertThat(updated.getPrice()).isEqualTo(49.99);
        verify(repository, times(1)).save(formation);
    }
}
