package tn.esprit.training.DTO;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class SuggestionDTO {

    @NotBlank(message = "Le titre est requis")
    private String title;

    private String description;

    private String level;

    @Min(value = 0, message = "Le prix doit être positif")
    private Double price;

    private String reasons;

    private String prerequisites;

    @NotBlank(message = "Votre nom est requis")
    private String clientName;

    @Email(message = "Email invalide")
    @NotBlank(message = "Votre email est requis")
    private String clientEmail;

    // Dans SuggestionDTO.java
    @Pattern(regexp = "^[0-9]{8}$", message = "Le téléphone doit contenir 8 chiffres")
    private String clientPhone;
}