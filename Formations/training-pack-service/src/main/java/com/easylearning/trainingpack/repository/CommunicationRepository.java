package com.easylearning.trainingpack.repository;

import com.easylearning.trainingpack.entity.Communication;
import com.easylearning.trainingpack.entity.Communication.CommunicationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunicationRepository extends JpaRepository<Communication, Long> {
    
    List<Communication> findAllByOrderByCreatedAtDesc();
    
    List<Communication> findByType(CommunicationType type);
    
    List<Communication> findByIsReadFalseOrderByCreatedAtDesc();
}
