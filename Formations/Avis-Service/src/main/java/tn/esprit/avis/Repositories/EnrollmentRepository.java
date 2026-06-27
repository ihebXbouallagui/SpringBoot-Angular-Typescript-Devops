package tn.esprit.avis.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.avis.Entities.Enrollment;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByEmail(String email);
    Optional<Enrollment> findByEmailAndFormationId(String email, Long formationId);
    Optional<Enrollment> findByStripeSessionId(String stripeSessionId);
    boolean existsByEmailAndFormationIdAndStatus(String email, Long formationId, String status);
    boolean existsByEmailIgnoreCaseAndFormationIdAndStatus(String email, Long formationId, String status);
}
