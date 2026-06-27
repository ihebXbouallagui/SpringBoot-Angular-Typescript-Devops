package com.easylearning.trainingpack.dto;

import com.easylearning.trainingpack.entity.Communication.CommunicationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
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
