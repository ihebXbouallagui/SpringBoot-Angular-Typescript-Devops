package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Entities.FormationSuggestion;
import tn.esprit.training.Entities.SuggestionStatus;
import tn.esprit.training.DTO.*;
import tn.esprit.training.Repositories.FormationSuggestionRepository;
import tn.esprit.training.Repositories.FormationRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestionService {

    private final FormationSuggestionRepository suggestionRepository;
    private final FormationRepository formationRepository;
    private final EmailService emailService;

    @Transactional
    public SuggestionResponseDTO createSuggestion(SuggestionDTO suggestionDTO) {
        String title = suggestionDTO.getTitle();
        if (title == null || title.trim().isEmpty()) {
            if (suggestionDTO.getReasons() != null && !suggestionDTO.getReasons().isEmpty()) {
                title = suggestionDTO.getReasons().length() > 50 
                    ? suggestionDTO.getReasons().substring(0, 47) + "..." 
                    : suggestionDTO.getReasons();
            } else {
                title = "Nouvelle suggestion de formation";
            }
        }

        FormationSuggestion suggestion = FormationSuggestion.builder()
                .title(title)
                .description(suggestionDTO.getDescription())
                .level(suggestionDTO.getLevel())
                .price(suggestionDTO.getPrice())
                .reasons(suggestionDTO.getReasons())
                .prerequisites(suggestionDTO.getPrerequisites())
                .clientName(suggestionDTO.getClientName())
                .clientEmail(suggestionDTO.getClientEmail())
                .clientPhone(suggestionDTO.getClientPhone())
                .status(SuggestionStatus.PENDING)
                .build();

        suggestion = suggestionRepository.save(suggestion);

        try {
            emailService.sendSuggestionConfirmation(suggestion);
            log.info("Email de confirmation envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email de confirmation: {}", e.getMessage());
        }

        return mapToDTO(suggestion);
    }

    public List<SuggestionResponseDTO> getAllSuggestions() {
        return suggestionRepository.findAllOrderedByPriority()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ✅ Méthode paginée
    public Page<SuggestionResponseDTO> getAllSuggestionsPaged(Pageable pageable) {
        return suggestionRepository.findAll(pageable)
                .map(this::mapToDTO);
    }

    public List<SuggestionResponseDTO> getPendingSuggestions() {
        return suggestionRepository.findByStatus(SuggestionStatus.PENDING)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public SuggestionResponseDTO getSuggestionById(Long id) {
        FormationSuggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion non trouvée avec l'id: " + id));
        return mapToDTO(suggestion);
    }

    @Transactional
    public SuggestionResponseDTO processSuggestion(Long id, ProcessSuggestionDTO processDTO) {
        FormationSuggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion non trouvée avec l'id: " + id));

        SuggestionStatus oldStatus = suggestion.getStatus();

        suggestion.setStatus(processDTO.getStatus());
        suggestion.setAdminComment(processDTO.getAdminComment());
        suggestion.setProcessedAt(LocalDateTime.now());

        if (processDTO.getCreatedFormationId() != null) {
            Formation formation = formationRepository.findById(processDTO.getCreatedFormationId())
                    .orElse(null);
            suggestion.setCreatedFormation(formation);
        }

        suggestion = suggestionRepository.save(suggestion);

        if (oldStatus != processDTO.getStatus()) {
            try {
                switch (processDTO.getStatus()) {
                    case APPROVED:
                        emailService.sendApprovedNotification(suggestion);
                        break;
                    case REJECTED:
                        emailService.sendRejectedNotification(suggestion);
                        break;
                    case IN_PROGRESS:
                        emailService.sendInProgressNotification(suggestion);
                        break;
                    case IMPLEMENTED:
                        emailService.sendImplementedNotification(suggestion);
                        break;
                    default:
                        break;
                }
                log.info("Email envoyé à {} (statut: {})",
                        suggestion.getClientEmail(), suggestion.getStatus());
            } catch (Exception e) {
                log.error("Erreur envoi email: {}", e.getMessage());
            }
        }

        return mapToDTO(suggestion);
    }

    @Transactional
    public void deleteSuggestion(Long id) {
        FormationSuggestion suggestion = suggestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion non trouvée avec l'id: " + id));
        suggestionRepository.delete(suggestion);
    }

    public List<SuggestionResponseDTO> searchByTitle(String title) {
        return suggestionRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<SuggestionResponseDTO> advancedSearchAndSort(
            String title, SuggestionStatus status, String clientName,
            String clientEmail, String sortField, String sortDirection) {

        if (sortField == null || sortField.isEmpty()) sortField = "date";
        if (sortDirection == null || sortDirection.isEmpty()) sortDirection = "desc";

        return suggestionRepository.searchAndSort(title, status, clientName, clientEmail, sortField, sortDirection)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<SuggestionResponseDTO> searchByDateRange(LocalDate startDate, LocalDate endDate) {
        return suggestionRepository.findByDateRangeOrderByDateDesc(startDate, endDate)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> getSuggestionStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", suggestionRepository.count());
        stats.put("pending", suggestionRepository.countPendingSuggestions());

        Map<String, Long> statusCount = new HashMap<>();
        List<Object[]> statusResults = suggestionRepository.countByStatus();
        for (Object[] result : statusResults) {
            SuggestionStatus status = (SuggestionStatus) result[0];
            Long count = (Long) result[1];
            statusCount.put(status.toString(), count);
        }
        stats.put("byStatus", statusCount);
        return stats;
    }

    public Map<String, Object> getAdvancedStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", suggestionRepository.count());
        stats.put("pending", suggestionRepository.countPendingSuggestions());

        Map<String, Long> statusCount = new HashMap<>();
        List<Object[]> statusResults = suggestionRepository.countByStatus();
        for (Object[] result : statusResults) {
            SuggestionStatus status = (SuggestionStatus) result[0];
            Long count = (Long) result[1];
            statusCount.put(status.toString(), count);
        }
        stats.put("byStatus", statusCount);

        Map<String, Long> dailyCount = new HashMap<>();
        List<Object[]> dailyResults = suggestionRepository.countByDay();
        for (Object[] result : dailyResults) {
            java.sql.Date date = (java.sql.Date) result[0];
            Long count = (Long) result[1];
            dailyCount.put(date.toString(), count);
        }
        stats.put("byDay", dailyCount);
        return stats;
    }

    private SuggestionResponseDTO mapToDTO(FormationSuggestion suggestion) {
        SuggestionResponseDTO dto = new SuggestionResponseDTO();
        dto.setId(suggestion.getId());
        dto.setTitle(suggestion.getTitle());
        dto.setDescription(suggestion.getDescription());
        dto.setLevel(suggestion.getLevel());
        dto.setPrice(suggestion.getPrice());
        dto.setReasons(suggestion.getReasons());
        dto.setPrerequisites(suggestion.getPrerequisites());
        dto.setClientName(suggestion.getClientName());
        dto.setClientEmail(suggestion.getClientEmail());
        dto.setClientPhone(suggestion.getClientPhone());
        dto.setStatus(suggestion.getStatus() != null ? suggestion.getStatus().toString() : null);
        dto.setAdminComment(suggestion.getAdminComment());
        dto.setSuggestedAt(suggestion.getSuggestedAt());
        dto.setProcessedAt(suggestion.getProcessedAt());

        if (suggestion.getCreatedFormation() != null) {
            FormationSummaryDTO formationDTO = new FormationSummaryDTO();
            formationDTO.setId(suggestion.getCreatedFormation().getId());
            formationDTO.setTitle(suggestion.getCreatedFormation().getTitle());
            dto.setCreatedFormation(formationDTO);
        }

        return dto;
    }
}