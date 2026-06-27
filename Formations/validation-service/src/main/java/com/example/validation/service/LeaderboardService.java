package com.example.validation.service;

import com.example.validation.model.Leaderboard;
import com.example.validation.model.Score;
import com.example.validation.repository.LeaderboardRepository;
import com.example.validation.repository.ScoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class LeaderboardService {
    private final LeaderboardRepository leaderboardRepository;
    private final ScoreRepository scoreRepository;

    public LeaderboardService(LeaderboardRepository leaderboardRepository, ScoreRepository scoreRepository) {
        this.leaderboardRepository = leaderboardRepository;
        this.scoreRepository = scoreRepository;
    }

    /**
     * Recompute or create leaderboard entry for user/hackathon as the average of their scores.
     */
    public Leaderboard recomputeLeaderboardForUser(Long hackathonId, Long userId) {
        // Fetch all scores for user and filter by defis that belong to the hackathon.
        List<Score> allUserScores = scoreRepository.findByUserId(userId);

        // fetch defis for hackathon from hackathon-service via API gateway
        Set<Long> hackathonDefiIds = new HashSet<>();
        try {
            RestTemplate rt = new RestTemplate();
            String url = "http://localhost:8081/hackathons/defis/hackathon/" + hackathonId;
            List<?> defis = rt.getForObject(url, List.class);
            if (defis != null) {
                for (Object item: defis) {
                    if (!(item instanceof java.util.Map)) continue;
                    java.util.Map d = (java.util.Map) item;
                    Object idObj = d.get("id");
                    if (idObj == null) idObj = d.get("defiId");
                    if (idObj != null) {
                        try { hackathonDefiIds.add(Long.valueOf(idObj.toString())); } catch (Exception ignored) {}
                    }
                }
            }
        } catch (Exception ex) {
            // unable to fetch defis; fall back to using all user scores
            hackathonDefiIds.clear();
        }

        double avg = 0.0;
        if (allUserScores != null && !allUserScores.isEmpty()) {
            double sum = 0.0;
            int count = 0;
            for (Score s: allUserScores) {
                if (hackathonDefiIds.isEmpty() || hackathonDefiIds.contains(s.getDefiId())) {
                    sum += (s.getScore() != null ? s.getScore() : 0);
                    count++;
                }
            }
            if (count > 0) avg = sum / count;
        }

        Leaderboard lb = leaderboardRepository.findByHackathonIdAndUserId(hackathonId, userId)
                .orElse(new Leaderboard(null, hackathonId, userId, 0.0));
        lb.setTotalScore(avg);
        return leaderboardRepository.save(lb);
    }
}
