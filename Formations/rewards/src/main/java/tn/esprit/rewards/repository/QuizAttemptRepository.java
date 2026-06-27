package tn.esprit.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.rewards.entity.QuizAttempt;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserId(Long userId);  // Get all attempts for a user

    List<QuizAttempt> findByQuizId(Long quizId);  // Optional: get all attempts for a quiz

    // Check if a user has already passed a specific quiz
    boolean existsByUserIdAndQuizIdAndPassedTrue(Long userId, Long quizId);
}