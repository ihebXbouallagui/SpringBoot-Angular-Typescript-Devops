package tn.esprit.certifications.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.certifications.core.dto.QuizAnswerDto;
import tn.esprit.certifications.core.dto.QuizResultDto;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.entity.QuizAttempt;
import tn.esprit.certifications.core.entity.QuizQuestion;
import tn.esprit.certifications.core.repository.CertificationRepository;
import tn.esprit.certifications.core.repository.QuizAttemptRepository;
import tn.esprit.certifications.core.repository.QuizQuestionRepository;

import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class QuizServiceImpl implements QuizService {

    private static final double DEFAULT_PASS_THRESHOLD_PERCENT = 80.0;
    private static final int MAX_QUESTIONS_PER_ATTEMPT = 5;

    private final QuizQuestionRepository quizQuestionRepository;
    private final CertificationRepository certificationRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final DocumentGenerationService documentGenerationService;

    public QuizServiceImpl(QuizQuestionRepository quizQuestionRepository,
                           CertificationRepository certificationRepository,
                           QuizAttemptRepository quizAttemptRepository,
                           DocumentGenerationService documentGenerationService) {
        this.quizQuestionRepository = quizQuestionRepository;
        this.certificationRepository = certificationRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.documentGenerationService = documentGenerationService;
    }

    @Override
    public List<QuizQuestion> getQuestionsByCertification(Long certificationId) {
        return quizQuestionRepository.findByCertificationId(certificationId);
    }

    @Override
    public QuizQuestion createQuestion(Long certificationId, QuizQuestion question) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));
        question.setCertification(certification);
        normalizeCorrectOption(question);
        return quizQuestionRepository.save(question);
    }

    @Override
    public QuizQuestion updateQuestion(Long questionId, QuizQuestion question) {
        QuizQuestion existing = quizQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Quiz question not found"));

        existing.setQuestionText(question.getQuestionText());
        existing.setOptionA(question.getOptionA());
        existing.setOptionB(question.getOptionB());
        existing.setOptionC(question.getOptionC());
        existing.setOptionD(question.getOptionD());
        existing.setCorrectOption(question.getCorrectOption());
        normalizeCorrectOption(existing);

        return quizQuestionRepository.save(existing);
    }

    @Override
    public void deleteQuestion(Long questionId) {
        quizQuestionRepository.deleteById(questionId);
    }

    @Override
    public QuizResultDto evaluateQuiz(Long certificationId, List<QuizAnswerDto> answers) {
        return evaluateQuiz(certificationId, answers, null);
    }

    @Override
    public QuizResultDto evaluateQuiz(Long certificationId, List<QuizAnswerDto> answers, String userEmail) {
        Certification certification = certificationRepository.findById(certificationId)
                .orElseThrow(() -> new RuntimeException("Certification not found"));

        List<QuizQuestion> questions = quizQuestionRepository.findByCertificationId(certificationId);

        if (questions.isEmpty()) {
            throw new RuntimeException("No quiz questions defined for this certification");
        }

        // Optional attempts / cooldown rules
        if (userEmail != null && !userEmail.isBlank()) {
            Integer maxAttempts = certification.getQuizMaxAttempts();
            Integer cooldownMinutes = certification.getQuizCooldownMinutes();

            if (maxAttempts != null || cooldownMinutes != null) {
                List<QuizAttempt> attempts =
                        quizAttemptRepository.findByUserEmailAndCertificationIdOrderByAttemptedAtDesc(userEmail, certificationId);

                if (maxAttempts != null && attempts.size() >= maxAttempts) {
                    throw new RuntimeException("Vous avez atteint le nombre maximal de tentatives autorisées pour ce quiz.");
                }

                if (cooldownMinutes != null && !attempts.isEmpty()) {
                    QuizAttempt last = attempts.get(0);
                    if (!last.isPassed()) {
                        LocalDateTime nextAllowed = last.getAttemptedAt().plusMinutes(cooldownMinutes);
                        if (nextAllowed.isAfter(LocalDateTime.now())) {
                            throw new RuntimeException("Veuillez patienter avant de retenter ce quiz. Un délai de " + cooldownMinutes + " minutes est appliqué entre les tentatives.");
                        }
                    }
                }
            }
        }

        Map<Long, String> answersMap = new HashMap<>();
        if (answers != null) {
            answersMap = answers.stream()
                    .filter(a -> a != null && a.getQuestionId() != null)
                    .collect(Collectors.toMap(
                            QuizAnswerDto::getQuestionId,
                            a -> a.getSelectedOption() != null ? a.getSelectedOption().trim().toUpperCase(Locale.ROOT) : "",
                            (left, right) -> right
                    ));
        }

        // Always grade the quiz out of a fixed number of questions (typically 5),
        // regardless of how many questions exist in the certification's question bank.
        int targetCount = Math.min(MAX_QUESTIONS_PER_ATTEMPT, questions.size());

        List<Long> requestedQuestionIds = (answers == null ? List.<QuizAnswerDto>of() : answers).stream()
                .filter(a -> a != null && a.getQuestionId() != null)
                .map(QuizAnswerDto::getQuestionId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (requestedQuestionIds.size() < targetCount) {
            throw new RuntimeException("Veuillez répondre à toutes les questions (" + targetCount + ").");
        }

        List<Long> evalIds = requestedQuestionIds.subList(0, targetCount);
        Map<Long, QuizQuestion> questionById = questions.stream()
                .filter(q -> q != null && q.getId() != null)
                .collect(Collectors.toMap(QuizQuestion::getId, q -> q, (a, b) -> a));

        int totalQuestions = targetCount;
        int correctAnswers = 0;
        for (Long qid : evalIds) {
            QuizQuestion question = questionById.get(qid);
            if (question == null) {
                throw new RuntimeException("Invalid quiz question submitted for this certification.");
            }
            String provided = answersMap.getOrDefault(qid, "");
            String correct = question.getCorrectOption() != null
                    ? question.getCorrectOption().trim().toUpperCase(Locale.ROOT)
                    : "";
            if (!provided.isEmpty() && provided.equals(correct)) {
                correctAnswers++;
            }
        }

        double percentage = totalQuestions == 0
                ? 0.0
                : (correctAnswers * 100.0) / totalQuestions;

        double threshold = certification.getQuizPassThreshold() != null
                ? certification.getQuizPassThreshold()
                : DEFAULT_PASS_THRESHOLD_PERCENT;

        boolean passed = percentage >= threshold;

        QuizResultDto result = new QuizResultDto();
        result.setTotalQuestions(totalQuestions);
        result.setCorrectAnswers(correctAnswers);
        result.setScorePercentage(percentage);
        result.setPassed(passed);

        if (passed) {
            // Reuse the existing document generation service as a "success template"
            String successDoc = documentGenerationService.generateCertificationDocument(certificationId);
            result.setSuccessDocument(successDoc);
        }

        // Persist quiz attempt if we know the user
        if (userEmail != null && !userEmail.isBlank()) {
            QuizAttempt attempt = new QuizAttempt();
            attempt.setCertification(certification);
            attempt.setUserEmail(userEmail);
            attempt.setTotalQuestions(totalQuestions);
            attempt.setCorrectAnswers(correctAnswers);
            attempt.setScorePercentage(percentage);
            attempt.setPassed(passed);
            attempt.setAttemptedAt(LocalDateTime.now());

            quizAttemptRepository.save(attempt);
        }

        return result;
    }

    @Override
    public List<QuizAttempt> getAttemptsForUser(String userEmail) {
        return quizAttemptRepository.findByUserEmailOrderByAttemptedAtDesc(userEmail);
    }

    @Override
    public List<QuizAttempt> getAttemptsForUserAndCertification(String userEmail, Long certificationId) {
        return quizAttemptRepository.findByUserEmailAndCertificationIdOrderByAttemptedAtDesc(userEmail, certificationId);
    }

    @Override
    public List<QuizAttempt> getAllAttemptsOrderByDateDesc(int limit) {
        return quizAttemptRepository.findAllByOrderByAttemptedAtDesc(PageRequest.of(0, Math.min(limit, 500)));
    }

    @Override
    public List<QuizAttempt> getAttemptsForCertification(Long certificationId, int limit) {
        return quizAttemptRepository.findByCertification_IdOrderByAttemptedAtDesc(
                certificationId, PageRequest.of(0, Math.min(limit, 200)));
    }

    private void normalizeCorrectOption(QuizQuestion question) {
        if (question.getCorrectOption() != null) {
            question.setCorrectOption(
                    question.getCorrectOption().trim().toUpperCase(Locale.ROOT)
            );
        }
    }
}

