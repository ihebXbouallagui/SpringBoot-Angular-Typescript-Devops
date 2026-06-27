package tn.esprit.portfolio.core.dto;

public class ShareLinkResponseDto {

    private Long portfolioCertificateId;
    private String shareToken;
    private String publicUrl;

    public Long getPortfolioCertificateId() { return portfolioCertificateId; }
    public void setPortfolioCertificateId(Long portfolioCertificateId) { this.portfolioCertificateId = portfolioCertificateId; }
    public String getShareToken() { return shareToken; }
    public void setShareToken(String shareToken) { this.shareToken = shareToken; }
    public String getPublicUrl() { return publicUrl; }
    public void setPublicUrl(String publicUrl) { this.publicUrl = publicUrl; }
}
