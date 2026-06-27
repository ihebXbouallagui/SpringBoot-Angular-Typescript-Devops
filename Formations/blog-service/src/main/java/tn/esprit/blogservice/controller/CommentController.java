package tn.esprit.blogservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.blogservice.dto.request.CreateCommentRequest;
import tn.esprit.blogservice.dto.request.UpdateCommentRequest;
import tn.esprit.blogservice.dto.response.CommentResponse;
import tn.esprit.blogservice.dto.response.CommentWithSentimentResponse;
import tn.esprit.blogservice.dto.response.SentimentResponse;
import tn.esprit.blogservice.dto.response.SentimentSummaryResponse;
import tn.esprit.blogservice.dto.response.ToxicityResponse;
import tn.esprit.blogservice.service.CommentService;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(@Valid @RequestBody CreateCommentRequest request) {
        CommentResponse response = commentService.createComment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/all-with-sentiment")
    public ResponseEntity<List<CommentWithSentimentResponse>> getAllCommentsWithSentiment() {
        return ResponseEntity.ok(commentService.getAllCommentsWithSentiment());
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<CommentResponse> getCommentById(@PathVariable Long commentId) {
        CommentResponse response = commentService.getCommentById(commentId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByPostId(@PathVariable Long postId) {
        List<CommentResponse> responses = commentService.getCommentsByPostId(postId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByAuthorId(@PathVariable Long authorId) {
        List<CommentResponse> responses = commentService.getCommentsByAuthorId(authorId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(@PathVariable Long commentId,
                                                         @Valid @RequestBody UpdateCommentRequest request) {
        CommentResponse response = commentService.updateComment(commentId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{commentId}/sentiment")
    public ResponseEntity<SentimentResponse> analyzeCommentSentiment(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.analyzeCommentSentiment(commentId));
    }

    @GetMapping("/post/{postId}/sentiment-summary")
    public ResponseEntity<SentimentSummaryResponse> getSentimentSummaryByPost(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getSentimentSummaryByPost(postId));
    }

    @GetMapping("/{commentId}/toxicity")
    public ResponseEntity<ToxicityResponse> analyzeCommentToxicity(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.analyzeCommentToxicity(commentId));
    }

    @GetMapping("/post/{postId}/toxic")
    public ResponseEntity<List<ToxicityResponse>> getToxicCommentsByPost(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getToxicCommentsByPost(postId));
    }
}