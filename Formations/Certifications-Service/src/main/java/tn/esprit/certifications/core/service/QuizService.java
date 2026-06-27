package tn.esprit.certifications.core.service;

import tn.esprit.certifications.core.dto.QuizAnswerDto;
import tn.esprit.certifications.core.dto.QuizResultDto;
import tn.esprit.certifications.core.entity.QuizAttempt;
import tn.esprit.certifications.core.entity.QuizQuestion;

import java.util.List;

public interface QuizService {

    List<QuizQuestion> getQuestionsByCertification(Long certificationId);

    QuizQuestion createQuestion(Long certificationId, QuizQuestion question);

    QuizQuestion updateQuestion(Long questionId, QuizQuestion question);

    void deleteQuestion(Long questionId);

    QuizResultDto evaluateQuiz(Long certificationId, List<QuizAnswerDto> answers);

    QuizResultDto evaluateQuiz(Long certificationId, List<QuizAnswerDto> answers, String userEmail);

    List<QuizAttempt> getAttemptsForUser(String userEmail);

    List<QuizAttempt> getAttemptsForUserAndCertification(String userEmail, Long certificationId);

    List<QuizAttempt> getAllAttemptsOrderByDateDesc(int limit);

    List<QuizAttempt> getAttemptsForCertification(Long certificationId, int limit);
}

