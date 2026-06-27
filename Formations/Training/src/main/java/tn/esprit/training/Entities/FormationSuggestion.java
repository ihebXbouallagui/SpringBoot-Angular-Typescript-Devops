package tn.esprit.training.Entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "formation_suggestions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormationSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private String level;

    private Double price;

    @Column(length = 1000)
    private String reasons;

    @Column(length = 1000)
    private String prerequisites;

    @Column(nullable = false)
    private String clientName;

    @Column(nullable = false)
    private String clientEmail;

    private String clientPhone;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    private SuggestionStatus status = SuggestionStatus.PENDING;

    @Column(length = 1000)
    private String adminComment;

    private LocalDateTime suggestedAt;
    private LocalDateTime processedAt;

    @OneToOne
    @JoinColumn(name = "created_formation_id")
    private Formation createdFormation;

    @PrePersist
    public void prePersist() {
        suggestedAt = LocalDateTime.now();
    }
}