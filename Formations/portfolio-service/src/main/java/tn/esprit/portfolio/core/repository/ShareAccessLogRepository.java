package tn.esprit.portfolio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.portfolio.core.entity.ShareAccessLog;

public interface ShareAccessLogRepository extends JpaRepository<ShareAccessLog, Long> {

    long countByPortfolioCertificateId(Long portfolioCertificateId);
}
