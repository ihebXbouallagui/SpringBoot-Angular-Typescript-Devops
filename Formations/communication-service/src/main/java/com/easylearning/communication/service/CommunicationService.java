package com.easylearning.communication.service;

import com.easylearning.communication.dto.CommunicationRequest;
import com.easylearning.communication.dto.CommunicationResponse;
import com.easylearning.communication.entity.Communication.CommunicationType;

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
