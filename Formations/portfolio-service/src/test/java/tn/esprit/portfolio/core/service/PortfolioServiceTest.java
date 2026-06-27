package tn.esprit.portfolio.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.entity.PortfolioCertificate;
import tn.esprit.portfolio.core.entity.Visibility;
import tn.esprit.portfolio.core.entity.CertificateStatus;
import tn.esprit.portfolio.core.exception.InvalidShareOperationException;
import tn.esprit.portfolio.core.exception.PortfolioCertificateNotFoundException;
import tn.esprit.portfolio.core.repository.PortfolioCertificateRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortfolioServiceTest {

    @Mock
    private PortfolioCertificateRepository portfolioCertificateRepository;

    @Mock
    private AccessLogService accessLogService;

    @Mock
    private tn.esprit.portfolio.core.repository.PortfolioCertificateRatingRepository ratingRepository;

    @InjectMocks
    private PortfolioServiceImpl portfolioService;

    private PortfolioCertificate sampleCert;

    @BeforeEach
    void setUp() {
        sampleCert = new PortfolioCertificate();
        sampleCert.setId(1L);
        sampleCert.setLearnerId(100L);
        sampleCert.setCertificateTitle("Java Master");
        sampleCert.setVisibility(Visibility.PUBLIC);
        sampleCert.setShareEnabled(true);
        sampleCert.setShareToken("token-123");
        sampleCert.setFeatured(true);
        sampleCert.setArchived(false);
        sampleCert.setCertificateStatus(CertificateStatus.VALID);
        sampleCert.setIssueDate(LocalDate.now());
    }

    @Test
    void getPublicCertificate_ShouldReturnDto_WhenValid() {
        // Arrange
        when(portfolioCertificateRepository.findByShareToken("token-123")).thenReturn(Optional.of(sampleCert));
        when(ratingRepository.findByPortfolioCertificateId(anyLong())).thenReturn(Optional.empty());

        // Act
        PublicCertificateResponseDto result = portfolioService.getPublicCertificate("token-123");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getCertificateTitle()).isEqualTo("Java Master");
        verify(accessLogService).saveAccessLog(eq(1L), eq("PUBLIC_VERIF"), any());
    }

    @Test
    void getPublicCertificate_ShouldThrowException_WhenShareDisabled() {
        // Arrange
        sampleCert.setShareEnabled(false);
        when(portfolioCertificateRepository.findByShareToken("token-123")).thenReturn(Optional.of(sampleCert));

        // Act & Assert
        assertThatThrownBy(() -> portfolioService.getPublicCertificate("token-123"))
                .isInstanceOf(InvalidShareOperationException.class)
                .hasMessageContaining("revoked");
    }

    @Test
    void updateVisibility_ShouldClearShareFields_WhenSetToPrivate() {
        // Arrange
        when(portfolioCertificateRepository.findByIdAndLearnerId(1L, 100L)).thenReturn(Optional.of(sampleCert));
        when(portfolioCertificateRepository.findById(1L)).thenReturn(Optional.of(sampleCert));
        when(ratingRepository.findByPortfolioCertificateId(anyLong())).thenReturn(Optional.empty());
        when(portfolioCertificateRepository.save(any(PortfolioCertificate.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        PortfolioCertificateDto result = portfolioService.updateVisibility(1L, 100L, Visibility.PRIVATE);

        // Assert
        assertThat(result.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(result.getShareEnabled()).isFalse();
        assertThat(result.getFeatured()).isFalse();
        // The original entity was updated in place or mapped, checking entity state through result
        verify(portfolioCertificateRepository).save(sampleCert);
        assertThat(sampleCert.getShareToken()).isNull();
    }

    @Test
    void updateFeatured_ShouldThrowException_WhenNotPublic() {
        // Arrange
        sampleCert.setVisibility(Visibility.PRIVATE);
        when(portfolioCertificateRepository.findByIdAndLearnerId(1L, 100L)).thenReturn(Optional.of(sampleCert));
        when(portfolioCertificateRepository.findById(1L)).thenReturn(Optional.of(sampleCert));

        // Act & Assert
        assertThatThrownBy(() -> portfolioService.updateFeatured(1L, 100L, true))
                .isInstanceOf(InvalidShareOperationException.class)
                .hasMessageContaining("Only PUBLIC certificates can be marked as featured");
    }

    @Test
    void hideFromPortfolio_ShouldArchiveAndMakePrivate() {
        // Arrange
        when(portfolioCertificateRepository.findByIdAndLearnerId(1L, 100L)).thenReturn(Optional.of(sampleCert));
        when(portfolioCertificateRepository.findById(1L)).thenReturn(Optional.of(sampleCert));
        when(ratingRepository.findByPortfolioCertificateId(anyLong())).thenReturn(Optional.empty());
        when(portfolioCertificateRepository.save(any(PortfolioCertificate.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        PortfolioCertificateDto result = portfolioService.hideFromPortfolio(1L, 100L);

        // Assert
        assertThat(result.getArchived()).isTrue();
        assertThat(result.getVisibility()).isEqualTo(Visibility.PRIVATE);
        assertThat(result.getFeatured()).isFalse();
    }
}
