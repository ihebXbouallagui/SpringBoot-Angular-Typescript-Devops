package tn.esprit.certifications.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.dto.CertificationSummaryDto;
import tn.esprit.certifications.core.dto.PortfolioStatusSyncDto;
import tn.esprit.certifications.core.dto.PortfolioSyncCertificateDto;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.exception.DuplicateCertificationNameException;
import tn.esprit.certifications.core.repository.CertificationRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CertificationServiceImpl implements CertificationService {

    private final CertificationRepository certificationRepository;
    private final AuditService auditService;
    private final PortfolioIntegrationService portfolioIntegrationService;

    public CertificationServiceImpl(CertificationRepository certificationRepository,
                                    AuditService auditService,
                                    PortfolioIntegrationService portfolioIntegrationService) {
        this.certificationRepository = certificationRepository;
        this.auditService = auditService;
        this.portfolioIntegrationService = portfolioIntegrationService;
    }

    @Override
    public Certification create(Certification certification) {
        // Unicité certification
        String name = certification.getName() != null ? certification.getName().trim() : "";
        if (!name.isEmpty() && !certificationRepository.findByNameIgnoreCase(name).isEmpty()) {
            throw new DuplicateCertificationNameException("Une certification avec ce nom existe déjà.");
        }

        // Auto‑set issue/expiry dates if validityDays is provided but dates are missing
        if (certification.getIssueDate() == null && certification.getValidityDays() != null) {
            LocalDate now = LocalDate.now();
            certification.setIssueDate(now);
            certification.setExpiryDate(now.plusDays(certification.getValidityDays()));
        } else if (certification.getIssueDate() != null && certification.getValidityDays() != null
                && certification.getExpiryDate() == null) {
            certification.setExpiryDate(certification.getIssueDate().plusDays(certification.getValidityDays()));
        }

        // Ensure public token exists for QR / public verification
        if (certification.getPublicToken() == null || certification.getPublicToken().isBlank()) {
            certification.setPublicToken(UUID.randomUUID().toString());
        }

        // Versioning automatique: première version
        certification.setDocumentVersion(1);

        Certification saved = certificationRepository.save(certification);
        auditService.logCreate(saved, certification.getOwnerEmail() != null ? certification.getOwnerEmail() : "system");
        syncIssuedCertificationToPortfolio(saved);
        return saved;
    }

    @Override
    public Certification update(Long id, Certification certification) {
        Certification existing = certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        // Unicité certification (exclure l'ID actuel)
        String name = certification.getName() != null ? certification.getName().trim() : "";
        if (!name.isEmpty() && !certificationRepository.findByNameIgnoreCaseAndIdNot(name, id).isEmpty()) {
            throw new DuplicateCertificationNameException("Une certification avec ce nom existe déjà.");
        }

        Certification before = cloneForAudit(existing);

        existing.setName(certification.getName());
        existing.setDescription(certification.getDescription());
        existing.setVersion(certification.getVersion());
        existing.setValidityDays(certification.getValidityDays());
        existing.setIssueDate(certification.getIssueDate());
        existing.setExpiryDate(certification.getExpiryDate());
        existing.setOwnerEmail(certification.getOwnerEmail());
        existing.setPrice(certification.getPrice());
        existing.setIsPremium(certification.getIsPremium());

        // Recalculate expiry date if validityDays has changed and issueDate is known
        if (existing.getIssueDate() != null && existing.getValidityDays() != null) {
            existing.setExpiryDate(existing.getIssueDate().plusDays(existing.getValidityDays()));
        }

        // Versioning: nouvelle version = nouveau document
        int newVersion = (existing.getDocumentVersion() == null ? 0 : existing.getDocumentVersion()) + 1;
        existing.setDocumentVersion(newVersion);

        Certification saved = certificationRepository.save(existing);
        auditService.logUpdate(before, saved, certification.getOwnerEmail() != null ? certification.getOwnerEmail() : "system", newVersion);
        syncCertificationStatusToPortfolio(saved.getId(), isExpiredByDate(saved) ? "EXPIRED" : "VALID");
        return saved;
    }

    @Override
    public void delete(Long id) {
        Certification cert = certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification not found"));
        String name = cert.getName();
        certificationRepository.deleteById(id);
        auditService.logDelete(id, name, cert.getOwnerEmail() != null ? cert.getOwnerEmail() : "system");
        syncCertificationStatusToPortfolio(id, "REVOKED");
    }

    private Certification cloneForAudit(Certification c) {
        Certification clone = new Certification();
        clone.setId(c.getId());
        clone.setName(c.getName());
        clone.setDescription(c.getDescription());
        clone.setVersion(c.getVersion());
        clone.setValidityDays(c.getValidityDays());
        clone.setIssueDate(c.getIssueDate());
        clone.setExpiryDate(c.getExpiryDate());
        clone.setOwnerEmail(c.getOwnerEmail());
        clone.setPrice(c.getPrice());
        clone.setIsPremium(c.getIsPremium());
        clone.setDocumentVersion(c.getDocumentVersion());
        return clone;
    }

    @Override
    public Certification getById(Long id) {
        return certificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Certification not found"));
    }

    @Override
    public List<Certification> getAll() {
        return certificationRepository.findAll();
    }

    @Override
    public List<Certification> getByOwnerEmail(String ownerEmail) {
        return certificationRepository.findByOwnerEmail(ownerEmail);
    }

    @Override
    public CertificationSummaryDto getSummary(int expiringSoonInDays) {
        LocalDate today = LocalDate.now();
        LocalDate soonThreshold = today.plusDays(expiringSoonInDays);

        long total = certificationRepository.count();
        long expired = certificationRepository.countByExpiryDateBefore(today);
        long expiringSoon = certificationRepository.countByExpiryDateBetween(today.plusDays(1), soonThreshold);

        long active = total - expired;

        CertificationSummaryDto dto = new CertificationSummaryDto();
        dto.setTotal(total);
        dto.setExpired(expired);
        dto.setExpiringSoon(expiringSoon);
        dto.setActive(active);
        return dto;
    }

    @Override
    public List<Certification> getExpiringSoon(int days) {
        LocalDate today = LocalDate.now();
        LocalDate soonThreshold = today.plusDays(days);
        return certificationRepository.findByExpiryDateBetween(today.plusDays(1), soonThreshold);
    }

    @Override
    public List<Certification> search(String query) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) {
            return certificationRepository.findAll();
        }
        return certificationRepository
                .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrVersionContainingIgnoreCase(q, q, q);
    }

    @Override
    public Page<Certification> getPage(Pageable pageable) {
        return certificationRepository.findAll(pageable);
    }

    @Override
    public Certification getByPublicToken(String publicToken) {
        return certificationRepository.findByPublicToken(publicToken)
                .orElseThrow(() -> new RuntimeException("Certification not found for provided token"));
    }

    @Override
    public int resyncAllToPortfolio() {
        List<Certification> certifications = certificationRepository.findAll();
        int count = 0;
        for (Certification certification : certifications) {
            syncIssuedCertificationToPortfolio(certification);
            count++;
        }
        return count;
    }

    private void syncIssuedCertificationToPortfolio(Certification certification) {
        try {
            PortfolioSyncCertificateDto dto = new PortfolioSyncCertificateDto();
            dto.setLearnerId(resolveLearnerId(certification));
            dto.setCertificateId(certification.getId());
            dto.setCertificateTitle(certification.getName());
            dto.setCourseTitle(certification.getName());
            dto.setIssueDate(certification.getIssueDate() != null ? certification.getIssueDate() : LocalDate.now());
            dto.setCertificateStatus(isExpiredByDate(certification) ? "EXPIRED" : "VALID");
            portfolioIntegrationService.syncIssuedCertificate(dto);
        } catch (RuntimeException ignored) {
            // Keep certification flow available even if portfolio service is temporarily unavailable.
        }
    }

    private void syncCertificationStatusToPortfolio(Long certificateId, String status) {
        try {
            PortfolioStatusSyncDto dto = new PortfolioStatusSyncDto();
            dto.setCertificateStatus(status);
            portfolioIntegrationService.syncCertificateStatus(certificateId, dto);
        } catch (RuntimeException ignored) {
            // Keep certification flow available even if portfolio service is temporarily unavailable.
        }
    }

    private Long resolveLearnerId(Certification certification) {
        String email = certification.getOwnerEmail();
        if (email == null || email.isBlank()) {
            return 0L;
        }
        String digits = email.replaceAll("\\D+", "");
        if (!digits.isBlank()) {
            try {
                return Long.parseLong(digits);
            } catch (NumberFormatException ignored) {
                // fallback below
            }
        }
        // TODO: replace this fallback with real learner/user id from identity service.
        return (long) Math.abs(email.toLowerCase().hashCode());
    }

    private boolean isExpiredByDate(Certification certification) {
        return certification.getExpiryDate() != null && certification.getExpiryDate().isBefore(LocalDate.now());
    }
}

