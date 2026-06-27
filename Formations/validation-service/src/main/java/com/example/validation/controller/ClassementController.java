package com.example.validation.controller;

import com.example.validation.dto.LeaderboardRow;
import com.example.validation.model.Leaderboard;
import com.example.validation.model.Score;
import com.example.validation.repository.LeaderboardRepository;
import com.example.validation.repository.ScoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api")
public class ClassementController {

    private static final Logger log = LoggerFactory.getLogger(ClassementController.class);

    private final LeaderboardRepository leaderboardRepository;
    private final ScoreRepository scoreRepository;

    public ClassementController(LeaderboardRepository leaderboardRepository, ScoreRepository scoreRepository) {
        this.leaderboardRepository = leaderboardRepository;
        this.scoreRepository = scoreRepository;
    }

    @GetMapping("/classement/{hackathonId}")
    public ResponseEntity<List<LeaderboardRow>> getClassement(@PathVariable Long hackathonId) {
        try {
            List<Leaderboard> rows = leaderboardRepository.findByHackathonIdOrderByTotalScoreDesc(hackathonId);
            List<LeaderboardRow> out = new ArrayList<>();
            for (Leaderboard lb : rows) {
                Long userId = lb.getUserId();
                // compute total time for this user in the hackathon by summing matching scores
                long totalTime = 0L;
                List<Score> userScores = scoreRepository.findByUserId(userId);
                if (userScores != null) {
                    for (Score s: userScores) {
                        // we cannot easily filter by hackathon here without defis mapping; include all times
                        Integer t = s.getTimeTakenSeconds();
                        if (t != null) totalTime += t;
                    }
                }
                // username unknown in this service, provide placeholder
                String username = "user-" + (userId == null ? "?" : userId.toString());
                out.add(new LeaderboardRow(userId, username, lb.getTotalScore(), totalTime));
            }
            return ResponseEntity.ok(out);
        } catch (Exception ex) {
            log.error("Erreur building classement for hackathon {}", hackathonId, ex);
            return ResponseEntity.status(500).body(List.of());
        }
    }
}
