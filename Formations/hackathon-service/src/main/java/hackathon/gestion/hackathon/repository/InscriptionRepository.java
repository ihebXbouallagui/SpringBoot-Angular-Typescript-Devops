package hackathon.gestion.hackathon.repository;


import hackathon.gestion.hackathon.model.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;


public interface InscriptionRepository extends JpaRepository<Inscription, Long> {   
}