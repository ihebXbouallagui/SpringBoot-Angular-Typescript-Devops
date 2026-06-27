package hackathon.gestion.hackathon.model;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hackathon")
@Data
@NoArgsConstructor
public class Hackathon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_hackathon;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private String reward;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private HackathonType type = HackathonType.INDIV;

    @OneToMany(mappedBy = "hackathon", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Defi> defis;

    @OneToMany(mappedBy = "hackathon", cascade = CascadeType.ALL)
    private List<Inscription> inscriptions;

    @OneToMany(mappedBy = "hackathon", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "hackathon-equipes")
    private List<Equipe> equipes;
}
