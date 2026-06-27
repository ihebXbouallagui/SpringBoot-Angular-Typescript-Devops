package tn.esprit.portfolio.core.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_certificate_ratings", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"learnerId", "portfolio_certificate_id"})
})
public class PortfolioCertificateRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long learnerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_certificate_id", nullable = false)
    private PortfolioCertificate portfolioCertificate;

    @Column(nullable = false)
    private Integer ratingValue; // 1 to 5

    @Column(length = 2000)
    private String reviewComment;

    private LocalDateTime ratingDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public PortfolioCertificateRating() {}

    public PortfolioCertificateRating(Long learnerId, PortfolioCertificate portfolioCertificate, Integer ratingValue) {
        this.learnerId = learnerId;
        this.portfolioCertificate = portfolioCertificate;
        this.ratingValue = ratingValue;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLearnerId() { return learnerId; }
    public void setLearnerId(Long learnerId) { this.learnerId = learnerId; }
    
    public PortfolioCertificate getPortfolioCertificate() { return portfolioCertificate; }
    public void setPortfolioCertificate(PortfolioCertificate portfolioCertificate) { this.portfolioCertificate = portfolioCertificate; }
    
    public Integer getRatingValue() { return ratingValue; }
    public void setRatingValue(Integer ratingValue) { this.ratingValue = ratingValue; }
    
    public LocalDateTime getRatingDate() { return ratingDate; }
    public void setRatingDate(LocalDateTime ratingDate) { this.ratingDate = ratingDate; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getReviewComment() {
        return reviewComment;
    }

    public void setReviewComment(String reviewComment) {
        this.reviewComment = reviewComment;
    }
}
