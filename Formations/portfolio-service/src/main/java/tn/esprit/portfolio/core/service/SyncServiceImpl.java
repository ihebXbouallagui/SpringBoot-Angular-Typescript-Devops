package tn.esprit.portfolio.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.StatusSyncDto;
import tn.esprit.portfolio.core.dto.SyncCertificateDto;
import tn.esprit.portfolio.core.entity.CertificateStatus;
import tn.esprit.portfolio.core.entity.PortfolioCertificate;
import tn.esprit.portfolio.core.exception.DuplicatePortfolioCertificateException;
import tn.esprit.portfolio.core.exception.PortfolioCertificateNotFoundException;
import tn.esprit.portfolio.core.repository.PortfolioCertificateRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SyncServiceImpl implements SyncService {

    private static final Logger log = LoggerFactory.getLogger(SyncServiceImpl.class);

    private final PortfolioCertificateRepository portfolioCertificateRepository;

    public SyncServiceImpl(PortfolioCertificateRepository portfolioCertificateRepository) {
        this.portfolioCertificateRepository = portfolioCertificateRepository;
    }

    @Override
    public PortfolioCertificateDto synchronizeIssuedCertificate(SyncCertificateDto dto) {
        log.info("Incoming sync request for certificate {} and learner {}", dto.getCertificateId(), dto.getLearnerId());
        boolean exists = portfolioCertificateRepository.existsByLearnerIdAndCertificateId(dto.getLearnerId(), dto.getCertificateId());
        if (exists) {
            log.warn("Portfolio certificate {} already synchronized for learner {}", dto.getCertificateId(), dto.getLearnerId());
            throw new DuplicatePortfolioCertificateException("Portfolio certificate already exists for learner and certificate");
        }

        PortfolioCertificate entity = new PortfolioCertificate();
        entity.setLearnerId(dto.getLearnerId());
        entity.setLearnerName(dto.getLearnerName());
        entity.setCertificateId(dto.getCertificateId());
        entity.setCertificateTitle(dto.getCertificateTitle());
        entity.setCourseTitle(dto.getCourseTitle());
        entity.setIssueDate(dto.getIssueDate());
        entity.setCertificateStatus(dto.getCertificateStatus());
        entity.setShareEnabled(false);
        entity.setShareToken(null);
        entity.setFeatured(false);
        entity.setArchived(false);

        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        log.info("Successfully created portfolio entry for certificate {}", saved.getId());
        return toDto(saved);
    }

    @Override
    public List<PortfolioCertificateDto> synchronizeCertificateStatus(Long certificateId, StatusSyncDto dto) {
        log.info("Status sync request for certificate {} -> {}", certificateId, dto.getCertificateStatus());
        List<PortfolioCertificate> entities = portfolioCertificateRepository.findByCertificateId(certificateId);
        if (entities.isEmpty()) {
            log.error("No portfolio entries found for certificate ID {}", certificateId);
            throw new PortfolioCertificateNotFoundException("No portfolio certificates found for certificate id: " + certificateId);
        }

        return entities.stream().map(entity -> {
            entity.setCertificateStatus(dto.getCertificateStatus());

            if (CertificateStatus.REVOKED.equals(dto.getCertificateStatus())) {
                log.info("Certificate {} REVOKED - cleaning up visibility/sharing", entity.getId());
                entity.setShareEnabled(false);
                entity.setShareToken(null);
                entity.setFeatured(false);
            }

            PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
            return toDto(saved);
        }).collect(Collectors.toList());
    }

    private PortfolioCertificateDto toDto(PortfolioCertificate entity) {
        PortfolioCertificateDto dto = new PortfolioCertificateDto();
        dto.setId(entity.getId());
        dto.setLearnerId(entity.getLearnerId());
        dto.setLearnerName(entity.getLearnerName());
        dto.setCertificateId(entity.getCertificateId());
        dto.setCertificateTitle(entity.getCertificateTitle());
        dto.setCourseTitle(entity.getCourseTitle());
        dto.setIssueDate(entity.getIssueDate());
        dto.setCertificateStatus(entity.getCertificateStatus());
        dto.setVisibility(entity.getVisibility());
        dto.setShareEnabled(entity.getShareEnabled());
        dto.setFeatured(entity.getFeatured());
        dto.setArchived(entity.getArchived());
        dto.setAddedAt(entity.getAddedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setSkills(entity.getSkills());
        dto.setCompletenessScore(calculateCompletenessScore(entity));
        return dto;
    }

    private int calculateCompletenessScore(PortfolioCertificate entity) {
        int score = 40; // Base: entry exists
        if (entity.getLearnerName() != null && !entity.getLearnerName().isBlank()) score += 20;
        if (entity.getSkills() != null && !entity.getSkills().isBlank()) score += 20;
        if (tn.esprit.portfolio.core.entity.Visibility.PUBLIC.equals(entity.getVisibility())) score += 10;
        if (Boolean.TRUE.equals(entity.getShareEnabled())) score += 10;
        return score;
    }
}
