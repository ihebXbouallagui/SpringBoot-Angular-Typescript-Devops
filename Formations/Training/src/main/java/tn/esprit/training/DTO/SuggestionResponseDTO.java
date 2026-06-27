package tn.esprit.training.DTO;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SuggestionResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String level;
    private Double price;
    private String reasons;
    private String prerequisites;
    private String clientName;
    private String clientEmail;
    private String clientPhone;
    private String status;
    private String adminComment;
    private LocalDateTime suggestedAt;
    private LocalDateTime processedAt;
    private FormationSummaryDTO createdFormation;
}