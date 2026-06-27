package tn.esprit.blogservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.blogservice.dto.request.CreateReactionRequest;
import tn.esprit.blogservice.dto.request.UpdateReactionRequest;
import tn.esprit.blogservice.dto.response.ReactionResponse;
import tn.esprit.blogservice.entity.enums.ReactionType;
import tn.esprit.blogservice.service.ReactionService;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @PostMapping
    public ResponseEntity<ReactionResponse> createReaction(@Valid @RequestBody CreateReactionRequest request) {
        ReactionResponse response = reactionService.createReaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{reactionId}")
    public ResponseEntity<ReactionResponse> getReactionById(@PathVariable Long reactionId) {
        ReactionResponse response = reactionService.getReactionById(reactionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<ReactionResponse>> getReactionsByPostId(@PathVariable Long postId) {
        List<ReactionResponse> responses = reactionService.getReactionsByPostId(postId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReactionResponse>> getReactionsByUserId(@PathVariable Long userId) {
        List<ReactionResponse> responses = reactionService.getReactionsByUserId(userId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{reactionId}")
    public ResponseEntity<ReactionResponse> updateReaction(@PathVariable Long reactionId,
                                                           @Valid @RequestBody UpdateReactionRequest request) {
        ReactionResponse response = reactionService.updateReaction(reactionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{reactionId}")
    public ResponseEntity<Void> deleteReaction(@PathVariable Long reactionId) {
        reactionService.deleteReaction(reactionId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/post/{postId}/user/{userId}")
    public ResponseEntity<Void> deleteReactionByPostIdAndUserId(@PathVariable Long postId,
                                                                @PathVariable Long userId) {
        reactionService.deleteReactionByPostIdAndUserId(postId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count/post/{postId}")
    public ResponseEntity<Long> countReactionsByPostId(@PathVariable Long postId) {
        long count = reactionService.countReactionsByPostId(postId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/count/post/{postId}/types")
    public ResponseEntity<Map<ReactionType, Long>> countReactionsByType(@PathVariable Long postId) {
        Map<ReactionType, Long> result = reactionService.countReactionsByType(postId);
        return ResponseEntity.ok(result);
    }
}