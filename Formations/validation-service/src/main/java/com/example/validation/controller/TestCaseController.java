// src/main/java/com/example/validation/controller/TestCaseController.java
package com.example.validation.controller;

import com.example.validation.model.TestCase;
import com.example.validation.service.TestCaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/testcases")
public class TestCaseController {

    @Autowired
    private TestCaseService testCaseService;

    @PostMapping
    public ResponseEntity<TestCase> create(@RequestBody TestCase testCase) {
       System.out.println("TESTCASE RECU: " + testCase);
        return ResponseEntity.ok(testCaseService.createTestCase(testCase));
    }

    @GetMapping
    public ResponseEntity<List<TestCase>> getAll() {
        return ResponseEntity.ok(testCaseService.getAll());
    }

    @GetMapping("/defi/{defiId}")
    public ResponseEntity<List<TestCase>> getByDefiId(@PathVariable Long defiId) {
        return ResponseEntity.ok(testCaseService.getTestCasesByDefiId(defiId));
    }
}