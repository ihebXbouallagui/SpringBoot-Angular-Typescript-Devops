package tn.esprit.portfolio.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.portfolio.core.dto.*;
import tn.esprit.portfolio.core.entity.*;
import tn.esprit.portfolio.core.exception.ResourceNotFoundException;
import tn.esprit.portfolio.core.repository.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LearnerToolsServiceImpl implements LearnerToolsService {

    private final PortfolioPersonalNoteRepository noteRepository;
    private final PortfolioCertificateRatingRepository ratingRepository;
    private final PortfolioTodoRepository todoRepository;
    private final PortfolioCertificateRepository portfolioRepository;

    public LearnerToolsServiceImpl(PortfolioPersonalNoteRepository noteRepository,
                                   PortfolioCertificateRatingRepository ratingRepository,
                                   PortfolioTodoRepository todoRepository,
                                   PortfolioCertificateRepository portfolioRepository) {
        this.noteRepository = noteRepository;
        this.ratingRepository = ratingRepository;
        this.todoRepository = todoRepository;
        this.portfolioRepository = portfolioRepository;
    }

    private void verifyOwnership(Long learnerId, Long portfolioCertificateId) {
        PortfolioCertificate pc = portfolioRepository.findById(portfolioCertificateId)
                .orElseThrow(() -> new ResourceNotFoundException("PortfolioCertificate non trouvé"));
        if (!pc.getLearnerId().equals(learnerId)) {
            throw new IllegalArgumentException("Accès refusé. Cette certification n'appartient pas à l'apprenant.");
        }
    }

    // --- Personal Notes ---
    @Override
    public List<PersonalNoteDto> getNotes(Long learnerId, Long portfolioCertificateId) {
        verifyOwnership(learnerId, portfolioCertificateId);
        return noteRepository.findByLearnerIdAndPortfolioCertificateIdOrderByCreatedAtDesc(learnerId, portfolioCertificateId)
                .stream().map(this::mapToNoteDto).collect(Collectors.toList());
    }

    @Override
    public PersonalNoteDto addNote(Long learnerId, Long portfolioCertificateId, NoteCreateDto dto) {
        verifyOwnership(learnerId, portfolioCertificateId);
        PortfolioPersonalNote note = new PortfolioPersonalNote(learnerId, portfolioCertificateId, dto.getContent());
        return mapToNoteDto(noteRepository.save(note));
    }

    @Override
    public PersonalNoteDto updateNote(Long learnerId, Long noteId, NoteCreateDto dto) {
        PortfolioPersonalNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getLearnerId().equals(learnerId)) {
            throw new IllegalArgumentException("Accès refusé");
        }
        note.setContent(dto.getContent());
        return mapToNoteDto(noteRepository.save(note));
    }

    @Override
    public void deleteNote(Long learnerId, Long noteId) {
        PortfolioPersonalNote note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note introuvable"));
        if (!note.getLearnerId().equals(learnerId)) {
            throw new IllegalArgumentException("Accès refusé");
        }
        noteRepository.delete(note);
    }

    // --- Ratings ---
    @Override
    public CertificateRatingDto getRating(Long learnerId, Long portfolioCertificateId) {
        verifyOwnership(learnerId, portfolioCertificateId);
        return ratingRepository.findByLearnerIdAndPortfolioCertificateId(learnerId, portfolioCertificateId)
                .map(this::mapToRatingDto).orElse(null);
    }

    @Override
    public CertificateRatingDto saveOrUpdateRating(Long learnerId, Long portfolioCertificateId, RatingUpdateDto dto) {
        verifyOwnership(learnerId, portfolioCertificateId);
        
        PortfolioCertificate pc = portfolioRepository.findById(portfolioCertificateId)
                .orElseThrow(() -> new ResourceNotFoundException("PortfolioCertificate non trouvé"));

        PortfolioCertificateRating rating = ratingRepository.findByLearnerIdAndPortfolioCertificateId(learnerId, portfolioCertificateId)
                .orElse(new PortfolioCertificateRating(learnerId, pc, dto.getRatingValue()));
        
        rating.setRatingValue(dto.getRatingValue());
        rating.setReviewComment(dto.getReviewComment());
        rating.setRatingDate(java.time.LocalDateTime.now());
        
        return mapToRatingDto(ratingRepository.save(rating));
    }

    @Override
    public void deleteRating(Long learnerId, Long portfolioCertificateId) {
        verifyOwnership(learnerId, portfolioCertificateId);
        ratingRepository.findByLearnerIdAndPortfolioCertificateId(learnerId, portfolioCertificateId)
                .ifPresent(ratingRepository::delete);
    }

    // --- Todos ---
    @Override
    public List<TodoDto> getTodos(Long learnerId) {
        return todoRepository.findByLearnerIdOrderByCreatedAtDesc(learnerId)
                .stream().map(this::mapToTodoDto).collect(Collectors.toList());
    }

    @Override
    public TodoDto addTodo(Long learnerId, TodoCreateDto dto) {
        PortfolioTodo todo = new PortfolioTodo();
        todo.setLearnerId(learnerId);
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setPriority(dto.getPriority() != null ? dto.getPriority() : TodoPriority.MEDIUM);
        todo.setStatus(dto.getStatus() != null ? dto.getStatus() : TodoStatus.PENDING);
        todo.setDueDate(dto.getDueDate());
        return mapToTodoDto(todoRepository.save(todo));
    }

    @Override
    public TodoDto updateTodo(Long learnerId, Long todoId, TodoUpdateDto dto) {
        PortfolioTodo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo introuvable"));
        if (!todo.getLearnerId().equals(learnerId)) {
            throw new IllegalArgumentException("Accès refusé");
        }
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setPriority(dto.getPriority());
        todo.setStatus(dto.getStatus());
        todo.setDueDate(dto.getDueDate());
        return mapToTodoDto(todoRepository.save(todo));
    }

    @Override
    public void deleteTodo(Long learnerId, Long todoId) {
        PortfolioTodo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new ResourceNotFoundException("Todo introuvable"));
        if (!todo.getLearnerId().equals(learnerId)) {
            throw new IllegalArgumentException("Accès refusé");
        }
        todoRepository.delete(todo);
    }

    // --- Mappers ---
    private PersonalNoteDto mapToNoteDto(PortfolioPersonalNote entity) {
        PersonalNoteDto dto = new PersonalNoteDto();
        dto.setId(entity.getId());
        dto.setPortfolioCertificateId(entity.getPortfolioCertificateId());
        dto.setContent(entity.getContent());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private CertificateRatingDto mapToRatingDto(PortfolioCertificateRating entity) {
        CertificateRatingDto dto = new CertificateRatingDto();
        dto.setId(entity.getId());
        dto.setPortfolioCertificateId(entity.getPortfolioCertificate().getId());
        dto.setRatingValue(entity.getRatingValue());
        dto.setReviewComment(entity.getReviewComment());
        return dto;
    }

    private TodoDto mapToTodoDto(PortfolioTodo entity) {
        TodoDto dto = new TodoDto();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setStatus(entity.getStatus());
        dto.setPriority(entity.getPriority());
        dto.setDueDate(entity.getDueDate());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
