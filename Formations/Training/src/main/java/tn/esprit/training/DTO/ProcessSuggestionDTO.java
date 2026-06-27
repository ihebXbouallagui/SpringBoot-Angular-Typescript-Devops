package tn.esprit.training.DTO;

import lombok.Data;
import tn.esprit.training.Entities.SuggestionStatus;

@Data
public class ProcessSuggestionDTO {
    private SuggestionStatus status;
    private String adminComment;
    private Long createdFormationId;
}