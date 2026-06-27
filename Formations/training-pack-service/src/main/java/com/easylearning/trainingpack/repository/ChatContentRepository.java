package com.easylearning.trainingpack.repository;

import com.easylearning.trainingpack.entity.ChatContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatContentRepository extends JpaRepository<ChatContent, Long> {
    List<ChatContent> findByChatConversation_IdConversationOrderByTimestampAsc(Long idConversation);
}
