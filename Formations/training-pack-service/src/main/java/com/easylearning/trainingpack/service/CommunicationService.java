package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.CommunicationRequest;
import com.easylearning.trainingpack.dto.CommunicationResponse;
import com.easylearning.trainingpack.entity.Communication.CommunicationType;

import java.util.List;

public interface CommunicationService {
    
    List<CommunicationResponse> findAll();
    
    CommunicationResponse findById(Long id);
    
    List<CommunicationResponse> findByType(CommunicationType type);
    
    List<CommunicationResponse> findUnread();
    
    CommunicationResponse create(CommunicationRequest request);
    
    CommunicationResponse update(Long id, CommunicationRequest request);
    
    CommunicationResponse markAsRead(Long id);
    
    void deleteById(Long id);
}
