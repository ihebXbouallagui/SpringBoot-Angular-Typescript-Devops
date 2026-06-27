package tn.esprit.avis.Repositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.avis.Entities.Avis;

import java.util.List;

@Repository
public interface AvisRepository extends JpaRepository<Avis, Long> {
    List<Avis> findByFormationIdOrderByCreatedAtDesc(Long formationId);

    @Query("SELECT SUM(a.likes) FROM Avis a WHERE a.studentEmail = :email")
    Integer sumLikesByStudentEmail(@Param("email") String email);
}
