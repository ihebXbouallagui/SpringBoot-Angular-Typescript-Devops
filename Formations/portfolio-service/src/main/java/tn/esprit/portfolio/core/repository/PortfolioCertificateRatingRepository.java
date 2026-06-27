package tn.esprit.portfolio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.portfolio.core.entity.PortfolioCertificateRating;

import java.util.Optional;

@Repository
public interface PortfolioCertificateRatingRepository extends JpaRepository<PortfolioCertificateRating, Long> {
    Optional<PortfolioCertificateRating> findByLearnerIdAndPortfolioCertificateId(Long learnerId, Long portfolioCertificateId);
    Optional<PortfolioCertificateRating> findByPortfolioCertificateId(Long portfolioCertificateId);
}
