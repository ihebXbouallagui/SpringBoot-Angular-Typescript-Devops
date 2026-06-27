package hackathon.gestion.hackathon.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.*;    
@Entity
@Table(name = "defi")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Defi {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_defi;
    @ManyToOne
    @JoinColumn(name = "id_hackathon", nullable = false)
    @JsonBackReference
    private Hackathon hackathon;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String difficulty; // facile, moyen, hard
 
    @Column(nullable = false)
    private int scoreMax;    
}
