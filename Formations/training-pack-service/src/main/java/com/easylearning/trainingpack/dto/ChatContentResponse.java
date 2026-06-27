package com.easylearning.trainingpack.dto;

import com.easylearning.trainingpack.entity.Sender;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatContentResponse {
    private Long idMessage;
    private Long idConversation;
    private Sender senderMessage;
    private String messageText;
    private LocalDateTime timestamp;
}
