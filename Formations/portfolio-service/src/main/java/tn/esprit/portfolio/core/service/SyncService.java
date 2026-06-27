package tn.esprit.portfolio.core.service;

import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.StatusSyncDto;
import tn.esprit.portfolio.core.dto.SyncCertificateDto;

import java.util.List;

public interface SyncService {

    PortfolioCertificateDto synchronizeIssuedCertificate(SyncCertificateDto dto);

    List<PortfolioCertificateDto> synchronizeCertificateStatus(Long certificateId, StatusSyncDto dto);
}
