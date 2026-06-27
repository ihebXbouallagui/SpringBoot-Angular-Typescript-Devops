package hackathon.gestion.hackathon.repository;

import hackathon.gestion.hackathon.model.Hackathon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HackathonRepository extends JpaRepository<Hackathon, Long> {
    
}
