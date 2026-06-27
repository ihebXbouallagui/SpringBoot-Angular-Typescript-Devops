package tn.esprit.certifications.core.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.certifications.core.dto.CertificationSummaryDto;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.entity.CertificationAuditLog;
import tn.esprit.certifications.core.entity.NotificationRecord;
import tn.esprit.certifications.core.service.AuditService;
import tn.esprit.certifications.core.service.CertificationService;
import tn.esprit.certifications.core.service.DocumentGenerationService;
import tn.esprit.certifications.core.service.ExpirationAndRenewalService;
import tn.esprit.certifications.core.service.NotificationService;

import jakarta.validation.Valid;

import tn.esprit.certifications.core.repository.NotificationRecordRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.data.domain.PageRequest;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    private final CertificationService certificationService;
    private final DocumentGenerationService documentGenerationService;
    private final ExpirationAndRenewalService expirationAndRenewalService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final NotificationRecordRepository notificationRecordRepository;

    public CertificationController(CertificationService certificationService,
                                   DocumentGenerationService documentGenerationService,
                                   ExpirationAndRenewalService expirationAndRenewalService,
                                   NotificationService notificationService,
                                   AuditService auditService,
                                   NotificationRecordRepository notificationRecordRepository) {
        this.certificationService = certificationService;
        this.documentGenerationService = documentGenerationService;
        this.expirationAndRenewalService = expirationAndRenewalService;
        this.notificationService = notificationService;
        this.auditService = auditService;
        this.notificationRecordRepository = notificationRecordRepository;
    }

    @PostMapping
    public ResponseEntity<Certification> create(@Valid @RequestBody Certification certification) {
        return ResponseEntity.ok(certificationService.create(certification));
    }

    @GetMapping
    public ResponseEntity<List<Certification>> getAll() {
        return ResponseEntity.ok(certificationService.getAll());
    }

    /**
     * Pageable endpoint to list certifications with sorting.
     * Example: /api/certifications/page?page=0&size=10&sort=name,asc
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Certification>> getPage(Pageable pageable) {
        return ResponseEntity.ok(certificationService.getPage(pageable));
    }

    /**
     * Get all certifications that belong to a given owner (user) identified by email.
     * This can be used at system level to show "my certifications" for each user.
     */
    @GetMapping("/by-owner")
    public ResponseEntity<List<Certification>> getByOwnerEmail(@RequestParam("email") String email) {
        return ResponseEntity.ok(certificationService.getByOwnerEmail(email));
    }

    /**
     * Global statistics about certifications: total, active, expired, expiring soon.
     */
    @GetMapping("/summary")
    public ResponseEntity<CertificationSummaryDto> getSummary(
            @RequestParam(name = "days", defaultValue = "30") int days) {
        return ResponseEntity.ok(certificationService.getSummary(days));
    }

    /**
     * List all certifications that are expiring soon (within the given number of days).
     */
    @GetMapping("/expiring-soon")
    public ResponseEntity<List<Certification>> getExpiringSoon(
            @RequestParam(name = "days", defaultValue = "30") int days) {
        return ResponseEntity.ok(certificationService.getExpiringSoon(days));
    }

    /**
     * Simple search endpoint over name, description and version.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Certification>> search(@RequestParam("q") String query) {
        return ResponseEntity.ok(certificationService.search(query));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Certification> getById(@PathVariable Long id) {
        return ResponseEntity.ok(certificationService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Certification> update(@PathVariable Long id,
                                                @Valid @RequestBody Certification certification) {
        return ResponseEntity.ok(certificationService.update(id, certification));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        certificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Generate an official PDF document for the given certification.
     */
    @GetMapping("/{id}/document")
    public ResponseEntity<byte[]> generateDocument(@PathVariable Long id) {
        byte[] bytes = documentGenerationService.generateCertificationPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "certification-" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(bytes);
    }

    /**
     * Check if a certification is expired.
     */
    @GetMapping("/{id}/expired")
    public ResponseEntity<Boolean> isExpired(@PathVariable Long id) {
        return ResponseEntity.ok(expirationAndRenewalService.isExpired(id));
    }

    /**
     * Public, unauthenticated endpoint to verify a certification by its public token.
     * This is intended to be used by QR code / public links.
     */
    @GetMapping("/public/{token}")
    public ResponseEntity<Certification> verifyPublic(@PathVariable("token") String token) {
        return ResponseEntity.ok(certificationService.getByPublicToken(token));
    }

    /**
     * Renew a certification by updating its issue and expiry dates.
     * If email is provided, renewal requires the user to have passed the quiz.
     */
    @PostMapping("/{id}/renew")
    public ResponseEntity<Certification> renew(@PathVariable Long id,
                                               @RequestParam(value = "email", required = false) String userEmail) {
        return ResponseEntity.ok(expirationAndRenewalService.renew(id, userEmail));
    }

    /**
     * Trigger an expiration notification for the certification and return the message.
     */
    @PostMapping("/{id}/notify-expiration")
    public ResponseEntity<String> notifyExpiration(@PathVariable Long id) {
        String message = notificationService.sendExpirationNotification(id);
        return ResponseEntity.ok(message);
    }

    /**
     * Get audit log (historique modifications) for a certification.
     */
    @GetMapping("/{id}/audit")
    public ResponseEntity<List<CertificationAuditLog>> getAuditLog(
            @PathVariable Long id,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(auditService.getAuditLogForCertification(id, Math.min(limit, 100)));
    }

    /**
     * Get notifications sent for a certification.
     */
    @GetMapping("/{id}/notifications")
    public ResponseEntity<List<NotificationRecord>> getNotifications(
            @PathVariable Long id,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(notificationRecordRepository.findByCertificationIdOrderBySentAtDesc(
                id, PageRequest.of(0, Math.min(limit, 100))));
    }

    /**
     * Check if user can renew (has passed the quiz). Used by frontend to enable/disable Renew button.
     */
    @GetMapping("/{id}/can-renew")
    public ResponseEntity<Boolean> canRenew(@PathVariable Long id, @RequestParam("email") String email) {
        return ResponseEntity.ok(expirationAndRenewalService.canRenew(id, email));
    }

    /**
     * Recovery endpoint: replay portfolio sync for all existing certifications.
     */
    @PostMapping("/internal/portfolio-resync")
    public ResponseEntity<String> replayPortfolioSync() {
        int synced = certificationService.resyncAllToPortfolio();
        return ResponseEntity.ok("Portfolio resync replay completed for " + synced + " certifications.");
    }
}

