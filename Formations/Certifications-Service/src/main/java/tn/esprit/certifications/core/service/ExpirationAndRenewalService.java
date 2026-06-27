package tn.esprit.certifications.core.service;

import tn.esprit.certifications.core.entity.Certification;

/**
 * Service that handles expiration checks and renewal operations for certifications.
 */
public interface ExpirationAndRenewalService {

    /**
     * Check if a certification is expired based on its expiry date.
     *
     * @param certificationId the id of the certification
     * @return true if expired, false otherwise
     */
    boolean isExpired(Long certificationId);

    /**
     * Renew a certification by updating its issue and expiry dates.
     * If userEmail is provided, renewal is allowed only if the user has passed the quiz for this certification.
     *
     * @param certificationId the id of the certification
     * @param userEmail optional; if provided, renewal requires a passed quiz attempt
     * @return the updated certification
     */
    Certification renew(Long certificationId, String userEmail);

    /**
     * Check if the user can renew (has passed the quiz for this certification).
     */
    boolean canRenew(Long certificationId, String userEmail);
}

