package tn.esprit.training.DTO;

import lombok.Data;

@Data
public class ChoiceDTO {
    private Long id;
    private String text;
    private Boolean isCorrect; // Sera null pour les clients
}