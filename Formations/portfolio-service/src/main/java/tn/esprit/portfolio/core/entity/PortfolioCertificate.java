package tn.esprit.portfolio.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "portfolio_certificates",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_portfolio_learner_certificate", columnNames = {"learner_id", "certificate_id"}),
                @UniqueConstraint(name = "uk_portfolio_share_token", columnNames = {"share_token"})
        },
        indexes = {
                @Index(name = "idx_portfolio_learner_id", columnList = "learner_id"),
                @Index(name = "idx_portfolio_certificate_id", columnList = "certificate_id")
        }
)
public class PortfolioCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Learner id is mandatory")
    @Column(name = "learner_id", nullable = false)
    private Long learnerId;

    @NotNull(message = "Certificate id is mandatory")
    @Column(name = "certificate_id", nullable = false)
    private Long certificateId;

    @NotBlank(message = "Certificate title is mandatory")
    @Size(max = 255, message = "Certificate title must be at most 255 characters")
    @Column(name = "certificate_title", nullable = false)
    private String certificateTitle;

    @NotBlank(message = "Course title is mandatory")
    @Size(max = 255, message = "Course title must be at most 255 characters")
    @Column(name = "course_title", nullable = false)
    private String courseTitle;

    @NotNull(message = "Issue date is mandatory")
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @NotNull(message = "Certificate status is mandatory")
    @Enumerated(EnumType.STRING)
    @Column(name = "certificate_status", nullable = false, length = 20)
    private CertificateStatus certificateStatus;

    @NotNull(message = "Visibility is mandatory")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Visibility visibility;

    @Size(max = 200, message = "Share token must be at most 200 characters")
    @Column(name = "share_token", length = 200, unique = true)
    private String shareToken;

    @Column(name = "share_enabled", nullable = false)
    private Boolean shareEnabled;

    @Column(nullable = false)
    private Boolean featured;

    @Column(nullable = false)
    private Boolean archived;

    @Column(name = "learner_name")
    private String learnerName;

    @Size(max = 500, message = "Skills description must be at most 500 characters")
    @Column(name = "skills")
    private String skills;

    @Column(name = "is_paid", nullable = false)
    private Boolean isPaid;

    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.addedAt = now;
        this.updatedAt = now;
        if (this.shareEnabled == null) {
            this.shareEnabled = false;
        }
        if (this.featured == null) {
            this.featured = false;
        }
        if (this.archived == null) {
            this.archived = false;
        }
        if (this.isPaid == null) {
            this.isPaid = false;
        }
        if (this.visibility == null) {
            this.visibility = Visibility.PRIVATE;
        }
        if (this.certificateStatus == null) {
            this.certificateStatus = CertificateStatus.VALID;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
        this.learnerName = learnerName;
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
        this.certificateTitle = certificateTitle;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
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
        this.visibility = visibility;
    }

    public String getShareToken() {
        return shareToken;
    }

    public void setShareToken(String shareToken) {
        this.shareToken = shareToken;
    }

    public Boolean getShareEnabled() {
        return shareEnabled;
    }

    public void setShareEnabled(Boolean shareEnabled) {
        this.shareEnabled = shareEnabled;
    }

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    public Boolean getArchived() {
        return archived;
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }
}
