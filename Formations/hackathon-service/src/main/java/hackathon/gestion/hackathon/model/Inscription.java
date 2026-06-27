package hackathon.gestion.hackathon.model;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.*;


@Entity 
@Table(name = "inscription")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Inscription {
     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_inscription;

    private Long id_user ;

    @ManyToOne
    @JoinColumn(name="id_hackathon", nullable=false)
    @JsonBackReference
    private Hackathon hackathon ;
    
}
