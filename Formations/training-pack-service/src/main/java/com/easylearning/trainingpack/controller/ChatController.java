package com.easylearning.trainingpack.controller;

import com.easylearning.trainingpack.dto.ChatContentRequest;
import com.easylearning.trainingpack.dto.ChatContentResponse;
import com.easylearning.trainingpack.dto.ChatConversationResponse;
import com.easylearning.trainingpack.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat/conversations")
@RequiredArgsConstructor

public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatConversationResponse> startConversation(@RequestParam(defaultValue = "1") Long idUser) {
        ChatConversationResponse response = chatService.startConversation(idUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/user/{idUser}")
    public ResponseEntity<List<ChatConversationResponse>> getConversationsByUser(@PathVariable Long idUser) {
        return ResponseEntity.ok(chatService.getConversationsByUser(idUser));
    }

    @GetMapping("/{idConversation}/messages")
    public ResponseEntity<List<ChatContentResponse>> getMessages(@PathVariable Long idConversation) {
        return ResponseEntity.ok(chatService.getMessagesByConversation(idConversation));
    }

    @PostMapping("/{idConversation}/messages")
    public ResponseEntity<ChatContentResponse> addMessage(
            @PathVariable Long idConversation,
            @RequestBody ChatContentRequest request) {
        ChatContentResponse response = chatService.addMessage(idConversation, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{idConversation}")
    public ResponseEntity<Void> deleteConversation(@PathVariable Long idConversation) {
        chatService.deleteConversation(idConversation);
        return ResponseEntity.noContent().build();
    }
}
