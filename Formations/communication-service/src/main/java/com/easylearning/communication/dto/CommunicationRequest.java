package com.easylearning.communication.dto;

import com.easylearning.communication.entity.Communication.CommunicationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunicationRequest {

    @NotBlank(message = "Le sujet est obligatoire")
    private String subject;

    @NotBlank(message = "Le message est obligatoire")
    private String message;

    private String senderName;

    @Email(message = "Email invalide")
    private String senderEmail;

    private Long userId;

    private String userFullName;

    private CommunicationType type;
}
