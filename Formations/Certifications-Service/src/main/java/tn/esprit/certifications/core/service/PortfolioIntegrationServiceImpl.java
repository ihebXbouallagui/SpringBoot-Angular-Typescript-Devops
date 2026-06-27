package tn.esprit.certifications.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.dto.PortfolioStatusSyncDto;
import tn.esprit.certifications.core.dto.PortfolioSyncCertificateDto;

@Service
public class PortfolioIntegrationServiceImpl implements PortfolioIntegrationService {

    private final tn.esprit.certifications.core.client.PortfolioFeignClient portfolioFeignClient;

    public PortfolioIntegrationServiceImpl(tn.esprit.certifications.core.client.PortfolioFeignClient portfolioFeignClient) {
        this.portfolioFeignClient = portfolioFeignClient;
    }

    @Override
    public void syncIssuedCertificate(PortfolioSyncCertificateDto dto) {
        portfolioFeignClient.syncIssuedCertificate(dto);
    }

    @Override
    public void syncCertificateStatus(Long certificateId, PortfolioStatusSyncDto dto) {
        portfolioFeignClient.syncCertificateStatus(certificateId, dto);
    }
}
