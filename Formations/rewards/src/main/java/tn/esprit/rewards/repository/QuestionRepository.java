package tn.esprit.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.rewards.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    // Optional: find questions by quiz
}