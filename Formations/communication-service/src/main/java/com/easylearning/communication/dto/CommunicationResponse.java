package com.easylearning.communication.dto;

import com.easylearning.communication.entity.Communication.CommunicationType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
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
