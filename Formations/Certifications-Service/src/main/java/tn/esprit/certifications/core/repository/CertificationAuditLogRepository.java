package tn.esprit.certifications.core.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.certifications.core.entity.CertificationAuditLog;

import java.util.List;

public interface CertificationAuditLogRepository extends JpaRepository<CertificationAuditLog, Long> {

    List<CertificationAuditLog> findByCertificationIdOrderByChangedAtDesc(Long certificationId, Pageable pageable);
}
