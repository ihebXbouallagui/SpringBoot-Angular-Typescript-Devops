package tn.esprit.certifications.core.service;

import tn.esprit.certifications.core.dto.PortfolioStatusSyncDto;
import tn.esprit.certifications.core.dto.PortfolioSyncCertificateDto;

public interface PortfolioIntegrationService {

    void syncIssuedCertificate(PortfolioSyncCertificateDto dto);

    void syncCertificateStatus(Long certificateId, PortfolioStatusSyncDto dto);
}
