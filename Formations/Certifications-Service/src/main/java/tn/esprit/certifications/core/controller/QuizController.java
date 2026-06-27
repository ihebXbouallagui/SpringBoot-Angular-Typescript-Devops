package tn.esprit.certifications.core.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.certifications.core.dto.QuizAnswerDto;
import tn.esprit.certifications.core.dto.QuizResultDto;
import tn.esprit.certifications.core.entity.QuizAttempt;
import tn.esprit.certifications.core.entity.QuizQuestion;
import tn.esprit.certifications.core.service.QuizService;

import java.util.List;

@RestController
@RequestMapping("/api/certifications/{certificationId}/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    /**
     * List all quiz questions for a given certification.
     */
    @GetMapping("/questions")
    public ResponseEntity<List<QuizQuestion>> getQuestions(@PathVariable Long certificationId) {
        return ResponseEntity.ok(quizService.getQuestionsByCertification(certificationId));
    }

    /**
     * Create a new quiz question for a certification.
     */
    @PostMapping("/questions")
    public ResponseEntity<QuizQuestion> createQuestion(@PathVariable Long certificationId,
                                                       @RequestBody QuizQuestion question) {
        return ResponseEntity.ok(quizService.createQuestion(certificationId, question));
    }

    /**
     * Update an existing quiz question.
     */
    @PutMapping("/questions/{questionId}")
    public ResponseEntity<QuizQuestion> updateQuestion(@PathVariable Long certificationId,
                                                       @PathVariable Long questionId,
                                                       @RequestBody QuizQuestion question) {
        // certificationId is not used directly here but kept in the path for clarity / consistency.
        return ResponseEntity.ok(quizService.updateQuestion(questionId, question));
    }

    /**
     * Delete a quiz question.
     */
    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long certificationId,
                                               @PathVariable Long questionId) {
        quizService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Submit answers for a quiz and get the score + pass/fail result.
     * The quiz is successful when the score is at least 80%.
     */
    @PostMapping("/submit")
    public ResponseEntity<QuizResultDto> submitQuiz(@PathVariable Long certificationId,
                                                    @RequestParam(value = "email", required = false) String userEmail,
                                                    @RequestBody List<QuizAnswerDto> answers) {
        return ResponseEntity.ok(quizService.evaluateQuiz(certificationId, answers, userEmail));
    }

    /**
     * List all quiz attempts for a specific certification and user.
     */
    @GetMapping("/attempts")
    public ResponseEntity<List<QuizAttempt>> getAttemptsForUserAndCertification(@PathVariable Long certificationId,
                                                                                @RequestParam("email") String email) {
        return ResponseEntity.ok(quizService.getAttemptsForUserAndCertification(email, certificationId));
    }

    /**
     * List all quiz attempts for a certification (admin). Limit defaults to 100.
     */
    @GetMapping("/attempts/all")
    public ResponseEntity<List<QuizAttempt>> getAttemptsForCertification(@PathVariable Long certificationId,
                                                                         @RequestParam(value = "limit", defaultValue = "100") int limit) {
        return ResponseEntity.ok(quizService.getAttemptsForCertification(certificationId, limit));
    }
}

