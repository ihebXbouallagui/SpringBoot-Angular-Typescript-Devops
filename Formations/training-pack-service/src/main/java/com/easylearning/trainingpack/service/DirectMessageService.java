package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.DirectMessageDTO;
import com.easylearning.trainingpack.entity.DirectMessage;

import java.util.List;

public interface DirectMessageService {
    
    DirectMessageDTO sendMessage(Long senderId, Long receiverId, String messageText, String senderName, String receiverName);
    
    List<DirectMessageDTO> getConversation(Long userId1, Long userId2);
    
    List<DirectMessageDTO> getReceivedMessages(Long userId);
    
    List<DirectMessageDTO> getSentMessages(Long userId);
    
    List<DirectMessageDTO> getUnreadMessages(Long userId);
    
    DirectMessageDTO markAsRead(Long messageId);
    
    void deleteMessage(Long messageId);
    
    Long countUnreadMessages(Long userId);
}
