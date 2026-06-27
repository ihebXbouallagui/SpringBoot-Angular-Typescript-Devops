package tn.esprit.certifications.core.dto;

/**
 * Represents a single answer provided by the user for a quiz question.
 */
public class QuizAnswerDto {

    private Long questionId;
    /**
     * The selected option key: "A", "B", "C" or "D".
     */
    private String selectedOption;

    public QuizAnswerDto() {
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}

