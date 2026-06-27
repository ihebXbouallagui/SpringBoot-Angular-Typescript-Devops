package tn.esprit.blogservice.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import tn.esprit.blogservice.entity.enums.ReactionType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateReactionRequest {

    @NotNull(message = "Le type de réaction est obligatoire")
    private ReactionType type;
}