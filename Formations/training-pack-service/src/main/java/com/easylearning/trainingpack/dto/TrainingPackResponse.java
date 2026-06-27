package com.easylearning.trainingpack.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingPackResponse {

    private Long idTrainingPack;
    private String titlePack;
    private String descriptionPack;
    private LocalDateTime createdDateP;
    private LocalDateTime expireDate;
    private Integer contentCount;
    private String level;
}
