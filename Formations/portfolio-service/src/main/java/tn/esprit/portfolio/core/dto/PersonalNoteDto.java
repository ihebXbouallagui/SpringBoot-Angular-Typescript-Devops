package tn.esprit.portfolio.core.dto;

import java.time.LocalDateTime;

public class PersonalNoteDto {
    private Long id;
    private Long portfolioCertificateId;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPortfolioCertificateId() { return portfolioCertificateId; }
    public void setPortfolioCertificateId(Long portfolioCertificateId) { this.portfolioCertificateId = portfolioCertificateId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
