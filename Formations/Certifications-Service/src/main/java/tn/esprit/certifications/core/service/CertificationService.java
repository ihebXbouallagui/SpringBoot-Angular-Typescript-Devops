package tn.esprit.certifications.core.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.certifications.core.dto.CertificationSummaryDto;
import tn.esprit.certifications.core.entity.Certification;

import java.util.List;

public interface CertificationService {

    Certification create(Certification certification);

    Certification update(Long id, Certification certification);

    void delete(Long id);

    Certification getById(Long id);

    List<Certification> getAll();

    /**
     * Find all certifications belonging to a specific owner (user) by email.
     */
    List<Certification> getByOwnerEmail(String ownerEmail);

    /**
     * Compute a global summary of certifications including total, active, expired
     * and expiring soon (within the next {@code expiringSoonInDays} days).
     */
    CertificationSummaryDto getSummary(int expiringSoonInDays);

    /**
     * Return all certifications that will expire within the next {@code days} days.
     */
    List<Certification> getExpiringSoon(int days);

    /**
     * Simple text search across name, description and version fields.
     */
    List<Certification> search(String query);

    /**
     * Pageable access to certifications with sorting support.
     */
    Page<Certification> getPage(Pageable pageable);

    /**
     * Find a certification by its public verification token.
     */
    Certification getByPublicToken(String publicToken);

    /**
     * Replay portfolio sync for all existing certifications (recovery tool).
     */
    int resyncAllToPortfolio();
}

