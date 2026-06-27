package tn.esprit.certifications.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.certifications.core.entity.QuizQuestion;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByCertificationId(Long certificationId);
}

