package com.easylearning.trainingpack.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentPackRequest {

    @NotNull(message = "L'id du training pack est obligatoire")
    private Long idTrainingPack;

    private Long idFormation;
    private Long idCertification;
    private String descriptionContent;
}
