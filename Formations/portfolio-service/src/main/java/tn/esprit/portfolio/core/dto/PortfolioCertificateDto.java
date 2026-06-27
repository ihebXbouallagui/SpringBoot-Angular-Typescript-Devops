package tn.esprit.portfolio.core.dto;

import tn.esprit.portfolio.core.entity.CertificateStatus;
import tn.esprit.portfolio.core.entity.Visibility;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PortfolioCertificateDto {

    private Long id;
    private Long learnerId;
    private Long certificateId;
    private String learnerName;
    private String certificateTitle;
    private String courseTitle;
    private LocalDate issueDate;
    private CertificateStatus certificateStatus;
    private Visibility visibility;
    private Boolean shareEnabled;
    private Boolean featured;
    private Boolean archived;
    private LocalDateTime addedAt;
    private LocalDateTime updatedAt;
    private String skills;
    private Integer completenessScore;
    private Boolean isPaid;
    private Integer learnerRating;
    private String reviewComment;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLearnerId() { return learnerId; }
    public void setLearnerId(Long learnerId) { this.learnerId = learnerId; }
    public String getLearnerName() { return learnerName; }
    public void setLearnerName(String learnerName) { this.learnerName = learnerName; }
    public Long getCertificateId() { return certificateId; }
    public void setCertificateId(Long certificateId) { this.certificateId = certificateId; }
    public String getCertificateTitle() { return certificateTitle; }
    public void setCertificateTitle(String certificateTitle) { this.certificateTitle = certificateTitle; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public CertificateStatus getCertificateStatus() { return certificateStatus; }
    public void setCertificateStatus(CertificateStatus certificateStatus) { this.certificateStatus = certificateStatus; }
    public Visibility getVisibility() { return visibility; }
    public void setVisibility(Visibility visibility) { this.visibility = visibility; }
    public Boolean getShareEnabled() { return shareEnabled; }
    public void setShareEnabled(Boolean shareEnabled) { this.shareEnabled = shareEnabled; }
    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }
    public Boolean getArchived() { return archived; }
    public void setArchived(Boolean archived) { this.archived = archived; }
    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }
    public Integer getCompletenessScore() { return completenessScore; }
    public void setCompletenessScore(Integer completenessScore) { this.completenessScore = completenessScore; }
    public Boolean getIsPaid() { return isPaid; }
    public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
    public Integer getLearnerRating() { return learnerRating; }
    public void setLearnerRating(Integer learnerRating) { this.learnerRating = learnerRating; }
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
    
    private Long publicViewCount;
    public Long getPublicViewCount() { return publicViewCount; }
    public void setPublicViewCount(Long publicViewCount) { this.publicViewCount = publicViewCount; }
}
