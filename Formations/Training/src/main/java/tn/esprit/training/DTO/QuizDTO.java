package tn.esprit.training.DTO;

import lombok.Data;
import java.util.List;

@Data
public class QuizDTO {
    private Long id;
    private String title;
    private String description;
    private Integer passingScore;
    private Integer timeLimit;
    private Integer maxAttempts;
    private Boolean isPublished;
    private Long moduleId;
    private String moduleTitle;
    private List<QuestionDTO> questions;
    private Integer totalQuestions;
    private Integer totalPoints;
}