package com.easylearning.trainingpack.repository;

import com.easylearning.trainingpack.entity.DirectMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {

    // Get messages between two users (conversation)
    @Query("SELECT m FROM DirectMessage m WHERE " +
           "((m.senderId = :userId1 AND m.receiverId = :userId2) OR " +
           "(m.senderId = :userId2 AND m.receiverId = :userId1)) " +
           "ORDER BY m.sentAt ASC")
    List<DirectMessage> findConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    // Get all messages sent to a user
    List<DirectMessage> findByReceiverIdOrderBySentAtDesc(Long receiverId);

    // Get all messages sent by a user
    List<DirectMessage> findBySenderIdOrderBySentAtDesc(Long senderId);

    // Get unread messages for a user
    @Query("SELECT m FROM DirectMessage m WHERE m.receiverId = :userId AND m.isRead = false ORDER BY m.sentAt DESC")
    List<DirectMessage> findUnreadMessages(@Param("userId") Long userId);

    // Count unread messages
    @Query("SELECT COUNT(m) FROM DirectMessage m WHERE m.receiverId = :userId AND m.isRead = false")
    Long countUnreadMessages(@Param("userId") Long userId);
}
