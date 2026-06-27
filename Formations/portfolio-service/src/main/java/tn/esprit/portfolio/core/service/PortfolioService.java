package tn.esprit.portfolio.core.service;

import tn.esprit.portfolio.core.dto.CertificateDetailsDto;
import tn.esprit.portfolio.core.dto.ManualPortfolioCreateDto;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.entity.Visibility;
import java.util.List;

public interface PortfolioService {

    List<PortfolioCertificateDto> getLearnerCertificates(Long learnerId);

    CertificateDetailsDto getCertificateDetails(Long id, Long learnerId);

    PortfolioCertificateDto updateVisibility(Long id, Long learnerId, Visibility visibility);

    PortfolioCertificateDto updateFeatured(Long id, Long learnerId, Boolean featured);

    PortfolioCertificateDto hideFromPortfolio(Long id, Long learnerId);

    PortfolioCertificateDto restoreToPortfolio(Long id, Long learnerId);
    
    PortfolioCertificateDto rateCertificate(Long id, Long learnerId, Integer rating, String comment);

    void validateLearnerOwnership(Long portfolioCertificateId, Long learnerId);

    // Admin methods
    List<PortfolioCertificateDto> getAllPortfolios();

    PortfolioCertificateDto getPortfolioById(Long id);

    PortfolioCertificateDto manualCreate(ManualPortfolioCreateDto dto);

    void deletePortfolioLogical(Long id);

    PortfolioCertificateDto adminRestoreToPortfolio(Long id);

    tn.esprit.portfolio.core.dto.PublicCertificateResponseDto getPublicCertificate(String shareToken);

    PortfolioCertificateDto adminUpdateMetadata(Long id, tn.esprit.portfolio.core.dto.AdminPortfolioUpdateDto dto);

    java.util.Map<String, Object> getAdminStats();

    void markAsPaid(Long id);
}
