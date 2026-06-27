package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.training.DTO.QuestionDTO;
import tn.esprit.training.DTO.QuizDTO;
import tn.esprit.training.Entities.Question;
import tn.esprit.training.Entities.Quiz;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Repositories.ModuleRepository;
import tn.esprit.training.Repositories.QuestionRepository;
import tn.esprit.training.Repositories.QuizRepository;

import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;
    @Mock
    private QuestionRepository questionRepository;
    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private QuizService quizService;

    private TrainingModule module;
    private Quiz quiz;
    private QuizDTO quizDTO;

    @BeforeEach
    void setUp() {
        module = TrainingModule.builder().id(1L).title("Module 1").build();
        quiz = Quiz.builder()
                .id(1L)
                .title("Spring Quiz")
                .passingScore(70)
                .module(module)
                .build();
        
        quizDTO = new QuizDTO();
        quizDTO.setTitle("Spring Quiz");
        quizDTO.setPassingScore(70);
    }

    @Test
    void createQuiz_ShouldReturnSavedQuiz() {
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(quizRepository.save(any(Quiz.class))).thenReturn(quiz);

        QuizDTO saved = quizService.createQuiz(1L, quizDTO);

        assertThat(saved).isNotNull();
        assertThat(saved.getTitle()).isEqualTo("Spring Quiz");
        verify(quizRepository).save(any(Quiz.class));
    }

    @Test
    void createQuiz_WhenModuleNotFound_ShouldThrowException() {
        when(moduleRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quizService.createQuiz(1L, quizDTO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Module non trouvé");
    }

    @Test
    void addQuestion_ShouldSaveAndReturnQuestion() {
        QuestionDTO questionDTO = new QuestionDTO();
        questionDTO.setText("What is Spring?");
        questionDTO.setPoints(5);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(questionRepository.save(any(Question.class))).thenAnswer(i -> i.getArguments()[0]);

        QuestionDTO saved = quizService.addQuestion(1L, questionDTO);

        assertThat(saved.getText()).isEqualTo("What is Spring?");
        assertThat(saved.getPoints()).isEqualTo(5);
        verify(questionRepository).save(any(Question.class));
    }

    @Test
    void getQuizStatistics_ShouldCalculateCorrectStats() {
        // En réalité, test complexe dépendant des relations Lazy, but mocked logic:
        quiz.setQuestions(Arrays.asList(new Question(), new Question()));
        quiz.setAttempts(Arrays.asList()); // 0 attempts

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        var stats = quizService.getQuizStatistics(1L);

        assertThat(stats.get("quizTitle")).isEqualTo("Spring Quiz");
        assertThat(stats.get("totalQuestions")).isEqualTo(2);
        assertThat(stats.get("totalAttempts")).isEqualTo(0);
    }
}
