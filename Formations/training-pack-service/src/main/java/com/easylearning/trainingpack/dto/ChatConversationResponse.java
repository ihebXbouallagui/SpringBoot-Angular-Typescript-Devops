package com.easylearning.trainingpack.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatConversationResponse {
    private Long idConversation;
    private Long idUser;
    private String title;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private List<ChatContentResponse> messages;
}
