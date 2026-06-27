package tn.esprit.blogservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCommentRequest {

    @NotNull(message = "L'identifiant de l'auteur est obligatoire")
    @Positive(message = "L'identifiant de l'auteur doit être un nombre positif")
    private Long authorId;

    @NotBlank(message = "Le contenu du commentaire ne peut pas être vide")
    @Size(min = 1, max = 2000, message = "Le commentaire doit contenir entre 1 et 2000 caractères")
    private String content;

    @NotNull(message = "L'identifiant du post est obligatoire")
    @Positive(message = "L'identifiant du post doit être un nombre positif")
    private Long postId;
}
