package tn.esprit.portfolio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.portfolio.core.entity.PortfolioCertificate;

import java.util.List;
import java.util.Optional;

public interface PortfolioCertificateRepository extends JpaRepository<PortfolioCertificate, Long> {

    List<PortfolioCertificate> findByLearnerId(Long learnerId);

    Optional<PortfolioCertificate> findByIdAndLearnerId(Long id, Long learnerId);

    Optional<PortfolioCertificate> findByShareToken(String shareToken);

    boolean existsByLearnerIdAndCertificateId(Long learnerId, Long certificateId);

    List<PortfolioCertificate> findByCertificateId(Long certificateId);
}
