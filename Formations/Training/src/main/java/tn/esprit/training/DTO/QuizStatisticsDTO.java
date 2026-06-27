package tn.esprit.training.DTO;

import lombok.Data;

@Data
public class QuizStatisticsDTO {
    private Long quizId;
    private String quizTitle;
    private Integer totalAttempts;
    private Double averageScore;
    private Double successRate;
    private Integer totalQuestions;
    private Integer totalStudents;
    private Integer passedStudents;

    // Statistiques détaillées
    private java.util.Map<Integer, Integer> scoreDistribution; // score -> nombre
    private java.util.List<QuestionStatsDTO> questionStats;

    @Data
    public static class QuestionStatsDTO {
        private Long questionId;
        private String questionText;
        private Integer timesAnswered;
        private Integer timesCorrect;
        private Double correctPercentage;
        private java.util.Map<Long, Integer> choiceDistribution; // choiceId -> count
    }
}