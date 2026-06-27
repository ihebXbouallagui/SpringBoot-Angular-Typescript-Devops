package tn.esprit.portfolio.core.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.portfolio.core.dto.CertificateDetailsDto;
import tn.esprit.portfolio.core.dto.FeatureUpdateDto;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.ShareLinkResponseDto;
import tn.esprit.portfolio.core.dto.VisibilityUpdateDto;
import tn.esprit.portfolio.core.service.PortfolioService;
import tn.esprit.portfolio.core.service.ShareService;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio")
public class PortfolioController {

    private final PortfolioService portfolioService;
    private final ShareService shareService;

    public PortfolioController(PortfolioService portfolioService, ShareService shareService) {
        this.portfolioService = portfolioService;
        this.shareService = shareService;
    }

    @GetMapping("/{learnerId}/certificates")
    public ResponseEntity<List<PortfolioCertificateDto>> getLearnerCertificates(@PathVariable Long learnerId) {
        return ResponseEntity.ok(portfolioService.getLearnerCertificates(learnerId));
    }

    @GetMapping("/certificates/{id}")
    public ResponseEntity<CertificateDetailsDto> getCertificateDetails(@PathVariable Long id,
                                                                       @RequestParam("learnerId") Long learnerId) {
        return ResponseEntity.ok(portfolioService.getCertificateDetails(id, learnerId));
    }

    @PutMapping("/certificates/{id}/visibility")
    public ResponseEntity<PortfolioCertificateDto> updateVisibility(@PathVariable Long id,
                                                                    @RequestParam("learnerId") Long learnerId,
                                                                    @Valid @RequestBody VisibilityUpdateDto dto) {
        return ResponseEntity.ok(portfolioService.updateVisibility(id, learnerId, dto.getVisibility()));
    }

    @PostMapping("/certificates/{id}/share")
    public ResponseEntity<ShareLinkResponseDto> generateShareLink(@PathVariable Long id,
                                                                   @RequestParam("learnerId") Long learnerId) {
        return ResponseEntity.ok(shareService.generateShareLink(id, learnerId));
    }

    @DeleteMapping("/certificates/{id}/share")
    public ResponseEntity<Void> revokeShareLink(@PathVariable Long id,
                                                @RequestParam("learnerId") Long learnerId) {
        shareService.revokeShareLink(id, learnerId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/certificates/{id}/featured")
    public ResponseEntity<PortfolioCertificateDto> updateFeatured(@PathVariable Long id,
                                                                  @RequestParam("learnerId") Long learnerId,
                                                                  @Valid @RequestBody FeatureUpdateDto dto) {
        return ResponseEntity.ok(portfolioService.updateFeatured(id, learnerId, dto.getFeatured()));
    }

    @DeleteMapping("/certificates/{id}")
    public ResponseEntity<PortfolioCertificateDto> hideFromPortfolio(@PathVariable Long id,
                                                                     @RequestParam("learnerId") Long learnerId) {
        return ResponseEntity.ok(portfolioService.hideFromPortfolio(id, learnerId));
    }

    @PutMapping("/certificates/{id}/restore")
    public ResponseEntity<PortfolioCertificateDto> restoreToPortfolio(@PathVariable Long id,
                                                                      @RequestParam("learnerId") Long learnerId) {
        return ResponseEntity.ok(portfolioService.restoreToPortfolio(id, learnerId));
    }

    @PostMapping("/certificates/{id}/rate")
    public ResponseEntity<PortfolioCertificateDto> rateCertificate(@PathVariable Long id,
                                                                   @RequestParam("learnerId") Long learnerId,
                                                                   @RequestParam("rating") Integer rating,
                                                                   @RequestParam(value = "comment", required = false) String comment) {
        return ResponseEntity.ok(portfolioService.rateCertificate(id, learnerId, rating, comment));
    }
}
