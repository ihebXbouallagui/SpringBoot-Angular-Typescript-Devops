package tn.esprit.training.Entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "quiz_attempts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Remplacer User par un simple ID pour l'instant
    @Column(name = "user_id")
    private Long userId;  // 👈 Utiliser Long au lieu de User

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    private Integer score;

    @Builder.Default
    private Boolean passed = false;

    @Builder.Default
    private Integer attemptNumber = 1;

    @ElementCollection
    @CollectionTable(name = "quiz_answers",
            joinColumns = @JoinColumn(name = "attempt_id"))
    @MapKeyColumn(name = "question_id")
    @Column(name = "choice_id")
    @Builder.Default
    private Map<Long, Long> answers = new HashMap<>();

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    public void prePersist() {
        if (startedAt == null) {
            startedAt = LocalDateTime.now();
        }
    }
}