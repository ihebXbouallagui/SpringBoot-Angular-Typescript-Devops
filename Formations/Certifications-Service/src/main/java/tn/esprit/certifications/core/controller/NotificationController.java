package tn.esprit.certifications.core.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.certifications.core.entity.NotificationRecord;
import tn.esprit.certifications.core.repository.NotificationRecordRepository;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRecordRepository notificationRecordRepository;

    public NotificationController(NotificationRecordRepository notificationRecordRepository) {
        this.notificationRecordRepository = notificationRecordRepository;
    }

    /**
     * Get all notifications for a user by email.
     */
    @GetMapping
    public ResponseEntity<List<NotificationRecord>> getByEmail(
            @RequestParam("email") String email,
            @RequestParam(defaultValue = "50") int limit) {
        List<NotificationRecord> list = notificationRecordRepository.findByRecipientEmailOrderBySentAtDesc(
                email, PageRequest.of(0, Math.min(limit, 100)));
        return ResponseEntity.ok(list);
    }

    /**
     * Admin: Get all notifications (most recent first).
     */
    @GetMapping("/all")
    public ResponseEntity<List<NotificationRecord>> getAll(
            @RequestParam(defaultValue = "100") int limit) {
        List<NotificationRecord> list = notificationRecordRepository.findAllByOrderBySentAtDesc(
                PageRequest.of(0, Math.min(limit, 200)));
        return ResponseEntity.ok(list);
    }
}
