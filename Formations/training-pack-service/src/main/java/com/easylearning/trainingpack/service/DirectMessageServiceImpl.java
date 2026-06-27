package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.DirectMessageDTO;
import com.easylearning.trainingpack.entity.DirectMessage;
import com.easylearning.trainingpack.repository.DirectMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DirectMessageServiceImpl implements DirectMessageService {

    private final DirectMessageRepository directMessageRepository;

    @Override
    @Transactional
    public DirectMessageDTO sendMessage(Long senderId, Long receiverId, String messageText, String senderName, String receiverName) {
        DirectMessage message = DirectMessage.builder()
                .senderId(senderId)
                .receiverId(receiverId)
                .messageText(messageText)
                .senderName(senderName)
                .receiverName(receiverName)
                .isRead(false)
                .build();
        
        message = directMessageRepository.save(message);
        return toDTO(message);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessageDTO> getConversation(Long userId1, Long userId2) {
        return directMessageRepository.findConversation(userId1, userId2).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessageDTO> getReceivedMessages(Long userId) {
        return directMessageRepository.findByReceiverIdOrderBySentAtDesc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessageDTO> getSentMessages(Long userId) {
        return directMessageRepository.findBySenderIdOrderBySentAtDesc(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DirectMessageDTO> getUnreadMessages(Long userId) {
        return directMessageRepository.findUnreadMessages(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DirectMessageDTO markAsRead(Long messageId) {
        DirectMessage message = directMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("Message non trouvé"));
        
        message.setIsRead(true);
        message.setReadAt(LocalDateTime.now());
        message = directMessageRepository.save(message);
        
        return toDTO(message);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        if (!directMessageRepository.existsById(messageId)) {
            throw new RuntimeException("Message non trouvé");
        }
        directMessageRepository.deleteById(messageId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countUnreadMessages(Long userId) {
        return directMessageRepository.countUnreadMessages(userId);
    }

    private DirectMessageDTO toDTO(DirectMessage entity) {
        return DirectMessageDTO.builder()
                .idMessage(entity.getIdMessage())
                .senderId(entity.getSenderId())
                .receiverId(entity.getReceiverId())
                .messageText(entity.getMessageText())
                .sentAt(entity.getSentAt())
                .readAt(entity.getReadAt())
                .isRead(entity.getIsRead())
                .senderName(entity.getSenderName())
                .receiverName(entity.getReceiverName())
                .build();
    }
}
