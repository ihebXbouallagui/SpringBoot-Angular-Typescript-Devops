package tn.esprit.certifications.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.exception.RenewalNotAllowedException;
import tn.esprit.certifications.core.repository.CertificationRepository;
import tn.esprit.certifications.core.repository.QuizAttemptRepository;

import java.time.LocalDate;

@Service
public class ExpirationAndRenewalServiceImpl implements ExpirationAndRenewalService {

    private final CertificationRepository certificationRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AuditService auditService;

    public ExpirationAndRenewalServiceImpl(CertificationRepository certificationRepository,
                                           QuizAttemptRepository quizAttemptRepository,
                                           AuditService auditService) {
        this.certificationRepository = certificationRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.auditService = auditService;
    }

    @Override
    public boolean isExpired(Long certificationId) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        if (certification.getExpiryDate() == null) {
            // If there is no expiry date yet, try to derive it from issueDate + validityDays
            if (certification.getIssueDate() != null && certification.getValidityDays() != null) {
                LocalDate derivedExpiry = certification.getIssueDate()
                        .plusDays(certification.getValidityDays());
                certification.setExpiryDate(derivedExpiry);
                certificationRepository.save(certification);
                return derivedExpiry.isBefore(LocalDate.now()) || derivedExpiry.isEqual(LocalDate.now());
            }
            // No expiry information available -> treat as not expired
            return false;
        }

        LocalDate today = LocalDate.now();
        return certification.getExpiryDate().isBefore(today) || certification.getExpiryDate().isEqual(today);
    }

    @Override
    public Certification renew(Long certificationId, String userEmail) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        // Renew button only when passed: if userEmail provided and quiz is required, check quiz attempt
        boolean requireQuiz = certification.getRequireQuizForRenewal() == null
                || Boolean.TRUE.equals(certification.getRequireQuizForRenewal());

        if (requireQuiz && userEmail != null && !userEmail.isBlank()) {
            boolean hasPassed = quizAttemptRepository.existsByUserEmailAndCertification_IdAndPassedTrue(userEmail, certificationId);
            if (!hasPassed) {
                throw new RenewalNotAllowedException("Vous devez réussir le quiz de cette certification avant de pouvoir la renouveler.");
            }
        }

        LocalDate now = LocalDate.now();
        certification.setIssueDate(now);

        if (certification.getValidityDays() != null) {
            certification.setExpiryDate(now.plusDays(certification.getValidityDays()));
        }

        // Versioning: each renewal = new document version
        int newVersion = (certification.getDocumentVersion() == null ? 1 : certification.getDocumentVersion() + 1);
        certification.setDocumentVersion(newVersion);

        Certification saved = certificationRepository.save(certification);
        auditService.logRenew(saved, userEmail != null ? userEmail : "system");
        return saved;
    }

    @Override
    public boolean canRenew(Long certificationId, String userEmail) {
        if (userEmail == null || userEmail.isBlank()) return true; // Back-office can renew without email
        return quizAttemptRepository.existsByUserEmailAndCertification_IdAndPassedTrue(userEmail, certificationId);
    }
}

