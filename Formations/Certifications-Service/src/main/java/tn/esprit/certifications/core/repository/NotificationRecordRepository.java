package tn.esprit.certifications.core.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.certifications.core.entity.NotificationRecord;

import java.util.List;

public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    List<NotificationRecord> findByCertificationIdOrderBySentAtDesc(Long certificationId, Pageable pageable);

    List<NotificationRecord> findByRecipientEmailOrderBySentAtDesc(String recipientEmail, Pageable pageable);

    List<NotificationRecord> findAllByOrderBySentAtDesc(Pageable pageable);
}
