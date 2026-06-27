package com.easylearning.communication.repository;

import com.easylearning.communication.entity.Communication;
import com.easylearning.communication.entity.Communication.CommunicationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunicationRepository extends JpaRepository<Communication, Long> {
    
    List<Communication> findByType(CommunicationType type);
    
    List<Communication> findByIsReadFalseOrderByCreatedAtDesc();
    
    List<Communication> findAllByOrderByCreatedAtDesc();
}
