package com.easylearning.trainingpack.controller;

import com.easylearning.trainingpack.dto.DirectMessageDTO;
import com.easylearning.trainingpack.service.DirectMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor

public class DirectMessageController {

    private final DirectMessageService directMessageService;

    @PostMapping("/send")
    public ResponseEntity<DirectMessageDTO> sendMessage(
            @RequestParam Long senderId,
            @RequestParam Long receiverId,
            @RequestParam String messageText,
            @RequestParam String senderName,
            @RequestParam String receiverName) {
        
        DirectMessageDTO message = directMessageService.sendMessage(senderId, receiverId, messageText, senderName, receiverName);
        return ResponseEntity.status(HttpStatus.CREATED).body(message);
    }

    @GetMapping("/conversation")
    public ResponseEntity<List<DirectMessageDTO>> getConversation(
            @RequestParam Long userId1,
            @RequestParam Long userId2) {
        
        List<DirectMessageDTO> messages = directMessageService.getConversation(userId1, userId2);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/received/{userId}")
    public ResponseEntity<List<DirectMessageDTO>> getReceivedMessages(@PathVariable Long userId) {
        List<DirectMessageDTO> messages = directMessageService.getReceivedMessages(userId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/sent/{userId}")
    public ResponseEntity<List<DirectMessageDTO>> getSentMessages(@PathVariable Long userId) {
        List<DirectMessageDTO> messages = directMessageService.getSentMessages(userId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<DirectMessageDTO>> getUnreadMessages(@PathVariable Long userId) {
        List<DirectMessageDTO> messages = directMessageService.getUnreadMessages(userId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/unread-count/{userId}")
    public ResponseEntity<Map<String, Long>> countUnreadMessages(@PathVariable Long userId) {
        Long count = directMessageService.countUnreadMessages(userId);
        Map<String, Long> response = new HashMap<>();
        response.put("unreadCount", count);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{messageId}/read")
    public ResponseEntity<DirectMessageDTO> markAsRead(@PathVariable Long messageId) {
        DirectMessageDTO message = directMessageService.markAsRead(messageId);
        return ResponseEntity.ok(message);
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> deleteMessage(@PathVariable Long messageId) {
        directMessageService.deleteMessage(messageId);
        return ResponseEntity.noContent().build();
    }
}
