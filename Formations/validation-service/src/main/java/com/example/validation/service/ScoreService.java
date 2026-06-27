// ScoreService.java
package com.example.validation.service;

import com.example.validation.model.Score;
import com.example.validation.repository.ScoreRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ScoreService {
    private final ScoreRepository scoreRepository;

    public ScoreService(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    public List<Score> getAll() { return scoreRepository.findAll(); }
    public Optional<Score> getById(Long id) { return scoreRepository.findById(id); }
    public Score create(Score score) { return scoreRepository.save(score); }
    public Score update(Long id, Score score) { score.setId(id); return scoreRepository.save(score); }
    public void delete(Long id) { scoreRepository.deleteById(id); }

    /**
     * Evaluate a run and persist score + status.
     * Accepts user/defi context and timeTaken + test results.
     * Only persists a Score when the run fully succeeds (all tests passed).
     */
    public Score evaluateRun(Long userId, Long defiId, String status, Integer timeTakenSeconds) {
        Score s = new Score();
        s.setUserId(userId);
        s.setDefiId(defiId);
        s.setTimeTakenSeconds(timeTakenSeconds != null ? timeTakenSeconds : 0);
        s.setStatus(status != null ? status : "failed");

        // If the run is validated (all tests passed), compute score based on time and persist.
        if ("validé".equalsIgnoreCase(s.getStatus()) || "valide".equalsIgnoreCase(s.getStatus()) || "validated".equalsIgnoreCase(s.getStatus())) {
            int maxTime = 300; // seconds
            int time = s.getTimeTakenSeconds() != null ? s.getTimeTakenSeconds() : 0;
            int computedScore = Math.max(0, maxTime - time); // faster => higher score
            // scale up to a reasonable range (e.g., 0-1000)
            int scaled = computedScore * 3; // max ~900
            if (scaled > 1000) scaled = 1000;
            s.setScore(scaled);
            return scoreRepository.save(s);
        }

        // do not persist partial/failed runs
        return null;
    }
}