package com.easylearning.trainingpack.dto;

import com.easylearning.trainingpack.entity.Communication.CommunicationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunicationResponse {

    private Long idCommunication;
    private String subject;
    private String message;
    private String senderName;
    private String senderEmail;
    private Long userId;
    private String userFullName;
    private CommunicationType type;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
