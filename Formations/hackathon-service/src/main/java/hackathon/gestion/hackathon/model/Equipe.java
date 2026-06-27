package hackathon.gestion.hackathon.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "equipe")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_equipe;

    @Column(nullable = false)
    private String nom;

    /**
     * Code unique à 4 chiffres pour rejoindre l'équipe.
     */
    @Column(unique = true, length = 4)
    private String teamCode;

    /**
     * Hackathon auquel appartient cette équipe.
     */
    @ManyToOne
    @JoinColumn(name = "hackathon_id", nullable = false)
    @JsonBackReference(value = "hackathon-equipes")
    private Hackathon hackathon;

    /**
     * Chef d'équipe — référence l'id du User leader.
     * Stocké comme simple Long pour éviter une dépendance circulaire
     * et rester cohérent avec le pattern existant (id_user dans Inscription).
     */
    @Column(nullable = false)
    private Long leader_id;

    /**
     * Membres de l'équipe.
     * La contrainte unique sur equipe_id dans User garantit
     * qu'un user ne peut appartenir qu'à une seule équipe.
     */
    @OneToMany(mappedBy = "equipe", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "equipe-members")
    private List<User> membres;
}
