package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class NoteCreateDto {
    
    @NotBlank(message = "Le contenu de la note est obligatoire")
    @Size(max = 2000, message = "La note ne peut pas dépasser 2000 caractères")
    private String content;

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
