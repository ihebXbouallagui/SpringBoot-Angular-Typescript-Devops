package tn.esprit.portfolio.core.dto;

public class CertificateRatingDto {
    private Long id;
    private Long portfolioCertificateId;
    private Integer ratingValue;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPortfolioCertificateId() { return portfolioCertificateId; }
    public void setPortfolioCertificateId(Long portfolioCertificateId) { this.portfolioCertificateId = portfolioCertificateId; }
    public Integer getRatingValue() { return ratingValue; }
    public void setRatingValue(Integer ratingValue) { this.ratingValue = ratingValue; }
    
    private String reviewComment;
    public String getReviewComment() { return reviewComment; }
    public void setReviewComment(String reviewComment) { this.reviewComment = reviewComment; }
}
