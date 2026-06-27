package tn.esprit.portfolio.core.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.StatusSyncDto;
import tn.esprit.portfolio.core.dto.SyncCertificateDto;
import tn.esprit.portfolio.core.service.SyncService;

import java.util.List;

@RestController
@RequestMapping("/api/internal/portfolio")
public class InternalPortfolioController {

    private final SyncService syncService;
    private final tn.esprit.portfolio.core.service.PortfolioService portfolioService;

    public InternalPortfolioController(SyncService syncService, tn.esprit.portfolio.core.service.PortfolioService portfolioService) {
        this.syncService = syncService;
        this.portfolioService = portfolioService;
    }

    @PostMapping("/sync-certificate")
    public ResponseEntity<PortfolioCertificateDto> synchronizeIssuedCertificate(@Valid @RequestBody SyncCertificateDto dto) {
        return ResponseEntity.ok(syncService.synchronizeIssuedCertificate(dto));
    }

    @PutMapping("/certificates/{certificateId}/status")
    public ResponseEntity<List<PortfolioCertificateDto>> synchronizeCertificateStatus(
            @PathVariable("certificateId") Long certificateId,
            @Valid @RequestBody StatusSyncDto dto) {
        return ResponseEntity.ok(syncService.synchronizeCertificateStatus(certificateId, dto));
    }

    @PutMapping("/entries/{id}/mark-paid")
    public ResponseEntity<Void> markAsPaid(@PathVariable("id") Long id) {
        portfolioService.markAsPaid(id);
        return ResponseEntity.noContent().build();
    }
}
