package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.training.Entities.*;
import tn.esprit.training.DTO.*;
import tn.esprit.training.Repositories.*;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final ModuleRepository moduleRepository;

    // ============ CRUD QUIZ ============

    @Transactional
    public QuizDTO createQuiz(Long moduleId, QuizDTO quizDTO) {
        TrainingModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module non trouvé"));

        Quiz quiz = Quiz.builder()
                .title(quizDTO.getTitle())
                .description(quizDTO.getDescription())
                .passingScore(quizDTO.getPassingScore())
                .timeLimit(quizDTO.getTimeLimit())
                .maxAttempts(quizDTO.getMaxAttempts() != null ? quizDTO.getMaxAttempts() : 3)
                .isPublished(false)
                .module(module)
                .build();

        quiz = quizRepository.save(quiz);
        return mapToDTO(quiz);
    }

    public List<QuizDTO> getQuizzesByModule(Long moduleId) {
        return quizRepository.findByModuleId(moduleId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public QuizDTO getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));
        return mapToDTO(quiz);
    }

    @Transactional
    public QuizDTO updateQuiz(Long id, QuizDTO quizDTO) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));

        quiz.setTitle(quizDTO.getTitle());
        quiz.setDescription(quizDTO.getDescription());
        quiz.setPassingScore(quizDTO.getPassingScore());
        quiz.setTimeLimit(quizDTO.getTimeLimit());
        quiz.setMaxAttempts(quizDTO.getMaxAttempts());

        quiz = quizRepository.save(quiz);
        return mapToDTO(quiz);
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));
        quizRepository.delete(quiz);
    }

    @Transactional
    public QuizDTO publishQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));
        quiz.setIsPublished(true);
        quiz = quizRepository.save(quiz);
        return mapToDTO(quiz);
    }

    // ============ GESTION DES QUESTIONS ============

    @Transactional
    public QuestionDTO addQuestion(Long quizId, QuestionDTO questionDTO) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));

        Question question = Question.builder()
                .text(questionDTO.getText())
                .type(questionDTO.getType())
                .points(questionDTO.getPoints() != null ? questionDTO.getPoints() : 1)
                .explanation(questionDTO.getExplanation())
                .orderIndex(questionDTO.getOrderIndex())
                .quiz(quiz)
                .build();

        // Ajouter les choix
        if (questionDTO.getChoices() != null) {
            for (ChoiceDTO choiceDTO : questionDTO.getChoices()) {
                Choice choice = Choice.builder()
                        .text(choiceDTO.getText())
                        .isCorrect(choiceDTO.getIsCorrect())
                        .question(question)
                        .build();
                question.addChoice(choice);
            }
        }

        question = questionRepository.save(question);
        return mapToQuestionDTO(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question non trouvée"));
        questionRepository.delete(question);
    }

    // ============ STATISTIQUES SIMPLIFIÉES ============

    public java.util.Map<String, Object> getQuizStatistics(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz non trouvé"));

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("quizId", quiz.getId());
        stats.put("quizTitle", quiz.getTitle());
        stats.put("totalAttempts", quiz.getAttempts().size());

        if (!quiz.getAttempts().isEmpty()) {
            double avgScore = quiz.getAttempts().stream()
                    .mapToInt(QuizAttempt::getScore)
                    .average()
                    .orElse(0.0);
            stats.put("averageScore", Math.round(avgScore * 100.0) / 100.0);

            long passed = quiz.getAttempts().stream()
                    .filter(QuizAttempt::getPassed)
                    .count();
            stats.put("successRate", Math.round((passed * 100.0 / quiz.getAttempts().size()) * 100.0) / 100.0);
            stats.put("passedCount", passed);
        } else {
            stats.put("averageScore", 0);
            stats.put("successRate", 0);
            stats.put("passedCount", 0);
        }

        stats.put("totalQuestions", quiz.getQuestions().size());

        return stats;
    }

    // ============ MAPPERS ============

    private QuizDTO mapToDTO(Quiz quiz) {
        QuizDTO dto = new QuizDTO();
        dto.setId(quiz.getId());
        dto.setTitle(quiz.getTitle());
        dto.setDescription(quiz.getDescription());
        dto.setPassingScore(quiz.getPassingScore());
        dto.setTimeLimit(quiz.getTimeLimit());
        dto.setMaxAttempts(quiz.getMaxAttempts());
        dto.setIsPublished(quiz.getIsPublished());
        dto.setModuleId(quiz.getModule().getId());
        dto.setModuleTitle(quiz.getModule().getTitle());

        if (quiz.getQuestions() != null) {
            dto.setQuestions(quiz.getQuestions().stream()
                    .map(this::mapToQuestionDTO)
                    .collect(Collectors.toList()));
            dto.setTotalQuestions(quiz.getQuestions().size());
            dto.setTotalPoints(quiz.getQuestions().stream()
                    .mapToInt(Question::getPoints)
                    .sum());
        }

        return dto;
    }

    private QuestionDTO mapToQuestionDTO(Question question) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setText(question.getText());
        dto.setType(question.getType());
        dto.setPoints(question.getPoints());
        dto.setExplanation(question.getExplanation());
        dto.setOrderIndex(question.getOrderIndex());

        if (question.getChoices() != null) {
            dto.setChoices(question.getChoices().stream()
                    .map(this::mapToChoiceDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private ChoiceDTO mapToChoiceDTO(Choice choice) {
        ChoiceDTO dto = new ChoiceDTO();
        dto.setId(choice.getId());
        dto.setText(choice.getText());
        dto.setIsCorrect(choice.getIsCorrect());
        return dto;
    }
}