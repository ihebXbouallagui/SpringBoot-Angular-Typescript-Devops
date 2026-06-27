package com.easylearning.trainingpack.repository;

import com.easylearning.trainingpack.entity.ContentPack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContentPackRepository extends JpaRepository<ContentPack, Long> {

    List<ContentPack> findByTrainingPack_IdTrainingPack(Long idTrainingPack);
    List<ContentPack> findByIdFormation(Long idFormation);
    List<ContentPack> findByIdCertification(Long idCertification);
}
