package com.easylearning.trainingpack.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DirectMessageDTO {

    private Long idMessage;
    private Long senderId;
    private Long receiverId;
    private String messageText;
    private String attachmentUrl;
    private String attachmentType;
    private String attachmentName;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    
    @JsonProperty("isRead")
    private Boolean isRead;
    
    private Boolean deletedBySender;
    private Boolean deletedByReceiver;
    private Boolean deletedForEveryone;
    private LocalDateTime deletedAt;
    
    private String senderName;
    private String receiverName;
}
