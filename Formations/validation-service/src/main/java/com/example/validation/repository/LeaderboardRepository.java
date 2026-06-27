package com.example.validation.repository;

import com.example.validation.model.Leaderboard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {
    Optional<Leaderboard> findByHackathonIdAndUserId(Long hackathonId, Long userId);
    java.util.List<Leaderboard> findByHackathonIdOrderByTotalScoreDesc(Long hackathonId);
}
