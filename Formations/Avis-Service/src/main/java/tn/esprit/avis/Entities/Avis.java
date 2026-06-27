package tn.esprit.avis.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "avis")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Avis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private Long formationId;

    @NotNull
    @Email
    @Column(nullable = false)
    private String studentEmail;

    @NotBlank
    @Column(nullable = false)
    private String studentName;

    @NotNull
    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private Integer rating;

    @NotBlank
    @Column(nullable = false, length = 1000)
    private String comment;

    private LocalDateTime createdAt;

    @Column(length = 1000)
    private String reponse;

    @Column(nullable = true)
    @Builder.Default
    private Integer likes = 0;

    @Column(nullable = true)
    @Builder.Default
    private Integer dislikes = 0;

    @Transient
    @Builder.Default
    private Boolean hasTopReviewerBadge = false;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
