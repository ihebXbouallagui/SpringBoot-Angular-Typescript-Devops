package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.ChatContentRequest;
import com.easylearning.trainingpack.dto.ChatContentResponse;
import com.easylearning.trainingpack.dto.ChatConversationResponse;
import com.easylearning.trainingpack.entity.Sender;

import java.util.List;

public interface ChatService {
    
    ChatConversationResponse startConversation(Long idUser);
    
    List<ChatConversationResponse> getConversationsByUser(Long idUser);
    
    List<ChatContentResponse> getMessagesByConversation(Long idConversation);
    
    ChatContentResponse addMessage(Long idConversation, ChatContentRequest request);
    
    void deleteConversation(Long idConversation);
}
