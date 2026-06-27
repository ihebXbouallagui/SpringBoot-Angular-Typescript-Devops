package tn.esprit.microservice.joboffer1.entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
public class JobOffer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idJoboffer;
    private String nameJoboffer;
    private String descriptionOffer;
    private String contratTypeoffer;
    private String offerSalary;
    private Date offerDate;
    private Date deadlineOffer;
    private String skillsOffer;
    private Long postulationNumber;
    private Boolean salaryIncreased = false;
    private String originalSalary;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private OfferStatus offerStatus;

    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties("jobOffers")
    private Company company;

}
