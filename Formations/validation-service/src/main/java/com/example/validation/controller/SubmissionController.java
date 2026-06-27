// SubmissionController.java
package com.example.validation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {
    // Submission endpoints removed/disabled. Keep routes returning 410 for compatibility.

    @GetMapping
    public ResponseEntity<Void> getAll() { return ResponseEntity.status(410).build(); }

    @GetMapping("/{id}")
    public ResponseEntity<Void> getById(@PathVariable Long id) { return ResponseEntity.status(410).build(); }

    @PostMapping
    public ResponseEntity<Void> create() { return ResponseEntity.status(410).build(); }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id) { return ResponseEntity.status(410).build(); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) { return ResponseEntity.status(410).build(); }
}