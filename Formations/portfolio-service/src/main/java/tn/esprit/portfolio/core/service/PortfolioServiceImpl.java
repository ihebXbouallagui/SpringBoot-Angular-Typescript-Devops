package tn.esprit.portfolio.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.esprit.portfolio.core.dto.AdminPortfolioUpdateDto;
import tn.esprit.portfolio.core.dto.CertificateDetailsDto;
import tn.esprit.portfolio.core.dto.ManualPortfolioCreateDto;
import tn.esprit.portfolio.core.dto.PortfolioCertificateDto;
import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.entity.PortfolioCertificate;
import tn.esprit.portfolio.core.entity.Visibility;
import tn.esprit.portfolio.core.exception.ForbiddenPortfolioAccessException;
import tn.esprit.portfolio.core.exception.InvalidShareOperationException;
import tn.esprit.portfolio.core.exception.PortfolioCertificateNotFoundException;
import tn.esprit.portfolio.core.repository.PortfolioCertificateRepository;
import tn.esprit.portfolio.core.repository.PortfolioCertificateRatingRepository;
import tn.esprit.portfolio.core.entity.PortfolioCertificateRating;
import java.util.Optional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PortfolioServiceImpl implements PortfolioService {

    private static final Logger log = LoggerFactory.getLogger(PortfolioServiceImpl.class);

    private final PortfolioCertificateRepository portfolioCertificateRepository;
    private final AccessLogService accessLogService;
    private final PortfolioCertificateRatingRepository ratingRepository;

    public PortfolioServiceImpl(PortfolioCertificateRepository portfolioCertificateRepository,
                                AccessLogService accessLogService,
                                PortfolioCertificateRatingRepository ratingRepository) {
        this.portfolioCertificateRepository = portfolioCertificateRepository;
        this.accessLogService = accessLogService;
        this.ratingRepository = ratingRepository;
    }

    @Override
    public PublicCertificateResponseDto getPublicCertificate(String shareToken) {
        log.info("Public access attempt with token: {}", shareToken);
        PortfolioCertificate entity = portfolioCertificateRepository.findByShareToken(shareToken)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Certificate not found or invalid link"));

        if (!Boolean.TRUE.equals(entity.getShareEnabled())) {
            log.warn("Access denied: Share link revoked for certificate {}", entity.getId());
            throw new InvalidShareOperationException("This share link has been revoked by the owner");
        }

        accessLogService.saveAccessLog(entity.getId(), "PUBLIC_VERIF", null);

        PublicCertificateResponseDto dto = new PublicCertificateResponseDto();
        dto.setCertificateId(entity.getCertificateId());
        dto.setCertificateTitle(entity.getCertificateTitle());
        dto.setCourseTitle(entity.getCourseTitle());
        dto.setIssueDate(entity.getIssueDate());
        dto.setCertificateStatus(entity.getCertificateStatus());
        dto.setLearnerName(entity.getLearnerName() != null ? entity.getLearnerName() : "Apprenant Esprit");
        dto.setMessage("Vérification réussie - Document Officiel");
        
        // Add rating for social proof
        ratingRepository.findByPortfolioCertificateId(entity.getId()).ifPresent(r -> {
            dto.setLearnerRating(r.getRatingValue());
            dto.setReviewComment(r.getReviewComment());
        });
        
        return dto;
    }

    @Override
    public List<PortfolioCertificateDto> getLearnerCertificates(Long learnerId) {
        return portfolioCertificateRepository.findByLearnerId(learnerId)
                .stream()
                .map(this::toPortfolioCertificateDto)
                .collect(Collectors.toList());
    }

    @Override
    public CertificateDetailsDto getCertificateDetails(Long id, Long learnerId) {
        validateLearnerOwnership(id, learnerId);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        CertificateDetailsDto dto = toCertificateDetailsDto(entity);
        dto.setPublicViewCount(accessLogService.countViews(entity.getId()));
        return dto;
    }

    @Override
    public PortfolioCertificateDto updateVisibility(Long id, Long learnerId, Visibility visibility) {
        log.info("Updating visibility for certificate {} to {} by learner {}", id, visibility, learnerId);
        validateLearnerOwnership(id, learnerId);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        entity.setVisibility(visibility);
        if (Visibility.PRIVATE.equals(visibility)) {
            log.info("Visibility set to PRIVATE - Revoking share for certificate {}", id);
            entity.setShareEnabled(false);
            entity.setShareToken(null);
            entity.setFeatured(false);
        }
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    public PortfolioCertificateDto updateFeatured(Long id, Long learnerId, Boolean featured) {
        validateLearnerOwnership(id, learnerId);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        if (Boolean.TRUE.equals(featured) && !Visibility.PUBLIC.equals(entity.getVisibility())) {
            log.warn("Attempt to feature NON-PUBLIC certificate {} failed", id);
            throw new InvalidShareOperationException("Only PUBLIC certificates can be marked as featured");
        }
        if (Boolean.TRUE.equals(featured) && Boolean.TRUE.equals(entity.getArchived())) {
            log.warn("Attempt to feature ARCHIVED certificate {} failed", id);
            throw new InvalidShareOperationException("Archived certificates cannot be marked as featured");
        }
        entity.setFeatured(Boolean.TRUE.equals(featured));
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    public PortfolioCertificateDto hideFromPortfolio(Long id, Long learnerId) {
        validateLearnerOwnership(id, learnerId);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        if (Boolean.TRUE.equals(entity.getArchived())) {
            throw new InvalidShareOperationException("Certificate is already archived");
        }
        entity.setArchived(true);
        entity.setVisibility(Visibility.PRIVATE);
        entity.setShareEnabled(false);
        entity.setShareToken(null);
        entity.setFeatured(false);
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    public PortfolioCertificateDto restoreToPortfolio(Long id, Long learnerId) {
        validateLearnerOwnership(id, learnerId);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        if (Boolean.FALSE.equals(entity.getArchived())) {
            throw new InvalidShareOperationException("Certificate is not archived");
        }
        entity.setArchived(false);
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public PortfolioCertificateDto rateCertificate(Long id, Long learnerId, Integer rating, String comment) {
        log.info("Learner {} rating certificate {}: {} stars", learnerId, id, rating);
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Certificate not found"));
        
        if (!entity.getLearnerId().equals(learnerId)) {
            throw new InvalidShareOperationException("You can only rate your own certificates");
        }

        PortfolioCertificateRating r = ratingRepository.findByLearnerIdAndPortfolioCertificateId(learnerId, id)
                .orElse(new PortfolioCertificateRating());
        
        r.setLearnerId(learnerId);
        r.setPortfolioCertificate(entity);
        r.setRatingValue(rating);
        r.setReviewComment(comment);
        r.setRatingDate(java.time.LocalDateTime.now());
        
        ratingRepository.save(r);
        return toPortfolioCertificateDto(entity);
    }

    @Override
    public void validateLearnerOwnership(Long portfolioCertificateId, Long learnerId) {
        boolean owned = portfolioCertificateRepository.findByIdAndLearnerId(portfolioCertificateId, learnerId).isPresent();
        if (!owned) {
            throw new ForbiddenPortfolioAccessException("Learner does not own this portfolio certificate");
        }
    }

    @Override
    public List<PortfolioCertificateDto> getAllPortfolios() {
        return portfolioCertificateRepository.findAll()
                .stream()
                .map(this::toPortfolioCertificateDto)
                .collect(Collectors.toList());
    }

    @Override
    public PortfolioCertificateDto getPortfolioById(Long id) {
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        return toPortfolioCertificateDto(entity);
    }

    @Override
    public PortfolioCertificateDto manualCreate(ManualPortfolioCreateDto dto) {
        log.info("Admin Manual Create: certificate '{}' for learner {}", dto.getCertificateTitle(), dto.getLearnerId());
        if (Boolean.TRUE.equals(dto.getFeatured()) && !Visibility.PUBLIC.equals(dto.getVisibility())) {
            log.warn("Manual Create: A featured certificate must be PUBLIC");
            throw new InvalidShareOperationException("A non-PUBLIC certificate cannot be marked as featured");
        }
        PortfolioCertificate entity = new PortfolioCertificate();
        entity.setLearnerId(dto.getLearnerId());
        entity.setLearnerName(dto.getLearnerName());
        entity.setCertificateId(dto.getCertificateId());
        entity.setCertificateTitle(dto.getCertificateTitle());
        entity.setCourseTitle(dto.getCourseTitle());
        entity.setIssueDate(dto.getIssueDate());
        entity.setCertificateStatus(dto.getCertificateStatus());
        entity.setVisibility(dto.getVisibility() != null ? dto.getVisibility() : Visibility.PRIVATE);
        entity.setFeatured(Boolean.TRUE.equals(dto.getFeatured()));
        entity.setSkills(dto.getSkills());
        entity.setArchived(false);
        entity.setShareEnabled(false);
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);

        // Save initial rating if provided by admin
        if (dto.getRatingValue() != null) {
            PortfolioCertificateRating r = new PortfolioCertificateRating();
            r.setPortfolioCertificate(saved);
            r.setRatingValue(dto.getRatingValue());
            r.setReviewComment(dto.getReviewComment());
            r.setRatingDate(java.time.LocalDateTime.now());
            ratingRepository.save(r);
        }

        return toPortfolioCertificateDto(saved);
    }

    @Override
    public void deletePortfolioLogical(Long id) {
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        entity.setArchived(true);
        entity.setShareEnabled(false);
        entity.setShareToken(null);
        entity.setFeatured(false);
        portfolioCertificateRepository.save(entity);
    }

    @Override
    public PortfolioCertificateDto adminRestoreToPortfolio(Long id) {
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        entity.setArchived(false);
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    public PortfolioCertificateDto adminUpdateMetadata(Long id, AdminPortfolioUpdateDto dto) {
        PortfolioCertificate entity = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new PortfolioCertificateNotFoundException("Portfolio certificate not found"));
        entity.setVisibility(dto.getVisibility());
        entity.setFeatured(dto.getFeatured());
        entity.setArchived(dto.getArchived());
        entity.setSkills(dto.getSkills());
        // If archived or made private, revoke share and featured
        if (Visibility.PRIVATE.equals(dto.getVisibility()) || Boolean.TRUE.equals(dto.getArchived())) {
            entity.setShareEnabled(false);
            entity.setShareToken(null);
            if (Boolean.TRUE.equals(dto.getArchived())) {
                entity.setFeatured(false);
                entity.setVisibility(Visibility.PRIVATE);
            }
        }
        // Featured only allowed on active PUBLIC certificates
        if (Boolean.TRUE.equals(entity.getFeatured()) &&
                (!Visibility.PUBLIC.equals(entity.getVisibility()) || Boolean.TRUE.equals(entity.getArchived()))) {
            entity.setFeatured(false);
        }
        PortfolioCertificate saved = portfolioCertificateRepository.save(entity);
        return toPortfolioCertificateDto(saved);
    }

    @Override
    public Map<String, Object> getAdminStats() {
        List<PortfolioCertificate> all = portfolioCertificateRepository.findAll();
        long total = all.size();
        long active = all.stream().filter(p -> !Boolean.TRUE.equals(p.getArchived())).count();
        long archived = all.stream().filter(p -> Boolean.TRUE.equals(p.getArchived())).count();
        long publicCount = all.stream().filter(p -> Visibility.PUBLIC.equals(p.getVisibility()) && !Boolean.TRUE.equals(p.getArchived())).count();
        long featured = all.stream().filter(p -> Boolean.TRUE.equals(p.getFeatured()) && !Boolean.TRUE.equals(p.getArchived())).count();
        long activeShares = all.stream().filter(p -> Boolean.TRUE.equals(p.getShareEnabled())).count();
        long totalViews = all.stream().mapToLong(p -> accessLogService.countViews(p.getId())).sum();

        // Top 5 viewed certificates
        List<PortfolioCertificateDto> topViewed = all.stream()
                .map(this::toPortfolioCertificateDto)
                .sorted((a, b) -> Long.compare(b.getPublicViewCount() != null ? b.getPublicViewCount() : 0L, 
                                            a.getPublicViewCount() != null ? a.getPublicViewCount() : 0L))
                .limit(5)
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("active", active);
        stats.put("archived", archived);
        stats.put("public", publicCount);
        stats.put("featured", featured);
        stats.put("activeShares", activeShares);
        stats.put("totalViews", totalViews);
        stats.put("topViewed", topViewed);
        return stats;
    }

    private int calculateCompletenessScore(PortfolioCertificate entity) {
        int score = 40; // Base score for being in the portfolio
        if (entity.getLearnerName() != null && !entity.getLearnerName().trim().isEmpty()) score += 20;
        if (entity.getSkills() != null && !entity.getSkills().trim().isEmpty()) score += 20;
        if (Visibility.PUBLIC.equals(entity.getVisibility())) score += 10;
        if (Boolean.TRUE.equals(entity.getShareEnabled())) score += 10;
        return score;
    }

    private PortfolioCertificateDto toPortfolioCertificateDto(PortfolioCertificate entity) {
        PortfolioCertificateDto dto = new PortfolioCertificateDto();
        dto.setId(entity.getId());
        dto.setLearnerId(entity.getLearnerId());
        dto.setLearnerName(entity.getLearnerName());
        dto.setCertificateId(entity.getCertificateId());
        dto.setCertificateTitle(entity.getCertificateTitle());
        dto.setCourseTitle(entity.getCourseTitle());
        dto.setIssueDate(entity.getIssueDate());
        dto.setCertificateStatus(entity.getCertificateStatus());
        dto.setVisibility(entity.getVisibility());
        dto.setShareEnabled(entity.getShareEnabled());
        dto.setFeatured(entity.getFeatured());
        dto.setArchived(entity.getArchived());
        dto.setAddedAt(entity.getAddedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setSkills(entity.getSkills());
        dto.setCompletenessScore(calculateCompletenessScore(entity));
        dto.setPublicViewCount(accessLogService.countViews(entity.getId()));
        dto.setIsPaid(entity.getIsPaid());
        
        ratingRepository.findByPortfolioCertificateId(entity.getId()).ifPresent(r -> {
            dto.setLearnerRating(r.getRatingValue());
            dto.setReviewComment(r.getReviewComment());
        });

        return dto;
    }

    private CertificateDetailsDto toCertificateDetailsDto(PortfolioCertificate entity) {
        CertificateDetailsDto dto = new CertificateDetailsDto();
        dto.setId(entity.getId());
        dto.setLearnerId(entity.getLearnerId());
        dto.setLearnerName(entity.getLearnerName());
        dto.setCertificateId(entity.getCertificateId());
        dto.setCertificateTitle(entity.getCertificateTitle());
        dto.setCourseTitle(entity.getCourseTitle());
        dto.setIssueDate(entity.getIssueDate());
        dto.setCertificateStatus(entity.getCertificateStatus());
        dto.setVisibility(entity.getVisibility());
        dto.setShareEnabled(entity.getShareEnabled());
        dto.setShareToken(entity.getShareToken());
        dto.setFeatured(entity.getFeatured());
        dto.setArchived(entity.getArchived());
        dto.setAddedAt(entity.getAddedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        dto.setSkills(entity.getSkills());
        dto.setCompletenessScore(calculateCompletenessScore(entity));
        dto.setIsPaid(entity.getIsPaid());
        return dto;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void markAsPaid(Long id) {
        PortfolioCertificate pc = portfolioCertificateRepository.findById(id)
                .orElseThrow(() -> new tn.esprit.portfolio.core.exception.ResourceNotFoundException("Entry not found"));
        pc.setIsPaid(true);
        portfolioCertificateRepository.save(pc);
    }
}
