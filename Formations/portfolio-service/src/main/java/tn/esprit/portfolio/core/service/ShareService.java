package tn.esprit.portfolio.core.service;

import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.dto.ShareLinkResponseDto;

public interface ShareService {

    ShareLinkResponseDto generateShareLink(Long portfolioCertificateId, Long learnerId);

    void revokeShareLink(Long portfolioCertificateId, Long learnerId);

    PublicCertificateResponseDto getPublicCertificateByToken(String token, String ipAddress, String userAgent);

    void disableSharingByPortfolioCertificateId(Long portfolioCertificateId);
}
