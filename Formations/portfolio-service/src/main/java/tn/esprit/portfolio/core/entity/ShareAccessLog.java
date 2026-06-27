package tn.esprit.portfolio.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "share_access_logs",
        indexes = {
                @Index(name = "idx_share_access_portfolio_certificate", columnList = "portfolio_certificate_id")
        }
)
public class ShareAccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Portfolio certificate id is mandatory")
    @Column(name = "portfolio_certificate_id", nullable = false)
    private Long portfolioCertificateId;

    @Column(name = "accessed_at", nullable = false)
    private LocalDateTime accessedAt;

    @Size(max = 45, message = "IP address must be at most 45 characters")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Size(max = 500, message = "User agent must be at most 500 characters")
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPortfolioCertificateId() {
        return portfolioCertificateId;
    }

    public void setPortfolioCertificateId(Long portfolioCertificateId) {
        this.portfolioCertificateId = portfolioCertificateId;
    }

    public LocalDateTime getAccessedAt() {
        return accessedAt;
    }

    public void setAccessedAt(LocalDateTime accessedAt) {
        this.accessedAt = accessedAt;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
}
