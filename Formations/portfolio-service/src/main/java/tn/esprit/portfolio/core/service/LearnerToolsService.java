package tn.esprit.portfolio.core.service;

import tn.esprit.portfolio.core.dto.*;
import java.util.List;

public interface LearnerToolsService {

    // --- Personal Notes ---
    List<PersonalNoteDto> getNotes(Long learnerId, Long portfolioCertificateId);
    PersonalNoteDto addNote(Long learnerId, Long portfolioCertificateId, NoteCreateDto dto);
    PersonalNoteDto updateNote(Long learnerId, Long noteId, NoteCreateDto dto);
    void deleteNote(Long learnerId, Long noteId);

    // --- Certificate Rating ---
    CertificateRatingDto getRating(Long learnerId, Long portfolioCertificateId);
    CertificateRatingDto saveOrUpdateRating(Long learnerId, Long portfolioCertificateId, RatingUpdateDto dto);
    void deleteRating(Long learnerId, Long portfolioCertificateId);

    // --- Learner Todos ---
    List<TodoDto> getTodos(Long learnerId);
    TodoDto addTodo(Long learnerId, TodoCreateDto dto);
    TodoDto updateTodo(Long learnerId, Long todoId, TodoUpdateDto dto);
    void deleteTodo(Long learnerId, Long todoId);
}
