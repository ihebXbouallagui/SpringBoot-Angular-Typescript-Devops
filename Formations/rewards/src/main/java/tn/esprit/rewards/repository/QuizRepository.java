package tn.esprit.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.rewards.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    // You can add custom queries here if needed
}