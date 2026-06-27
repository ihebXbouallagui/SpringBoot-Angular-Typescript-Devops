package tn.esprit.training.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.training.DTO.QuizDTO;
import tn.esprit.training.DTO.QuestionDTO;
import tn.esprit.training.Services.QuizService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    // ============ CRUD QUIZ ============

    @PostMapping("/module/{moduleId}")
    public ResponseEntity<QuizDTO> createQuiz(
            @PathVariable Long moduleId,
            @Valid @RequestBody QuizDTO quizDTO) {
        return ResponseEntity.status(201).body(quizService.createQuiz(moduleId, quizDTO));
    }

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<QuizDTO>> getQuizzesByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(quizService.getQuizzesByModule(moduleId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizDTO> getQuizById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuizDTO> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizDTO quizDTO) {
        return ResponseEntity.ok(quizService.updateQuiz(id, quizDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/publish")
    public ResponseEntity<QuizDTO> publishQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.publishQuiz(id));
    }

    // ============ GESTION DES QUESTIONS ============

    @PostMapping("/{quizId}/questions")
    public ResponseEntity<QuestionDTO> addQuestion(
            @PathVariable Long quizId,
            @Valid @RequestBody QuestionDTO questionDTO) {
        return ResponseEntity.status(201).body(quizService.addQuestion(quizId, questionDTO));
    }

    @DeleteMapping("/questions/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long questionId) {
        quizService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }

    // ============ STATISTIQUES ============

    @GetMapping("/{id}/statistics")
    public ResponseEntity<?> getQuizStatistics(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizStatistics(id));
    }
}