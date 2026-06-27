package tn.esprit.certifications.core.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tn.esprit.certifications.core.dto.PortfolioStatusSyncDto;
import tn.esprit.certifications.core.dto.PortfolioSyncCertificateDto;

@FeignClient(name = "portfolio-service")
public interface PortfolioFeignClient {

    @PostMapping("/api/internal/portfolio/sync-certificate")
    void syncIssuedCertificate(@RequestBody PortfolioSyncCertificateDto dto);

    @PutMapping("/api/internal/portfolio/certificates/{certificateId}/status")
    void syncCertificateStatus(@PathVariable("certificateId") Long certificateId, @RequestBody PortfolioStatusSyncDto dto);
}
