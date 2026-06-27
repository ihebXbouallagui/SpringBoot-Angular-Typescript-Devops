package com.example.validation.dto;

public class LeaderboardRow {
    private Long userId;
    private String username;
    private Double totalScore;
    private Long totalTime;

    public LeaderboardRow() {}

    public LeaderboardRow(Long userId, String username, Double totalScore, Long totalTime) {
        this.userId = userId;
        this.username = username;
        this.totalScore = totalScore;
        this.totalTime = totalTime;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public Double getTotalScore() { return totalScore; }
    public void setTotalScore(Double totalScore) { this.totalScore = totalScore; }
    public Long getTotalTime() { return totalTime; }
    public void setTotalTime(Long totalTime) { this.totalTime = totalTime; }
}
