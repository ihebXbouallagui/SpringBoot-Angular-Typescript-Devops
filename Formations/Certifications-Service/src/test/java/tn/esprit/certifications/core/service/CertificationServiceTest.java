package tn.esprit.certifications.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.certifications.core.dto.PortfolioSyncCertificateDto;
import tn.esprit.certifications.core.entity.Certification;
import tn.esprit.certifications.core.exception.DuplicateCertificationNameException;
import tn.esprit.certifications.core.repository.CertificationRepository;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CertificationServiceTest {

    @Mock
    private CertificationRepository certificationRepository;

    @Mock
    private AuditService auditService;

    @Mock
    private PortfolioIntegrationService portfolioIntegrationService;

    @InjectMocks
    private CertificationServiceImpl certificationService;

    private Certification sampleCert;

    @BeforeEach
    void setUp() {
        sampleCert = new Certification();
        sampleCert.setId(1L);
        sampleCert.setName("Java Spring Professional");
        sampleCert.setOwnerEmail("learner1@example.com");
        sampleCert.setValidityDays(365);
    }

    @Test
    void create_ShouldSaveAndLogAndSync() {
        // Arrange
        when(certificationRepository.findByNameIgnoreCase(anyString())).thenReturn(Collections.emptyList());
        when(certificationRepository.save(any(Certification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Certification result = certificationService.create(sampleCert);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getIssueDate()).isEqualTo(LocalDate.now());
        assertThat(result.getExpiryDate()).isEqualTo(LocalDate.now().plusDays(365));
        assertThat(result.getPublicToken()).isNotBlank();
        assertThat(result.getDocumentVersion()).isEqualTo(1);

        verify(certificationRepository).save(sampleCert);
        verify(auditService).logCreate(any(), eq("learner1@example.com"));
        verify(portfolioIntegrationService).syncIssuedCertificate(any(PortfolioSyncCertificateDto.class));
    }

    @Test
    void create_ShouldThrowException_WhenNameExists() {
        // Arrange
        when(certificationRepository.findByNameIgnoreCase(anyString())).thenReturn(Collections.singletonList(new Certification()));

        // Act & Assert
        assertThatThrownBy(() -> certificationService.create(sampleCert))
                .isInstanceOf(DuplicateCertificationNameException.class)
                .hasMessageContaining("Une certification avec ce nom existe déjà");
    }

    @Test
    void update_ShouldUpdateFieldsAndLog() {
        // Arrange
        Certification existingCert = new Certification();
        existingCert.setId(1L);
        existingCert.setName("Old Name");
        existingCert.setDocumentVersion(1);

        when(certificationRepository.findById(1L)).thenReturn(Optional.of(existingCert));
        when(certificationRepository.findByNameIgnoreCaseAndIdNot(anyString(), anyLong())).thenReturn(Collections.emptyList());
        when(certificationRepository.save(any(Certification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Certification result = certificationService.update(1L, sampleCert);

        // Assert
        assertThat(result.getName()).isEqualTo("Java Spring Professional");
        assertThat(result.getDocumentVersion()).isEqualTo(2);
        verify(auditService).logUpdate(any(), any(), eq("learner1@example.com"), eq(2));
    }

    @Test
    void getById_ShouldReturnCertification() {
        // Arrange
        when(certificationRepository.findById(1L)).thenReturn(Optional.of(sampleCert));

        // Act
        Certification result = certificationService.getById(1L);

        // Assert
        assertThat(result).isEqualTo(sampleCert);
    }

    @Test
    void getById_ShouldThrowException_WhenNotFound() {
        // Arrange
        when(certificationRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> certificationService.getById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Certification not found");
    }

    @Test
    void delete_ShouldCallRepositoryAndAudit() {
        // Arrange
        when(certificationRepository.findById(1L)).thenReturn(Optional.of(sampleCert));

        // Act
        certificationService.delete(1L);

        // Assert
        verify(certificationRepository).deleteById(1L);
        verify(auditService).logDelete(eq(1L), anyString(), eq("learner1@example.com"));
    }
}
