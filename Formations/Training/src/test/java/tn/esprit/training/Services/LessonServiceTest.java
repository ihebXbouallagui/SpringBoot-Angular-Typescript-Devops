package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.training.DTO.LessonDTO;
import tn.esprit.training.Entities.Lesson;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Repositories.LessonRepository;
import tn.esprit.training.Repositories.ModuleRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private LessonService lessonService;

    private TrainingModule module;
    private Lesson lesson;
    private LessonDTO lessonDTO;

    @BeforeEach
    void setUp() {
        module = TrainingModule.builder().id(1L).build();
        lesson = Lesson.builder()
                .id(1L)
                .title("Introduction")
                .content("Hello World")
                .module(module)
                .build();
        
        lessonDTO = LessonDTO.builder()
                .title("Introduction")
                .content("Hello World")
                .build();
    }

    @Test
    void create_ShouldReturnSavedLesson() {
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        LessonDTO saved = lessonService.create(1L, lessonDTO);

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Introduction");
        verify(lessonRepository).save(any(Lesson.class));
    }

    @Test
    void getAllByModule_ShouldReturnList() {
        when(lessonRepository.findByModuleId(1L)).thenReturn(Arrays.asList(lesson));

        List<LessonDTO> result = lessonService.getAllByModule(1L);

        assertThat(result).hasSize(1);
    }

    @Test
    void uploadPdf_WhenLessonNotFound_ShouldThrowException() {
        MultipartFile file = mock(MultipartFile.class);
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> 
            lessonService.uploadPdf(1L, file))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("Lesson not found");
    }

    @Test
    void update_ShouldReturnUpdatedLesson() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));
        when(lessonRepository.save(any(Lesson.class))).thenReturn(lesson);

        LessonDTO updated = lessonService.update(1L, lessonDTO);

        assertThat(updated.getTitle()).isEqualTo("Introduction");
    }
}
