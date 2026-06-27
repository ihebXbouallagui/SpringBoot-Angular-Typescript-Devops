package com.easylearning.communication.controller;

import com.easylearning.communication.dto.CommunicationRequest;
import com.easylearning.communication.dto.CommunicationResponse;
import com.easylearning.communication.entity.Communication.CommunicationType;
import com.easylearning.communication.service.CommunicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/communications")
@RequiredArgsConstructor
public class CommunicationController {

    private final CommunicationService communicationService;

    @GetMapping
    public ResponseEntity<List<CommunicationResponse>> findAll() {
        return ResponseEntity.ok(communicationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommunicationResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(communicationService.findById(id));
    }

    @GetMapping("/by-type/{type}")
    public ResponseEntity<List<CommunicationResponse>> findByType(@PathVariable CommunicationType type) {
        return ResponseEntity.ok(communicationService.findByType(type));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<CommunicationResponse>> findUnread() {
        return ResponseEntity.ok(communicationService.findUnread());
    }

    @PostMapping
    public ResponseEntity<CommunicationResponse> create(@Valid @RequestBody CommunicationRequest request) {
        CommunicationResponse response = communicationService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommunicationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CommunicationRequest request) {
        return ResponseEntity.ok(communicationService.update(id, request));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<CommunicationResponse> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(communicationService.markAsRead(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        communicationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
