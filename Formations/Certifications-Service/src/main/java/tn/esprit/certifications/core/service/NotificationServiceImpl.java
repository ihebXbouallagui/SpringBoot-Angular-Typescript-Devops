package tn.esprit.certifications.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.entity.NotificationRecord;
import tn.esprit.certifications.core.repository.CertificationRepository;
import tn.esprit.certifications.core.repository.NotificationRecordRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final CertificationRepository certificationRepository;
    private final NotificationRecordRepository notificationRecordRepository;

    public NotificationServiceImpl(CertificationRepository certificationRepository,
                                   NotificationRecordRepository notificationRecordRepository) {
        this.certificationRepository = certificationRepository;
        this.notificationRecordRepository = notificationRecordRepository;
    }

    @Override
    public String sendExpirationNotification(Long certificationId) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        LocalDate today = LocalDate.now();
        LocalDate expiryDate = certification.getExpiryDate();

        String owner = certification.getOwnerEmail() != null
                ? certification.getOwnerEmail()
                : "owner";

        String message;
        long daysUntilExpiry = expiryDate != null ? ChronoUnit.DAYS.between(today, expiryDate) : 0;

        if (expiryDate == null) {
            message = String.format(
                    "Certification '%s' (ID: %d) has no expiry date defined.",
                    certification.getName(),
                    certification.getId()
            );
        } else {

            if (daysUntilExpiry < 0) {
                message = String.format(
                        "Certification '%s' (ID: %d) for %s has expired %d days ago (on %s).",
                        certification.getName(),
                        certification.getId(),
                        owner,
                        Math.abs(daysUntilExpiry),
                        expiryDate
                );
            } else if (daysUntilExpiry == 0) {
                message = String.format(
                        "Certification '%s' (ID: %d) for %s expires today (%s).",
                        certification.getName(),
                        certification.getId(),
                        owner,
                        expiryDate
                );
            } else {
                message = String.format(
                        "Certification '%s' (ID: %d) for %s will expire in %d day(s) on %s.",
                        certification.getName(),
                        certification.getId(),
                        owner,
                        daysUntilExpiry,
                        expiryDate
                );
            }
        }

        logger.info(message);

        // Persist notification record (notify button works on notifications)
        NotificationRecord record = new NotificationRecord();
        record.setCertificationId(certificationId);
        record.setMessage(message);
        record.setRecipientEmail(certification.getOwnerEmail());
        record.setSentAt(LocalDateTime.now());
        record.setType(daysUntilExpiry < 0 ? "EXPIRED" : "EXPIRATION_REMINDER");
        notificationRecordRepository.save(record);

        return message;
    }
}

