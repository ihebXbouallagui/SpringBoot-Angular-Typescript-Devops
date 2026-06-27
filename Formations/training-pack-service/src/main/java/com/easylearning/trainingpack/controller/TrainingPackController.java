package com.easylearning.trainingpack.controller;

import com.easylearning.trainingpack.dto.TrainingPackRequest;
import com.easylearning.trainingpack.dto.TrainingPackResponse;
import com.easylearning.trainingpack.repository.TrainingPackRepository;
import com.easylearning.trainingpack.service.TrainingPackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/training-packs")
@RequiredArgsConstructor

public class TrainingPackController {

    private final TrainingPackService trainingPackService;
    private final TrainingPackRepository trainingPackRepository;

    @GetMapping
    public ResponseEntity<List<TrainingPackResponse>> findAll() {
        return ResponseEntity.ok(trainingPackService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingPackResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(trainingPackService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TrainingPackResponse> create(@Valid @RequestBody TrainingPackRequest request) {
        TrainingPackResponse response = trainingPackService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrainingPackResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody TrainingPackRequest request) {
        return ResponseEntity.ok(trainingPackService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        trainingPackService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/check-expired")
    public ResponseEntity<Map<String, Object>> checkExpired() {
        LocalDateTime now = LocalDateTime.now();
        var expiredPacks = trainingPackRepository.findByExpireDateBefore(now);
        
        Map<String, Object> result = new HashMap<>();
        result.put("currentTime", now);
        result.put("expiredCount", expiredPacks.size());
        result.put("expiredPacks", expiredPacks.stream()
            .map(pack -> Map.of(
                "id", pack.getIdTrainingPack(),
                "title", pack.getTitlePack(),
                "expireDate", pack.getExpireDate() != null ? pack.getExpireDate().toString() : "null"
            ))
            .toList());
        
        return ResponseEntity.ok(result);
    }
}
