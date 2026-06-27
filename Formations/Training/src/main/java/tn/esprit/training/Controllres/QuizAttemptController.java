package tn.esprit.training.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.training.DTO.QuizSubmissionDTO;
import tn.esprit.training.DTO.QuizResultDTO;
import tn.esprit.training.Services.QuizAttemptService;

@RestController
@RequestMapping("/api/quiz-attempts")
@RequiredArgsConstructor
public class QuizAttemptController {

    private final QuizAttemptService attemptService;

    @PostMapping("/submit")
    public ResponseEntity<QuizResultDTO> submitQuiz(@RequestBody QuizSubmissionDTO submission) {
        return ResponseEntity.ok(attemptService.submitQuiz(submission));
    }

    @GetMapping("/last/{userId}/{quizId}")
    public ResponseEntity<QuizResultDTO> getLastAttempt(
            @PathVariable Long userId,
            @PathVariable Long quizId) {
        QuizResultDTO result = attemptService.getLastAttempt(userId, quizId);
        return result != null ? ResponseEntity.ok(result) : ResponseEntity.notFound().build();
    }
}