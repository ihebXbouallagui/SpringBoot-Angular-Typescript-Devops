package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.training.Entities.*;
import tn.esprit.training.DTO.*;
import tn.esprit.training.Repositories.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuizAttemptService {

    private final QuizAttemptRepository attemptRepository;
    private final QuizRepository quizRepository;

    @Transactional
    public QuizResultDTO submitQuiz(QuizSubmissionDTO submission) {
        Quiz quiz = quizRepository.findById(submission.getQuizId())
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));

        // Vérifier le nombre de tentatives
        int attemptCount = attemptRepository.countAttemptsByUserAndQuiz(
                submission.getUserId(), quiz.getId());

        // ============ VERSION CORRIGÉE ============
        // Si maxAttempts est atteint, retourner un résultat spécial (pas d'exception)
        if (attemptCount >= quiz.getMaxAttempts()) {
            QuizResultDTO result = new QuizResultDTO();
            result.setScore(0);
            result.setPassed(false);
            result.setAttemptNumber(attemptCount);
            result.setMaxAttempts(quiz.getMaxAttempts());
            result.setMessage("Vous avez atteint le nombre maximum de tentatives (" + quiz.getMaxAttempts() + ").");

            // Calculer le total des points pour l'affichage
            int totalPoints = quiz.getQuestions().stream()
                    .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 1)
                    .sum();
            result.setTotalPoints(totalPoints);
            result.setEarnedPoints(0);

            return result;  // ← Retourne un résultat au lieu de throw
        }

        // Créer la tentative
        QuizAttempt attempt = QuizAttempt.builder()
                .userId(submission.getUserId())
                .quiz(quiz)
                .attemptNumber(attemptCount + 1)
                .answers(submission.getAnswers() != null ? submission.getAnswers() : new HashMap<>())
                .startedAt(LocalDateTime.now())
                .build();

        // Corriger le quiz
        int totalPoints = 0;
        int earnedPoints = 0;
        Map<Long, Boolean> questionResults = new HashMap<>();
        Map<Long, Long> correctAnswers = new HashMap<>();

        for (Question question : quiz.getQuestions()) {
            int questionPoints = question.getPoints() != null ? question.getPoints() : 1;
            totalPoints += questionPoints;

            Long selectedChoiceId = submission.getAnswers() != null ?
                    submission.getAnswers().get(question.getId()) : null;

            // Trouver la bonne réponse
            Long correctChoiceId = question.getChoices().stream()
                    .filter(Choice::getIsCorrect)
                    .findFirst()
                    .map(Choice::getId)
                    .orElse(null);

            correctAnswers.put(question.getId(), correctChoiceId);

            boolean isCorrect = selectedChoiceId != null &&
                    selectedChoiceId.equals(correctChoiceId);

            questionResults.put(question.getId(), isCorrect);

            if (isCorrect) {
                earnedPoints += questionPoints;
            }
        }

        // Calculer le score
        int score = (totalPoints > 0) ? (earnedPoints * 100 / totalPoints) : 0;
        boolean passed = score >= (quiz.getPassingScore() != null ? quiz.getPassingScore() : 50);

        attempt.setScore(score);
        attempt.setPassed(passed);
        attempt.setCompletedAt(LocalDateTime.now());

        attempt = attemptRepository.save(attempt);

        // Préparer le résultat
        QuizResultDTO result = new QuizResultDTO();
        result.setAttemptId(attempt.getId());
        result.setScore(score);
        result.setPassed(passed);
        result.setAttemptNumber(attempt.getAttemptNumber());
        result.setMaxAttempts(quiz.getMaxAttempts() != null ? quiz.getMaxAttempts() : 3);
        result.setTotalPoints(totalPoints);
        result.setEarnedPoints(earnedPoints);
        result.setQuestionResults(questionResults);
        result.setUserAnswers(submission.getAnswers());
        result.setCorrectAnswers(correctAnswers);

        if (passed) {
            result.setMessage("Félicitations ! Vous avez réussi le quiz !");
        } else {
            result.setMessage("Vous n'avez pas atteint le score requis. Réessayez !");
        }

        return result;
    }

    public QuizResultDTO getLastAttempt(Long userId, Long quizId) {
        return attemptRepository.findByUserIdAndQuizId(userId, quizId)
                .stream()
                .findFirst()
                .map(this::mapToResultDTO)
                .orElse(null);
    }

    private QuizResultDTO mapToResultDTO(QuizAttempt attempt) {
        QuizResultDTO dto = new QuizResultDTO();
        dto.setAttemptId(attempt.getId());
        dto.setScore(attempt.getScore());
        dto.setPassed(attempt.getPassed());
        dto.setAttemptNumber(attempt.getAttemptNumber());
        return dto;
    }
}