package com.easylearning.communication.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "communication")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Communication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_communication")
    private Long idCommunication;

    @NotBlank(message = "Le sujet est obligatoire")
    @Column(name = "subject", nullable = false)
    private String subject;

    @NotBlank(message = "Le message est obligatoire")
    @Column(name = "message", columnDefinition = "TEXT", nullable = false)
    private String message;

    @Column(name = "sender_name")
    private String senderName;

    @Email(message = "Email invalide")
    @Column(name = "sender_email")
    private String senderEmail;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_full_name")
    private String userFullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @Builder.Default
    private CommunicationType type = CommunicationType.MESSAGE;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
        if (type == null) type = CommunicationType.MESSAGE;
    }

    public enum CommunicationType {
        ANNOUNCE,
        MESSAGE,
        ALERT
    }
}
