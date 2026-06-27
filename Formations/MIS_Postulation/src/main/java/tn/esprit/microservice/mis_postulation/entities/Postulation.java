package tn.esprit.microservice.mis_postulation.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Postulation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPostulation;
    
    private String nameEtudiantP;
    private String cvEtudiantP;
    private String coverLetterP;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date datePostulation;
    
    private Long jobOfferId; // Référence à l'offre d'emploi
}
