package tn.esprit.portfolio.core.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.portfolio.core.dto.AdminPortfolioUpdateDto;
import tn.esprit.portfolio.core.dto.ManualPortfolioCreateDto;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.service.PortfolioService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/portfolio")
public class AdminPortfolioController {

    private final PortfolioService portfolioService;

    public AdminPortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping
    public ResponseEntity<List<PortfolioCertificateDto>> getAllPortfolios() {
        return ResponseEntity.ok(portfolioService.getAllPortfolios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PortfolioCertificateDto> getPortfolioById(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.getPortfolioById(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        return ResponseEntity.ok(portfolioService.getAdminStats());
    }

    @PostMapping("/manual-create")
    public ResponseEntity<PortfolioCertificateDto> manualCreate(@Valid @RequestBody ManualPortfolioCreateDto dto) {
        return ResponseEntity.ok(portfolioService.manualCreate(dto));
    }

    @PutMapping("/{id}/archive")
    public ResponseEntity<Void> archivePortfolio(@PathVariable Long id) {
        portfolioService.deletePortfolioLogical(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<PortfolioCertificateDto> restorePortfolio(@PathVariable Long id) {
        return ResponseEntity.ok(portfolioService.adminRestoreToPortfolio(id));
    }

    @PutMapping("/{id}/metadata")
    public ResponseEntity<PortfolioCertificateDto> updateMetadata(@PathVariable Long id, @Valid @RequestBody AdminPortfolioUpdateDto dto) {
        return ResponseEntity.ok(portfolioService.adminUpdateMetadata(id, dto));
    }
}
