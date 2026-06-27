package tn.esprit.training.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "formations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Formation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String description;

    @NotBlank
    @Column(nullable = false)
    private String level;

    @NotNull
    @Column(nullable = false)
    private Double price;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ✅ IMPORTANT
    @Builder.Default
    @OneToMany(mappedBy = "formation",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    @JsonIgnore
    private List<TrainingModule> modules = new ArrayList<>();


    // ✅ Méthodes utilitaires (IMPORTANT POUR CASCADE)
    public void addModule(TrainingModule module) {
        modules.add(module);
        module.setFormation(this);
    }

    public void removeModule(TrainingModule module) {
        modules.remove(module);
        module.setFormation(null);
    }

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}