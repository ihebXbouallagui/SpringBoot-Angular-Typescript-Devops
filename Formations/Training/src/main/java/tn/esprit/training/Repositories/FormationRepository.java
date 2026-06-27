package tn.esprit.training.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.training.Entities.Formation;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {

    List<Formation> findByActiveTrue();

    List<Formation> findByLevel(String level);

    List<Formation> findByPriceLessThan(Double price);
}
