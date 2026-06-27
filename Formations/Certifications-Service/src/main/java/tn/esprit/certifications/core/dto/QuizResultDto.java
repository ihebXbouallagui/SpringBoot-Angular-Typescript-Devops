package tn.esprit.certifications.core.dto;

/**
 * Result of a quiz submission including score and pass/fail information.
 */
public class QuizResultDto {

    private int totalQuestions;
    private int correctAnswers;
    private double scorePercentage;
    private boolean passed;
    /**
     * Optional certificate / success message that can be shown when the quiz is passed.
     */
    private String successDocument;

    public QuizResultDto() {
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public double getScorePercentage() {
        return scorePercentage;
    }

    public void setScorePercentage(double scorePercentage) {
        this.scorePercentage = scorePercentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public String getSuccessDocument() {
        return successDocument;
    }

    public void setSuccessDocument(String successDocument) {
        this.successDocument = successDocument;
    }
}

