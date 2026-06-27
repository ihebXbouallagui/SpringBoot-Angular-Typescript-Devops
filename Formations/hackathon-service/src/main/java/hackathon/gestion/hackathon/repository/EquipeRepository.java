package hackathon.gestion.hackathon.repository;

import hackathon.gestion.hackathon.model.Equipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    @Query("SELECT e FROM Equipe e WHERE e.hackathon.id_hackathon = :hackathonId")
    List<Equipe> findByHackathonId(@Param("hackathonId") Long hackathonId);

    @Query("SELECT e FROM Equipe e WHERE e.teamCode = :teamCode")
    Optional<Equipe> findByTeamCode(@Param("teamCode") String teamCode);
}
