package tn.esprit.certifications.core.dto;

/**
 * Simple DTO exposing high‑level statistics about certifications.
 */
public class CertificationSummaryDto {

    private long total;
    private long active;
    private long expired;
    private long expiringSoon;

    public CertificationSummaryDto() {
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public long getActive() {
        return active;
    }

    public void setActive(long active) {
        this.active = active;
    }

    public long getExpired() {
        return expired;
    }

    public void setExpired(long expired) {
        this.expired = expired;
    }

    public long getExpiringSoon() {
        return expiringSoon;
    }

    public void setExpiringSoon(long expiringSoon) {
        this.expiringSoon = expiringSoon;
    }
}

