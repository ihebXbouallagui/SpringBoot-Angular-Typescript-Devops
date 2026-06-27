package tn.esprit.certifications.core.service;

import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.entity.CertificationAuditLog;

import java.util.List;

public interface AuditService {

    void logCreate(Certification cert, String changedBy);

    void logUpdate(Certification oldCert, Certification newCert, String changedBy, int newVersion);

    void logDelete(Long certificationId, String certName, String changedBy);

    void logRenew(Certification cert, String changedBy);

    List<CertificationAuditLog> getAuditLogForCertification(Long certificationId, int limit);
}
