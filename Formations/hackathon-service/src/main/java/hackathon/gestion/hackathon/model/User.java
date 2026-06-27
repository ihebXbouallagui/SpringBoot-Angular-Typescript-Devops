package hackathon.gestion.hackathon.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_user;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Un user appartient à au plus une équipe.
     * Note: La contrainte unique a été retirée car elle peut causer des conflits.
     */
    @ManyToOne
    @JoinColumn(name = "equipe_id")
    @JsonBackReference(value = "equipe-members")
    private Equipe equipe;
}
