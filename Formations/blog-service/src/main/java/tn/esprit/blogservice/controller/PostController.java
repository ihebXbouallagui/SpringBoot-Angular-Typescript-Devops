package tn.esprit.blogservice.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.blogservice.dto.request.CreatePostRequest;
import tn.esprit.blogservice.dto.request.UpdatePostRequest;
import tn.esprit.blogservice.dto.response.PostResponse;
import tn.esprit.blogservice.dto.response.PostSummaryResponse;
import tn.esprit.blogservice.dto.response.TrendingPostResponse;
import tn.esprit.blogservice.service.PostService;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    @PostMapping
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody CreatePostRequest request) {
        PostResponse response = postService.createPost(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/trending")
    public ResponseEntity<List<TrendingPostResponse>> getTrendingPosts(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(postService.getTrendingPosts(limit));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long postId) {
        PostResponse response = postService.getPostById(postId);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PostSummaryResponse>> getAllPosts() {
        List<PostSummaryResponse> responses = postService.getAllPosts();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/author/{authorId}")
    public ResponseEntity<List<PostSummaryResponse>> getPostsByAuthorId(@PathVariable Long authorId) {
        List<PostSummaryResponse> responses = postService.getPostsByAuthorId(authorId);
        return ResponseEntity.ok(responses);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostResponse> updatePost(@PathVariable Long postId,
                                                   @Valid @RequestBody UpdatePostRequest request) {
        PostResponse response = postService.updatePost(postId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId) {
        postService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }
}
