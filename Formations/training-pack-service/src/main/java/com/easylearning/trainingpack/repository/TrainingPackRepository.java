package com.easylearning.trainingpack.repository;

import com.easylearning.trainingpack.entity.TrainingPack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TrainingPackRepository extends JpaRepository<TrainingPack, Long> {

    List<TrainingPack> findByTitlePackContainingIgnoreCase(String titlePack);
    
    List<TrainingPack> findByExpireDateBefore(LocalDateTime dateTime);
}
