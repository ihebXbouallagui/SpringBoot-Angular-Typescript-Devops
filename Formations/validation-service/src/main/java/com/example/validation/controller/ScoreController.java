package com.example.validation.controller;

import com.example.validation.model.Score;
import com.example.validation.service.LeaderboardService;
import com.example.validation.service.ScoreService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/scores")
public class ScoreController {
    private final ScoreService scoreService;
    private final LeaderboardService leaderboardService;

    public ScoreController(ScoreService scoreService, LeaderboardService leaderboardService) {
        this.scoreService = scoreService;
        this.leaderboardService = leaderboardService;
    }

    /**
     * Evaluate a run result posted from the frontend.
     * Expected payload: { userId, hackathonId, defiId, status, timeTakenSeconds }
     */
    @PostMapping("/evaluate")
    public ResponseEntity<Score> evaluate(@RequestBody Map<String, Object> payload) {
        Long userId = payload.get("userId") == null ? null : Long.valueOf(payload.get("userId").toString());
        Long hackathonId = payload.get("hackathonId") == null ? null : Long.valueOf(payload.get("hackathonId").toString());
        Long defiId = payload.get("defiId") == null ? null : Long.valueOf(payload.get("defiId").toString());
        String status = payload.get("status") == null ? "failed" : payload.get("status").toString();
        Integer timeTaken = payload.get("timeTakenSeconds") == null ? 0 : Integer.valueOf(payload.get("timeTakenSeconds").toString());

        Score saved = scoreService.evaluateRun(userId, defiId, status, timeTaken);

        // if nothing persisted (partial/failed), return 204 No Content
        if (saved == null) {
            return ResponseEntity.noContent().build();
        }

        // update leaderboard average for the hackathon
        if (userId != null && hackathonId != null) {
            leaderboardService.recomputeLeaderboardForUser(hackathonId, userId);
        }

        return ResponseEntity.ok(saved);
    }
}
