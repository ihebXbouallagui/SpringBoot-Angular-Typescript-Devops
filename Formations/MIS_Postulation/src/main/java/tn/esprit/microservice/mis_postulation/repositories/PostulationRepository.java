package tn.esprit.microservice.mis_postulation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.microservice.mis_postulation.entities.Postulation;

import java.util.List;

@Repository
public interface PostulationRepository extends JpaRepository<Postulation, Long> {
    List<Postulation> findByJobOfferId(Long jobOfferId);
}
