package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import tn.esprit.portfolio.core.entity.CertificateStatus;
import tn.esprit.portfolio.core.entity.Visibility;

import java.time.LocalDate;

public class ManualPortfolioCreateDto {

    @NotNull(message = "Learner id is mandatory")
    private Long learnerId;

    @NotBlank(message = "Learner name is mandatory")
    @Size(min = 2, max = 100, message = "Learner name must be between 2 and 100 characters")
    private String learnerName;

    @NotNull(message = "Certificate id is mandatory")
    private Long certificateId;

    @NotBlank(message = "Certificate title is mandatory")
    @Size(min = 3, max = 200, message = "Certificate title must be between 3 and 200 characters")
    private String certificateTitle;

    @NotBlank(message = "Course title is mandatory")
    @Size(min = 3, max = 200, message = "Course title must be between 3 and 200 characters")
    private String courseTitle;

    @NotNull(message = "Issue date is mandatory")
    @PastOrPresent(message = "Issue date cannot be in the future")
    private LocalDate issueDate;

    @NotNull(message = "Certificate status is mandatory")
    private CertificateStatus certificateStatus;

    private Visibility visibility = Visibility.PRIVATE;

    private Boolean featured = false;

    @Size(max = 500, message = "Skills must be at most 500 characters")
    private String skills;

    private Integer ratingValue;
    private String reviewComment;

    // Getters and Setters

    public Long getLearnerId() {
        return learnerId;
    }

    public void setLearnerId(Long learnerId) {
        this.learnerId = learnerId;
    }

    public String getLearnerName() {
        return learnerName;
    }

    public void setLearnerName(String learnerName) {
        this.learnerName = learnerName != null ? learnerName.trim() : null;
    }

    public Long getCertificateId() {
        return certificateId;
    }

    public void setCertificateId(Long certificateId) {
        this.certificateId = certificateId;
    }

    public String getCertificateTitle() {
        return certificateTitle;
    }

    public void setCertificateTitle(String certificateTitle) {
        this.certificateTitle = certificateTitle != null ? certificateTitle.trim() : null;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle != null ? courseTitle.trim() : null;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public CertificateStatus getCertificateStatus() {
        return certificateStatus;
    }

    public void setCertificateStatus(CertificateStatus certificateStatus) {
        this.certificateStatus = certificateStatus;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public void setVisibility(Visibility visibility) {
        this.visibility = visibility != null ? visibility : Visibility.PRIVATE;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured != null ? featured : false;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills != null ? skills.trim() : null;
    }

    public Integer getRatingValue() { return ratingValue; }
    public void setRatingValue(Integer ratingValue) { this.ratingValue = ratingValue; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}
