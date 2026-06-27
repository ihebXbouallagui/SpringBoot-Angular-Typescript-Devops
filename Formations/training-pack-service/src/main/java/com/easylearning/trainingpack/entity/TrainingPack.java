package com.easylearning.trainingpack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "training_pack")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingPack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_training_pack")
    private Long idTrainingPack;

    @NotBlank(message = "Le titre du pack est obligatoire")
    @Column(name = "title_pack", nullable = false)
    private String titlePack;

    @Column(name = "description_pack", columnDefinition = "TEXT")
    private String descriptionPack;

    @Column(name = "created_dateP")
    private LocalDateTime createdDateP;

    @Column(name = "expire_date")
    private LocalDateTime expireDate;

    @OneToMany(mappedBy = "trainingPack", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ContentPack> contentPacks = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdDateP = LocalDateTime.now();
    }
}
