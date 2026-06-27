package tn.esprit.training.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.training.Entities.QuizAttempt;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    // Utiliser userId (Long) au lieu de User
    List<QuizAttempt> findByUserIdAndQuizId(Long userId, Long quizId);

    @Query("SELECT COUNT(qa) FROM QuizAttempt qa WHERE qa.userId = :userId AND qa.quiz.id = :quizId")
    int countAttemptsByUserAndQuiz(@Param("userId") Long userId, @Param("quizId") Long quizId);

    @Query("SELECT qa FROM QuizAttempt qa WHERE qa.userId = :userId AND qa.quiz.id = :quizId AND qa.passed = true")
    Optional<QuizAttempt> findPassedAttempt(@Param("userId") Long userId, @Param("quizId") Long quizId);

    @Query("SELECT AVG(qa.score) FROM QuizAttempt qa WHERE qa.quiz.id = :quizId")
    Double getAverageScoreForQuiz(@Param("quizId") Long quizId);
}