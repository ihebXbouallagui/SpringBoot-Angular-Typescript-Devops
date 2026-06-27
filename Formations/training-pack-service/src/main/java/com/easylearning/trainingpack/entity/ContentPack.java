package com.easylearning.trainingpack.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "content_pack")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContentPack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_content_pack")
    private Long idContentPack;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_training_pack", nullable = false)
    private TrainingPack trainingPack;

    @Column(name = "id_formation")
    private Long idFormation;

    @Column(name = "id_certification")
    private Long idCertification;

    @Column(name = "description_content", columnDefinition = "TEXT")
    private String descriptionContent;
}
