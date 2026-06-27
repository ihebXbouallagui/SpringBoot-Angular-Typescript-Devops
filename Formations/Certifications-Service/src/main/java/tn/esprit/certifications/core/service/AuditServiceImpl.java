package tn.esprit.certifications.core.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.entity.CertificationAuditLog;
import tn.esprit.certifications.core.repository.CertificationAuditLogRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditServiceImpl implements AuditService {

    private final CertificationAuditLogRepository auditLogRepository;

    public AuditServiceImpl(CertificationAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void logCreate(Certification cert, String changedBy) {
        CertificationAuditLog log = new CertificationAuditLog();
        log.setCertificationId(cert.getId());
        log.setAction("CREATE");
        log.setNewValue(toSummary(cert));
        log.setChangedBy(changedBy);
        log.setChangedAt(LocalDateTime.now());
        log.setDocumentVersion(1);
        auditLogRepository.save(log);
    }

    @Override
    public void logUpdate(Certification oldCert, Certification newCert, String changedBy, int newVersion) {
        CertificationAuditLog log = new CertificationAuditLog();
        log.setCertificationId(newCert.getId());
        log.setAction("UPDATE");
        log.setOldValue(toSummary(oldCert));
        log.setNewValue(toSummary(newCert));
        log.setChangedBy(changedBy);
        log.setChangedAt(LocalDateTime.now());
        log.setDocumentVersion(newVersion);
        auditLogRepository.save(log);
    }

    @Override
    public void logDelete(Long certificationId, String certName, String changedBy) {
        CertificationAuditLog log = new CertificationAuditLog();
        log.setCertificationId(certificationId);
        log.setAction("DELETE");
        log.setOldValue("Name: " + certName);
        log.setChangedBy(changedBy);
        log.setChangedAt(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    @Override
    public void logRenew(Certification cert, String changedBy) {
        CertificationAuditLog log = new CertificationAuditLog();
        log.setCertificationId(cert.getId());
        log.setAction("RENEW");
        log.setNewValue(toSummary(cert));
        log.setChangedBy(changedBy);
        log.setChangedAt(LocalDateTime.now());
        log.setDocumentVersion(cert.getDocumentVersion());
        auditLogRepository.save(log);
    }

    @Override
    public List<CertificationAuditLog> getAuditLogForCertification(Long certificationId, int limit) {
        return auditLogRepository.findByCertificationIdOrderByChangedAtDesc(
                certificationId, PageRequest.of(0, limit));
    }

    private String toSummary(Certification c) {
        if (c == null) return "";
        return String.format("id=%d, name=%s, version=%s, issue=%s, expiry=%s",
                c.getId(), c.getName(), c.getVersion(),
                c.getIssueDate(), c.getExpiryDate());
    }
}
