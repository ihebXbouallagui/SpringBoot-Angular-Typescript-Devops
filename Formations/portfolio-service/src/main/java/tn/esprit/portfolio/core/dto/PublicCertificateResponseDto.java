package tn.esprit.portfolio.core.dto;

import tn.esprit.portfolio.core.entity.CertificateStatus;

import java.time.LocalDate;

public class PublicCertificateResponseDto {

    private String message;
    private String certificateTitle;
    private String courseTitle;
    private LocalDate issueDate;
    private CertificateStatus certificateStatus;
    private Long certificateId;
    private String learnerName;
    private String skills;
    private Integer learnerRating;
    private String reviewComment;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getCertificateTitle() { return certificateTitle; }
    public void setCertificateTitle(String certificateTitle) { this.certificateTitle = certificateTitle; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public CertificateStatus getCertificateStatus() { return certificateStatus; }
    public void setCertificateStatus(CertificateStatus certificateStatus) { this.certificateStatus = certificateStatus; }
    public String getLearnerName() { return learnerName; }
    public void setLearnerName(String learnerName) { this.learnerName = learnerName; }
    public Long getCertificateId() { return certificateId; }
    public void setCertificateId(Long certificateId) { this.certificateId = certificateId; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public Integer getLearnerRating() { return learnerRating; }
    public void setLearnerRating(Integer learnerRating) { this.learnerRating = learnerRating; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}
