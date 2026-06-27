package tn.esprit.rewards.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import tn.esprit.rewards.entity.Quiz;
import tn.esprit.rewards.entity.CreditTransaction;
import tn.esprit.rewards.service.RewardService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
@CrossOrigin(origins = {
        "http://localhost:4200", // frontend
        "http://localhost:4300"  // backoffice
})

public class RewardController {

    @Autowired
    private RewardService rewardService;

    // ===========================
    // 🎯 QUIZ (USER SIDE)
    // ===========================

    // Get quiz by ID
    @GetMapping("/quizzes/{id}")
    public Quiz getQuiz(@PathVariable Long id) {
        return rewardService.getQuiz(id);
    }

    // Get all quizzes
    @GetMapping("/quizzes")
    public List<Quiz> getAllQuizzes() {
        return rewardService.getAllQuizzes();
    }

    // Submit quiz
    @PostMapping("/quizzes/{id}/submit")
    public Map<String, Object> submitQuiz(@PathVariable Long id,
                                          @RequestParam Long userId,
                                          @RequestBody Map<Long, String> answers) {
        try {
            boolean passed = rewardService.submitQuiz(userId, id, answers);

            return Map.of(
                    "passed", passed,
                    "creditsAwarded", passed ? 5 : 0,
                    "message", passed ? "Quiz passed successfully!" : "Quiz failed. Try again."
            );

        } catch (IllegalStateException e) {
            return Map.of(
                    "passed", false,
                    "creditsAwarded", 0,
                    "message", e.getMessage()
            );
        }
    }

    // Check quiz status (already passed)
    @GetMapping("/quizzes/{id}/status")
    public Map<String, Boolean> getQuizStatus(@PathVariable Long id,
                                              @RequestParam Long userId) {
        boolean alreadyPassed = rewardService.hasUserPassedQuiz(userId, id);
        return Map.of("alreadyPassed", alreadyPassed);
    }

    // ===========================
    // 💰 CREDITS
    // ===========================

    @GetMapping("/users/{userId}/credits")
    public List<CreditTransaction> getUserCredits(@PathVariable Long userId) {
        return rewardService.getUserCredits(userId);
    }

    // ===========================
    // 🛠 BACKOFFICE - QUIZ CRUD
    // ===========================

    // Create quiz
    @PostMapping("/admin/quizzes")
    public Quiz createQuiz(@RequestBody Quiz quiz) {
        return rewardService.createQuiz(quiz);
    }

    // Update quiz
    @PutMapping("/admin/quizzes/{id}")
    public Quiz updateQuiz(@PathVariable Long id, @RequestBody Quiz updatedQuiz) {
        return rewardService.updateQuiz(id, updatedQuiz);
    }

    // Delete quiz
    @DeleteMapping("/admin/quizzes/{id}")
    public void deleteQuiz(@PathVariable Long id) {
        rewardService.deleteQuiz(id);
    }
}