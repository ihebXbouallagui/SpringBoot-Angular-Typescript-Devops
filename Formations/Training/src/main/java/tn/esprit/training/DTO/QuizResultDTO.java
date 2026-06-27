package tn.esprit.training.DTO;

import lombok.Data;
import java.util.Map;

@Data
public class QuizResultDTO {
    private Long attemptId;
    private Integer score;
    private Boolean passed;
    private Integer attemptNumber;
    private Integer maxAttempts;
    private Integer totalPoints;
    private Integer earnedPoints;
    private Map<Long, Boolean> questionResults; // questionId -> correct?
    private Map<Long, Long> userAnswers; // questionId -> choiceId
    private Map<Long, Long> correctAnswers; // 👈 Ajouter ce champ
    private String message;
}