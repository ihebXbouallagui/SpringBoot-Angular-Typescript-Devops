package tn.esprit.portfolio.core.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.dto.ShareLinkResponseDto;
import tn.esprit.portfolio.core.entity.CertificateStatus;
import tn.esprit.portfolio.core.entity.PortfolioCertificate;
import tn.esprit.portfolio.core.entity.Visibility;
import tn.esprit.portfolio.core.exception.InvalidShareOperationException;
import tn.esprit.portfolio.core.exception.PortfolioCertificateNotFoundException;
import tn.esprit.portfolio.core.exception.ShareLinkNotFoundException;
import tn.esprit.portfolio.core.repository.PortfolioCertificateRepository;

import java.util.UUID;

@Service
public class ShareServiceImpl implements ShareService {

    private final PortfolioCertificateRepository portfolioCertificateRepository;
    private final PortfolioService portfolioService;
    private final AccessLogService accessLogService;

    @Value("${portfolio.public-base-url:http://localhost:8086/api/public/certificates/share}")
    private String publicBaseUrl;

    public ShareServiceImpl(PortfolioCertificateRepository portfolioCertificateRepository,
                            PortfolioService portfolioService,
                            AccessLogService accessLogService) {
        this.portfolioCertificateRepository = portfolioCertificateRepository;
        this.portfolioService = portfolioService;
        this.accessLogService = accessLogService;
    }

    @Override
    public ShareLinkResponseDto generateShareLink(Long portfolioCertificateId, Long learnerId) {
        portfolioService.validateLearnerOwnership(portfolioCertificateId, learnerId);

        PortfolioCertificate entity = portfolioCertificateRepository.findById(portfolioCertificateId)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));

        if (!CertificateStatus.VALID.equals(entity.getCertificateStatus())) {
            throw new InvalidShareOperationException("Only VALID certificates can be shared");
        }

        if (!Visibility.PUBLIC.equals(entity.getVisibility())) {
            throw new InvalidShareOperationException("Only PUBLIC certificates can be shared");
        }

        if (Boolean.TRUE.equals(entity.getArchived())) {
            throw new InvalidShareOperationException("Archived certificates cannot be shared");
        }

        String token = generateUniqueShareToken();
        entity.setShareToken(token);
        entity.setShareEnabled(true);
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);

        ShareLinkResponseDto dto = new ShareLinkResponseDto();
        dto.setPortfolioCertificateId(saved.getId());
        dto.setShareToken(saved.getShareToken());
        dto.setPublicUrl(publicBaseUrl + "/" + saved.getShareToken());
        return dto;
    }

    @Override
    public void revokeShareLink(Long portfolioCertificateId, Long learnerId) {
        portfolioService.validateLearnerOwnership(portfolioCertificateId, learnerId);
        disableSharingByPortfolioCertificateId(portfolioCertificateId);
    }

    @Override
    public PublicCertificateResponseDto getPublicCertificateByToken(String token, String ipAddress, String userAgent) {
        PortfolioCertificate entity = portfolioCertificateRepository.findByShareToken(token)
                .orElseThrow(() -> new ShareLinkNotFoundException("Share token not found"));

        if (!Boolean.TRUE.equals(entity.getShareEnabled())) {
            throw new InvalidShareOperationException("This share link is disabled");
        }

        if (!Visibility.PUBLIC.equals(entity.getVisibility())) {
            throw new InvalidShareOperationException("Private certificates are not publicly accessible");
        }

        if (!CertificateStatus.VALID.equals(entity.getCertificateStatus())) {
            throw new InvalidShareOperationException("Only VALID certificates are publicly accessible");
        }

        if (Boolean.TRUE.equals(entity.getArchived())) {
            throw new InvalidShareOperationException("This certificate has been archived and is no longer public");
        }

        accessLogService.saveAccessLog(entity.getId(), ipAddress, userAgent);

        PublicCertificateResponseDto dto = new PublicCertificateResponseDto();
        dto.setMessage("Certificate is publicly accessible");
        dto.setCertificateId(entity.getCertificateId());
        dto.setCertificateTitle(entity.getCertificateTitle());
        dto.setCourseTitle(entity.getCourseTitle());
        dto.setIssueDate(entity.getIssueDate());
        dto.setCertificateStatus(entity.getCertificateStatus());
        dto.setLearnerName(entity.getLearnerName() != null ? entity.getLearnerName() : "Learner Verified");
        dto.setSkills(entity.getSkills());
        return dto;
    }

    @Override
    public void disableSharingByPortfolioCertificateId(Long portfolioCertificateId) {
        PortfolioCertificate entity = portfolioCertificateRepository.findById(portfolioCertificateId)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        entity.setShareEnabled(false);
        entity.setShareToken(null);
        portfolioCertificateRepository.save(entity);
    }

    private String generateUniqueShareToken() {
        String token;
        do {
            token = UUID.randomUUID().toString().replace("-", "");
        } while (portfolioCertificateRepository.findByShareToken(token).isPresent());
        return token;
    }
}
