package tn.esprit.certifications.core.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.certifications.core.entity.QuizAttempt;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserEmailOrderByAttemptedAtDesc(String userEmail);

    List<QuizAttempt> findByUserEmailAndCertificationIdOrderByAttemptedAtDesc(String userEmail, Long certificationId);

    boolean existsByUserEmailAndCertification_IdAndPassedTrue(String userEmail, Long certificationId);

    List<QuizAttempt> findAllByOrderByAttemptedAtDesc(Pageable pageable);

    List<QuizAttempt> findByCertification_IdOrderByAttemptedAtDesc(Long certificationId, Pageable pageable);
}

