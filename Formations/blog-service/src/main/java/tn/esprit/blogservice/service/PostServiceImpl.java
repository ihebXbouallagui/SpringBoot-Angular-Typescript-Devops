package tn.esprit.blogservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.blogservice.dto.request.CreatePostRequest;
import tn.esprit.blogservice.dto.request.UpdatePostRequest;
import tn.esprit.blogservice.dto.response.CommentResponse;
import tn.esprit.blogservice.dto.response.PostResponse;
import tn.esprit.blogservice.dto.response.PostSummaryResponse;
import tn.esprit.blogservice.dto.response.ReactionResponse;
import tn.esprit.blogservice.dto.response.TrendingPostResponse;
import tn.esprit.blogservice.entity.Comment;
import tn.esprit.blogservice.entity.Post;
import tn.esprit.blogservice.entity.Reaction;
import tn.esprit.blogservice.exceptions.InvalidOperationException;
import tn.esprit.blogservice.exceptions.ResourceNotFoundException;
import tn.esprit.blogservice.repository.CommentRepository;
import tn.esprit.blogservice.repository.PostRepository;
import tn.esprit.blogservice.repository.ReactionRepository;

import java.util.Base64;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ReactionRepository reactionRepository;
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_MIME_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/jpg",
            "image/webp",
            "image/gif"
    );

    @Override
    public PostResponse createPost(CreatePostRequest request) {
        Post post = Post.builder()
                .authorId(request.getAuthorId())
                .title(normalizeTitle(request.getTitle()))
                .content(normalizeContent(request.getContent()))
                .imageUrl(normalizeImageData(request.getImageUrl()))
                .build();
        Post savedPost = postRepository.save(post);
        return mapToPostResponse(savedPost);
    }

    @Override
    public PostResponse getPostById(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
        return mapToPostResponse(post);
    }

    @Override
    public List<PostSummaryResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToPostSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PostSummaryResponse> getPostsByAuthorId(Long authorId) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId)
                .stream()
                .map(this::mapToPostSummaryResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PostResponse updatePost(Long postId, UpdatePostRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        if (request.getTitle() != null) post.setTitle(normalizeTitle(request.getTitle()));
        if (request.getContent() != null) post.setContent(normalizeContent(request.getContent()));
        if (Boolean.TRUE.equals(request.getRemoveImage())) {
            post.setImageUrl(null);
        } else if (request.getImageUrl() != null) {
            post.setImageUrl(normalizeImageData(request.getImageUrl()));
        }

        Post updatedPost = postRepository.save(post);
        return mapToPostResponse(updatedPost);
    }

    @Override
    public void deletePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));

        postRepository.delete(post);
    }
    private PostResponse mapToPostResponse(Post post) {
        List<CommentResponse> commentResponses = post.getComments()
                .stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());

        List<ReactionResponse> reactionResponses = post.getReactions()
                .stream()
                .map(this::mapToReactionResponse)
                .collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .imageUrl(post.getImageUrl())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .comments(commentResponses)
                .reactions(reactionResponses)
                .build();
    }

    private CommentResponse mapToCommentResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .authorId(comment.getAuthorId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .postId(comment.getPost().getId())
                .build();
    }

    private ReactionResponse mapToReactionResponse(Reaction reaction) {
        return ReactionResponse.builder()
                .id(reaction.getId())
                .userId(reaction.getUserId())
                .type(reaction.getType())
                .createdAt(reaction.getCreatedAt())
                .postId(reaction.getPost().getId())
                .build();
    }
    private PostSummaryResponse mapToPostSummaryResponse(Post post) {
        long commentsCount = commentRepository.countByPostId(post.getId());
        long reactionsCount = reactionRepository.countByPostId(post.getId());

        return PostSummaryResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .title(post.getTitle())
                .content(post.getContent())
                .imageUrl(post.getImageUrl())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .commentsCount(commentsCount)
                .reactionsCount(reactionsCount)
                .build();
    }

    private String normalizeImageData(String rawImageData) {
        if (rawImageData == null) {
            return null;
        }

        String value = rawImageData.trim();
        if (value.isEmpty()) {
            return null;
        }

        if (!value.startsWith("data:image/")) {
            throw new InvalidOperationException("Invalid image format. Expected a base64 data URL.");
        }

        int separatorIndex = value.indexOf(";base64,");
        if (separatorIndex <= "data:".length()) {
            throw new InvalidOperationException("Invalid image payload.");
        }

        String mimeType = value.substring("data:".length(), separatorIndex).toLowerCase();
        if (!ALLOWED_IMAGE_MIME_TYPES.contains(mimeType)) {
            throw new InvalidOperationException("Unsupported image type.");
        }

        String base64Data = value.substring(separatorIndex + ";base64,".length());
        if (base64Data.isBlank()) {
            throw new InvalidOperationException("Image payload is empty.");
        }

        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(base64Data);
        } catch (IllegalArgumentException ex) {
            throw new InvalidOperationException("Image payload is not valid base64.");
        }

        if (decoded.length > MAX_IMAGE_BYTES) {
            throw new InvalidOperationException("Image size cannot exceed 5 MB.");
        }

        return "data:" + mimeType + ";base64," + Base64.getEncoder().encodeToString(decoded);
    }

    private String normalizeTitle(String rawTitle) {
        if (rawTitle == null) {
            return null;
        }

        String value = rawTitle.trim();
        if (value.isEmpty()) {
            return null;
        }

        if (value.length() > 255) {
            throw new InvalidOperationException("Title cannot exceed 255 characters.");
        }

        return value;
    }

    private String normalizeContent(String rawContent) {
        if (rawContent == null) {
            throw new InvalidOperationException("Post content cannot be empty.");
        }

        String value = rawContent.trim();
        if (value.length() < 3 || value.length() > 5000) {
            throw new InvalidOperationException("Content length must be between 3 and 5000.");
        }

        return value;
    }

    // ────────────────────────────────────────────────────────
    // Trending Posts
    // ────────────────────────────────────────────────────────

    @Override
    public List<TrendingPostResponse> getTrendingPosts(int limit) {
        return postRepository.findAll()
                .stream()
                .map(this::mapToTrendingPostResponse)
                .sorted(Comparator.comparingDouble(TrendingPostResponse::getTrendingScore).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private double computeTrendingScore(Post post, long reactionsCount, long commentsCount) {
        double score = (reactionsCount * 3.0) + (commentsCount * 2.0);

        if (post.getCreatedAt() != null) {
            long daysOld = ChronoUnit.DAYS.between(post.getCreatedAt(), Instant.now());
            if (daysOld == 0) {
                score += 10;
            } else if (daysOld <= 7) {
                score += 5;
            }
        }
        return score;
    }

    private TrendingPostResponse mapToTrendingPostResponse(Post post) {
        long commentsCount  = commentRepository.countByPostId(post.getId());
        long reactionsCount = reactionRepository.countByPostId(post.getId());
        double score        = computeTrendingScore(post, reactionsCount, commentsCount);

        return TrendingPostResponse.builder()
                .id(post.getId())
                .authorId(post.getAuthorId())
                .content(post.getContent())
                .imageUrl(post.getImageUrl())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .commentsCount(commentsCount)
                .reactionsCount(reactionsCount)
                .trendingScore(score)
                .build();
    }
}
