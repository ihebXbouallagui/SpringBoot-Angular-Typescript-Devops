// TestCaseService.java
package com.example.validation.service;

import com.example.validation.model.TestCase;
import com.example.validation.repository.TestCaseRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TestCaseService {
    private final TestCaseRepository testCaseRepository;
     @Autowired
    private RestTemplate restTemplate;

    // URL via API Gateway (redirige vers hackathon-service)
    private final String HACKATHON_URL = "http://localhost:8081/hackathons/defis/";

    public TestCaseService(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    public List<TestCase> getAll() { return testCaseRepository.findAll(); }
    public Optional<TestCase> getById(Long id) { return testCaseRepository.findById(id); }
    public TestCase createTestCase(TestCase testCase) {
        System.out.println("create service");
        // Vérifier si le défi existe
        if (!checkDefiExists(testCase.getDefiId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Défi avec id " + testCase.getDefiId() + " n'existe pas dans Hackathon service");
        }

        // Défauts côté serveur si certaines valeurs manquent
        if (testCase.getPoints() == null) {
            testCase.setPoints(0);
        }
        if (testCase.getIsHidden() == null) {
            testCase.setIsHidden(false);
        }

        return testCaseRepository.save(testCase);
    }
    public TestCase update(Long id, TestCase testCase) { testCase.setId(id); return testCaseRepository.save(testCase); }
    public void delete(Long id) { testCaseRepository.deleteById(id); }
    private boolean checkDefiExists(Long defiId) {
        try {
            // Si le défi n'existe pas, RestTemplate peut retourner null ou lancer une exception.
            Object resp = restTemplate.getForObject(HACKATHON_URL + defiId, Object.class);
            return resp != null;
        } catch (Exception e) {
            return false;
        }
    }
    public List<TestCase> getTestCasesByDefiId(Long defiId) {
        return testCaseRepository.findByDefiId(defiId);
    }
}