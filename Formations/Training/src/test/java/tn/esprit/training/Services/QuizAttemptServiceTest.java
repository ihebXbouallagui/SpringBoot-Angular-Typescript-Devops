package tn.esprit.training.Services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.training.DTO.QuizResultDTO;
import tn.esprit.training.DTO.QuizSubmissionDTO;
import tn.esprit.training.Entities.Choice;
import tn.esprit.training.Entities.Question;
import tn.esprit.training.Entities.Quiz;
import tn.esprit.training.Entities.QuizAttempt;
import tn.esprit.training.Repositories.QuizAttemptRepository;
import tn.esprit.training.Repositories.QuizRepository;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QuizAttemptServiceTest {

    @Mock
    private QuizAttemptRepository attemptRepository;
    @Mock
    private QuizRepository quizRepository;

    @InjectMocks
    private QuizAttemptService attemptService;

    private Quiz quiz;
    private Question question;
    private Choice correctChoice;

    @BeforeEach
    void setUp() {
        correctChoice = Choice.builder().id(10L).text("Correct").isCorrect(true).build();
        Choice wrongChoice = Choice.builder().id(11L).text("Wrong").isCorrect(false).build();

        question = Question.builder()
                .id(5L)
                .text("Question 1")
                .points(10)
                .choices(Arrays.asList(correctChoice, wrongChoice))
                .build();

        quiz = Quiz.builder()
                .id(1L)
                .title("Test Quiz")
                .passingScore(60)
                .maxAttempts(3)
                .questions(Arrays.asList(question))
                .build();
    }

    @Test
    void submitQuiz_WhenAllCorrect_ShouldPassWith100Score() {
        // Arrange
        QuizSubmissionDTO submission = new QuizSubmissionDTO();
        submission.setQuizId(1L);
        submission.setUserId(100L);
        Map<Long, Long> answers = new HashMap<>();
        answers.put(5L, 10L); // Correct choice ID
        submission.setAnswers(answers);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.countAttemptsByUserAndQuiz(100L, 1L)).thenReturn(0);
        when(attemptRepository.save(any(QuizAttempt.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QuizResultDTO result = attemptService.submitQuiz(submission);

        // Assert (AssertJ)
        assertThat(result.getScore()).isEqualTo(100);
        assertThat(result.getPassed()).isTrue();
        assertThat(result.getEarnedPoints()).isEqualTo(10);
        assertThat(result.getMessage()).contains("Félicitations");
    }

    @Test
    void submitQuiz_WhenWrong_ShouldFailWith0Score() {
        // Arrange
        QuizSubmissionDTO submission = new QuizSubmissionDTO();
        submission.setQuizId(1L);
        submission.setUserId(100L);
        Map<Long, Long> answers = new HashMap<>();
        answers.put(5L, 11L); // Wrong choice ID
        submission.setAnswers(answers);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.countAttemptsByUserAndQuiz(100L, 1L)).thenReturn(0);
        when(attemptRepository.save(any(QuizAttempt.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QuizResultDTO result = attemptService.submitQuiz(submission);

        // Assert
        assertThat(result.getScore()).isEqualTo(0);
        assertThat(result.getPassed()).isFalse();
        assertThat(result.getMessage()).contains("Réessayez");
    }

    @Test
    void submitQuiz_WhenMaxAttemptsReached_ShouldReturnMessageWithoutSaving() {
        // Arrange
        QuizSubmissionDTO submission = new QuizSubmissionDTO();
        submission.setQuizId(1L);
        submission.setUserId(100L);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.countAttemptsByUserAndQuiz(100L, 1L)).thenReturn(3); // Max reached

        // Act
        QuizResultDTO result = attemptService.submitQuiz(submission);

        // Assert
        assertThat(result.getMessage()).contains("atteint le nombre maximum");
        verify(attemptRepository, never()).save(any(QuizAttempt.class));
    }
}
