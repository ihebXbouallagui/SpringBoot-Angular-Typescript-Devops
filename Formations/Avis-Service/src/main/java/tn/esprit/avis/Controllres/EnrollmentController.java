package tn.esprit.avis.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.avis.Repositories.EnrollmentRepository;

@RestController
@RequestMapping("/api/public/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentRepository enrollmentRepository;

    @GetMapping("/check")
    public boolean isEnrolled(@RequestParam String email, @RequestParam Long formationId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return enrollmentRepository.existsByEmailIgnoreCaseAndFormationIdAndStatus(
                email.trim(),
                formationId,
                "COMPLETED"
        );
    }
}
