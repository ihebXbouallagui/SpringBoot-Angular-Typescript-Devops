package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.portfolio.core.entity.CertificateStatus;

public class StatusSyncDto {

    @NotNull(message = "Certificate status is mandatory")
    private CertificateStatus certificateStatus;

    public CertificateStatus getCertificateStatus() { return certificateStatus; }
    public void setCertificateStatus(CertificateStatus certificateStatus) { this.certificateStatus = certificateStatus; }
}
