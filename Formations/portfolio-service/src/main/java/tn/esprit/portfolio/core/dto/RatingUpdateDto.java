package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class RatingUpdateDto {
    
    @NotNull(message = "L'évaluation est obligatoire")
    @Min(value = 1, message = "L'évaluation minimale est 1")
    @Max(value = 5, message = "L'évaluation maximale est 5")
    private Integer ratingValue;

    private String reviewComment;

    public Integer getRatingValue() { return ratingValue; }
    public void setRatingValue(Integer ratingValue) { this.ratingValue = ratingValue; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}
