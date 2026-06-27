package tn.esprit.training.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.training.Entities.TrainingModule;

import java.util.List;

@Repository
public interface  ModuleRepository extends JpaRepository<TrainingModule, Long> {

    List<TrainingModule> findByFormationId(Long formationId);
}
