package tn.esprit.portfolio.core.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.portfolio.core.dto.*;
import tn.esprit.portfolio.core.service.LearnerToolsService;

import java.util.List;

@RestController
@RequestMapping("/api/portfolio/learner/{learnerId}/tools")
public class LearnerToolsController {

    private final LearnerToolsService learnerToolsService;

    public LearnerToolsController(LearnerToolsService learnerToolsService) {
        this.learnerToolsService = learnerToolsService;
    }

    // --- Personal Notes ---
    @GetMapping("/notes/{portfolioId}")
    public ResponseEntity<List<PersonalNoteDto>> getNotes(@PathVariable Long learnerId, @PathVariable Long portfolioId) {
        return ResponseEntity.ok(learnerToolsService.getNotes(learnerId, portfolioId));
    }

    @PostMapping("/notes/{portfolioId}")
    public ResponseEntity<PersonalNoteDto> addNote(@PathVariable Long learnerId, 
                                                   @PathVariable Long portfolioId, 
                                                   @Valid @RequestBody NoteCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learnerToolsService.addNote(learnerId, portfolioId, dto));
    }

    @PutMapping("/notes/{noteId}")
    public ResponseEntity<PersonalNoteDto> updateNote(@PathVariable Long learnerId, 
                                                      @PathVariable Long noteId, 
                                                      @Valid @RequestBody NoteCreateDto dto) {
        return ResponseEntity.ok(learnerToolsService.updateNote(learnerId, noteId, dto));
    }

    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long learnerId, @PathVariable Long noteId) {
        learnerToolsService.deleteNote(learnerId, noteId);
        return ResponseEntity.noContent().build();
    }

    // --- Ratings ---
    @GetMapping("/ratings/{portfolioId}")
    public ResponseEntity<CertificateRatingDto> getRating(@PathVariable Long learnerId, @PathVariable Long portfolioId) {
        CertificateRatingDto rating = learnerToolsService.getRating(learnerId, portfolioId);
        return rating != null ? ResponseEntity.ok(rating) : ResponseEntity.noContent().build();
    }

    @PutMapping("/ratings/{portfolioId}")
    public ResponseEntity<CertificateRatingDto> saveOrUpdateRating(@PathVariable Long learnerId,
                                                                   @PathVariable Long portfolioId,
                                                                   @Valid @RequestBody RatingUpdateDto dto) {
        return ResponseEntity.ok(learnerToolsService.saveOrUpdateRating(learnerId, portfolioId, dto));
    }

    @DeleteMapping("/ratings/{portfolioId}")
    public ResponseEntity<Void> deleteRating(@PathVariable Long learnerId, @PathVariable Long portfolioId) {
        learnerToolsService.deleteRating(learnerId, portfolioId);
        return ResponseEntity.noContent().build();
    }

    // --- Todos ---
    @GetMapping("/todos")
    public ResponseEntity<List<TodoDto>> getTodos(@PathVariable Long learnerId) {
        return ResponseEntity.ok(learnerToolsService.getTodos(learnerId));
    }

    @PostMapping("/todos")
    public ResponseEntity<TodoDto> addTodo(@PathVariable Long learnerId, @Valid @RequestBody TodoCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(learnerToolsService.addTodo(learnerId, dto));
    }

    @PutMapping("/todos/{todoId}")
    public ResponseEntity<TodoDto> updateTodo(@PathVariable Long learnerId, 
                                              @PathVariable Long todoId, 
                                              @Valid @RequestBody TodoUpdateDto dto) {
        return ResponseEntity.ok(learnerToolsService.updateTodo(learnerId, todoId, dto));
    }

    @DeleteMapping("/todos/{todoId}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long learnerId, @PathVariable Long todoId) {
        learnerToolsService.deleteTodo(learnerId, todoId);
        return ResponseEntity.noContent().build();
    }
}
