package com.easylearning.trainingpack.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentPackResponse {

    private Long idContentPack;
    private Long idTrainingPack;
    private Long idFormation;
    private Long idCertification;
    private String descriptionContent;
}
