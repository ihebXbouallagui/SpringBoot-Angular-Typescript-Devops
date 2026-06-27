package tn.esprit.certifications.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.certifications.core.entity.QuizAttempt;
import tn.esprit.certifications.core.service.QuizService;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
public class QuizHistoryController {

    private final QuizService quizService;

    public QuizHistoryController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * Get all quiz attempts for a given user (across all certifications), ordered from newest to oldest.
     */
    @GetMapping("/history")
    public ResponseEntity<List<QuizAttempt>> getHistoryForUser(@RequestParam("email") String email) {
        return ResponseEntity.ok(quizService.getAttemptsForUser(email));
    }

    /**
     * Get all quiz attempts (admin), ordered from newest to oldest. Limit defaults to 200.
     */
    @GetMapping("/history/all")
    public ResponseEntity<List<QuizAttempt>> getAllHistory(
            @RequestParam(value = "limit", defaultValue = "200") int limit) {
        return ResponseEntity.ok(quizService.getAllAttemptsOrderByDateDesc(limit));
    }
}

