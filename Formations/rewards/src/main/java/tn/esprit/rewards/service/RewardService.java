package tn.esprit.rewards.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tn.esprit.rewards.entity.*;
import tn.esprit.rewards.repository.*;

import java.util.List;
import java.util.Map;

@Service
public class RewardService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private CreditTransactionRepository creditTransactionRepository;

    @Autowired
    private RestTemplate restTemplate;

    // ===========================
    // 🎯 QUIZ (USER SIDE)
    // ===========================

    public Quiz getQuiz(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public boolean submitQuiz(Long userId, Long quizId, Map<Long, String> answers) {

        // 🚫 Prevent multiple passes
        if (hasUserPassedQuiz(userId, quizId)) {
            throw new IllegalStateException("You have already passed this quiz.");
        }

        Quiz quiz = getQuiz(quizId);

        boolean passed = quiz.getQuestions().stream()
                .allMatch(q -> {
                    // Try getting answer by Long key
                    Object rawAnswer = answers.get(q.getId());
                    // Fallback to String key (Jackson deserialization issue)
                    if (rawAnswer == null) {
                        rawAnswer = answers.get(String.valueOf(q.getId()));
                    }
                    String answer = rawAnswer != null ? String.valueOf(rawAnswer) : "";
                    return q.getCorrectAnswer() != null && q.getCorrectAnswer().trim().equalsIgnoreCase(answer.trim());
                });

        // Save attempt
        QuizAttempt attempt = new QuizAttempt();
        attempt.setUserId(userId);
        attempt.setQuiz(quiz);
        attempt.setPassed(passed);
        quizAttemptRepository.save(attempt);

        // Award credits
        if (passed) {
            CreditTransaction transaction = new CreditTransaction();
            transaction.setUserId(userId);
            transaction.setCredits(5);
            transaction.setDescription("Passed quiz: " + quiz.getTitle());
            creditTransactionRepository.save(transaction);

            String url = "http://user-service:8082/users/" + userId + "/credits/add?amount=5";
            restTemplate.postForEntity(url, null, Void.class);
        }

        return passed;
    }

    public boolean hasUserPassedQuiz(Long userId, Long quizId) {
        return quizAttemptRepository.existsByUserIdAndQuizIdAndPassedTrue(userId, quizId);
    }

    // ===========================
    // 💰 CREDITS
    // ===========================

    public List<CreditTransaction> getUserCredits(Long userId) {
        return creditTransactionRepository.findByUserId(userId);
    }

    // ===========================
    // 🛠 BACKOFFICE - QUIZ CRUD
    // ===========================

    // ➕ CREATE
    public Quiz createQuiz(Quiz quiz) {

        // 🔥 Ensure relationship is set
        if (quiz.getQuestions() != null) {
            quiz.getQuestions().forEach(q -> q.setQuiz(quiz));
        }

        return quizRepository.save(quiz);
    }

    // ✏️ UPDATE (FULLY HANDLES QUESTIONS)
    public Quiz updateQuiz(Long id, Quiz updatedQuiz) {

        Quiz existingQuiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        // ✅ Update basic fields
        existingQuiz.setTitle(updatedQuiz.getTitle());
        existingQuiz.setDescription(updatedQuiz.getDescription());

        // ✅ Clear old questions
        existingQuiz.getQuestions().clear();

        // ✅ Add new questions safely
        if (updatedQuiz.getQuestions() != null) {
            updatedQuiz.getQuestions().forEach(q -> {
                q.setQuiz(existingQuiz); // 🔥 VERY IMPORTANT
                existingQuiz.getQuestions().add(q);
            });
        }

        return quizRepository.save(existingQuiz);
    }

    // 🗑 DELETE
    public void deleteQuiz(Long id) {
        if (!quizRepository.existsById(id)) {
            throw new RuntimeException("Quiz not found");
        }
        quizRepository.deleteById(id);
    }
}