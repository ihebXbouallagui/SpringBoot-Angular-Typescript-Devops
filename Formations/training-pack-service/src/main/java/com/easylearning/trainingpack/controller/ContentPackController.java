package com.easylearning.trainingpack.controller;

import com.easylearning.trainingpack.dto.ContentPackRequest;
import com.easylearning.trainingpack.dto.ContentPackResponse;
import com.easylearning.trainingpack.service.ContentPackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/content-packs")
@RequiredArgsConstructor

public class ContentPackController {

    private final ContentPackService contentPackService;

    @GetMapping
    public ResponseEntity<List<ContentPackResponse>> findAll() {
        return ResponseEntity.ok(contentPackService.findAll());
    }

    @GetMapping("/by-training-pack/{idTrainingPack}")
    public ResponseEntity<List<ContentPackResponse>> findByTrainingPackId(@PathVariable Long idTrainingPack) {
        return ResponseEntity.ok(contentPackService.findByTrainingPackId(idTrainingPack));
    }

    @GetMapping("/by-formation/{idFormation}")
    public ResponseEntity<List<ContentPackResponse>> findByFormationId(@PathVariable Long idFormation) {
        return ResponseEntity.ok(contentPackService.findByFormationId(idFormation));
    }

    @GetMapping("/by-certification/{idCertification}")
    public ResponseEntity<List<ContentPackResponse>> findByCertificationId(@PathVariable Long idCertification) {
        return ResponseEntity.ok(contentPackService.findByCertificationId(idCertification));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContentPackResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(contentPackService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ContentPackResponse> create(@Valid @RequestBody ContentPackRequest request) {
        ContentPackResponse response = contentPackService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContentPackResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ContentPackRequest request) {
        return ResponseEntity.ok(contentPackService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contentPackService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
