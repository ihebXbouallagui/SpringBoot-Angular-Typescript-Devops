package com.easylearning.communication.service.impl;

import com.easylearning.communication.dto.CommunicationRequest;
import com.easylearning.communication.dto.CommunicationResponse;
import com.easylearning.communication.entity.Communication;
import com.easylearning.communication.entity.Communication.CommunicationType;
import com.easylearning.communication.exception.ResourceNotFoundException;
import com.easylearning.communication.repository.CommunicationRepository;
import com.easylearning.communication.service.CommunicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CommunicationServiceImpl implements CommunicationService {

    private final CommunicationRepository communicationRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CommunicationResponse> findAll() {
        return communicationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CommunicationResponse findById(Long id) {
        Communication communication = communicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Communication non trouvée avec l'ID: " + id));
        return mapToResponse(communication);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommunicationResponse> findByType(CommunicationType type) {
        return communicationRepository.findByType(type).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommunicationResponse> findUnread() {
        return communicationRepository.findByIsReadFalseOrderByCreatedAtDesc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CommunicationResponse create(CommunicationRequest request) {
        Communication communication = Communication.builder()
                .subject(request.getSubject())
                .message(request.getMessage())
                .senderName(request.getSenderName())
                .senderEmail(request.getSenderEmail())
                .userId(request.getUserId())
                .userFullName(request.getUserFullName())
                .type(request.getType() != null ? request.getType() : CommunicationType.MESSAGE)
                .isRead(false)
                .build();

        Communication saved = communicationRepository.save(communication);
        log.info("Communication créée avec l'ID: {}", saved.getIdCommunication());
        return mapToResponse(saved);
    }

    @Override
    public CommunicationResponse update(Long id, CommunicationRequest request) {
        Communication communication = communicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Communication non trouvée avec l'ID: " + id));

        communication.setSubject(request.getSubject());
        communication.setMessage(request.getMessage());
        communication.setSenderName(request.getSenderName());
        communication.setSenderEmail(request.getSenderEmail());
        communication.setUserId(request.getUserId());
        communication.setUserFullName(request.getUserFullName());
        if (request.getType() != null) {
            communication.setType(request.getType());
        }

        Communication updated = communicationRepository.save(communication);
        log.info("Communication mise à jour avec l'ID: {}", updated.getIdCommunication());
        return mapToResponse(updated);
    }

    @Override
    public CommunicationResponse markAsRead(Long id) {
        Communication communication = communicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Communication non trouvée avec l'ID: " + id));

        communication.setIsRead(true);
        Communication updated = communicationRepository.save(communication);
        log.info("Communication marquée comme lue avec l'ID: {}", updated.getIdCommunication());
        return mapToResponse(updated);
    }

    @Override
    public void deleteById(Long id) {
        if (!communicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Communication non trouvée avec l'ID: " + id);
        }
        communicationRepository.deleteById(id);
        log.info("Communication supprimée avec l'ID: {}", id);
    }

    private CommunicationResponse mapToResponse(Communication communication) {
        return CommunicationResponse.builder()
                .idCommunication(communication.getIdCommunication())
                .subject(communication.getSubject())
                .message(communication.getMessage())
                .senderName(communication.getSenderName())
                .senderEmail(communication.getSenderEmail())
                .userId(communication.getUserId())
                .userFullName(communication.getUserFullName())
                .type(communication.getType())
                .isRead(communication.getIsRead())
                .createdAt(communication.getCreatedAt())
                .build();
    }
}
