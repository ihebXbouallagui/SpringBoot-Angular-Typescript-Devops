package hackathon.gestion.hackathon.repository;

import hackathon.gestion.hackathon.model.Defi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DefiRepository extends JpaRepository<Defi, Long> {

	@Query("SELECT d FROM Defi d WHERE d.hackathon.id_hackathon = :hackathonId")
	List<Defi> findByHackathonId(@Param("hackathonId") Long hackathonId);

}
