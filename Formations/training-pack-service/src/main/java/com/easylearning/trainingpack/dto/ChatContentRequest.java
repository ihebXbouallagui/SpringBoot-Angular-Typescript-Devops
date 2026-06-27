package com.easylearning.trainingpack.dto;

import com.easylearning.trainingpack.entity.Sender;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatContentRequest {
    private String messageText;
    private Sender senderMessage;
}
