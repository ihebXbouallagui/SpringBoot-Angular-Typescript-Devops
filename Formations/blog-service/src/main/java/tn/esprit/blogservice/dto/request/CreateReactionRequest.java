package tn.esprit.blogservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import tn.esprit.blogservice.entity.enums.ReactionType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReactionRequest {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    @Positive(message = "L'identifiant de l'utilisateur doit être un nombre positif")
    private Long userId;

    @NotNull(message = "Le type de réaction est obligatoire")
    private ReactionType type;

    @NotNull(message = "L'identifiant du post est obligatoire")
    @Positive(message = "L'identifiant du post doit être un nombre positif")
    private Long postId;
}
