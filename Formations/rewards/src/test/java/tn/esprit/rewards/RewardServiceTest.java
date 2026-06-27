package tn.esprit.rewards;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import tn.esprit.rewards.entity.*;
import tn.esprit.rewards.repository.*;
import tn.esprit.rewards.service.RewardService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RewardServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @Mock
    private CreditTransactionRepository creditTransactionRepository;

    @Mock
    private RestTemplate restTemplate; // ✅ FIX ADDED

    @InjectMocks
    private RewardService rewardService;

    // ✅ TEST 1: User passes quiz → credits awarded
    @Test
    void shouldPassQuizAndAwardCredits() {

        // GIVEN
        Quiz quiz = new Quiz();
        quiz.setId(1L);

        Question question = new Question();
        question.setId(1L);
        question.setCorrectAnswer("A");

        quiz.setQuestions(List.of(question));

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.existsByUserIdAndQuizIdAndPassedTrue(1L, 1L))
                .thenReturn(false);

        // Optional (clean mock for HTTP call)
        when(restTemplate.postForEntity(anyString(), any(), eq(Void.class)))
                .thenReturn(null);

        // WHEN
        boolean result = rewardService.submitQuiz(
                1L,
                1L,
                Map.of(1L, "A")
        );

        // THEN
        assertTrue(result);
        verify(creditTransactionRepository, times(1)).save(any());
        verify(quizAttemptRepository, times(1)).save(any());
        verify(restTemplate, times(1)).postForEntity(anyString(), any(), eq(Void.class));
    }

    // ❌ TEST 2: User fails quiz → no credits
    @Test
    void shouldFailQuiz() {

        Quiz quiz = new Quiz();
        quiz.setId(1L);

        Question question = new Question();
        question.setId(1L);
        question.setCorrectAnswer("A");

        quiz.setQuestions(List.of(question));

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));
        when(quizAttemptRepository.existsByUserIdAndQuizIdAndPassedTrue(1L, 1L))
                .thenReturn(false);

        boolean result = rewardService.submitQuiz(
                1L,
                1L,
                Map.of(1L, "B")
        );

        assertFalse(result);
        verify(creditTransactionRepository, never()).save(any());
        verify(restTemplate, never()).postForEntity(anyString(), any(), eq(Void.class));
    }

    // 🚫 TEST 3: User already passed → exception
    @Test
    void shouldThrowExceptionIfAlreadyPassed() {

        when(quizAttemptRepository.existsByUserIdAndQuizIdAndPassedTrue(1L, 1L))
                .thenReturn(true);

        assertThrows(IllegalStateException.class, () -> {
            rewardService.submitQuiz(1L, 1L, Map.of());
        });
    }

    // 📌 TEST 4: Get quiz by ID
    @Test
    void shouldReturnQuiz() {

        Quiz quiz = new Quiz();
        quiz.setId(1L);

        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        Quiz result = rewardService.getQuiz(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    // ❌ TEST 5: Quiz not found
    @Test
    void shouldThrowIfQuizNotFound() {

        when(quizRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            rewardService.getQuiz(1L);
        });
    }
}