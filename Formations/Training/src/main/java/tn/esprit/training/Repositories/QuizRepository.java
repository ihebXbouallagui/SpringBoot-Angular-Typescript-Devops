package tn.esprit.training.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.training.Entities.Quiz;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByModuleId(Long moduleId);

    List<Quiz> findByModuleIdAndIsPublishedTrue(Long moduleId);

    @Query("SELECT q FROM Quiz q WHERE q.module.formation.id = :formationId")
    List<Quiz> findByFormationId(@Param("formationId") Long formationId);

    @Query("SELECT COUNT(q) FROM Quiz q WHERE q.module.id = :moduleId")
    long countByModuleId(@Param("moduleId") Long moduleId);
}