package tn.esprit.blogservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.blogservice.dto.request.CreateCommentRequest;
import tn.esprit.blogservice.dto.request.UpdateCommentRequest;
import tn.esprit.blogservice.dto.response.CommentResponse;
import tn.esprit.blogservice.dto.response.SentimentResponse;
import tn.esprit.blogservice.dto.response.SentimentSummaryResponse;
import tn.esprit.blogservice.dto.response.CommentWithSentimentResponse;
import tn.esprit.blogservice.dto.response.ToxicityResponse;
import tn.esprit.blogservice.entity.Comment;
import tn.esprit.blogservice.entity.Post;
import tn.esprit.blogservice.entity.enums.SentimentType;
import tn.esprit.blogservice.entity.enums.ToxicityLevel;
import tn.esprit.blogservice.exceptions.ResourceNotFoundException;
import tn.esprit.blogservice.exceptions.ToxicCommentException;
import tn.esprit.blogservice.repository.CommentRepository;
import tn.esprit.blogservice.repository.PostRepository;
import tn.esprit.blogservice.service.CommentService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final SentimentAnalyzer sentimentAnalyzer;
    private final ToxicityDetector toxicityDetector;

    @Override
    public CommentResponse createComment(CreateCommentRequest request) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + request.getPostId()));

        // Vérification toxicité avant sauvegarde
        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze(request.getContent());
        if (result.isToxic()) {
            throw new ToxicCommentException(
                "Your comment contains inappropriate words: " + result.getDetectedWords()
            );
        }

        Comment comment = Comment.builder()
                .authorId(request.getAuthorId())
                .content(request.getContent())
                .post(post)
                .build();

        Comment savedComment = commentRepository.save(comment);
        return mapToCommentResponse(savedComment);
    }

    @Override
    public CommentResponse getCommentById(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        return mapToCommentResponse(comment);
    }

    @Override
    public List<CommentResponse> getCommentsByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommentResponse> getCommentsByAuthorId(Long authorId) {
        return commentRepository.findByAuthorIdOrderByCreatedAtDesc(authorId)
                .stream()
                .map(this::mapToCommentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CommentResponse updateComment(Long commentId, UpdateCommentRequest request) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        comment.setContent(request.getContent());
        Comment updatedComment = commentRepository.save(comment);
        return mapToCommentResponse(updatedComment);
    }

    @Override
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        commentRepository.delete(comment);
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

    // ────────────────────────────────────────────────────────
    // Sentiment Analysis
    // ────────────────────────────────────────────────────────

    @Override
    public SentimentResponse analyzeCommentSentiment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        int score = sentimentAnalyzer.computeScore(comment.getContent());
        SentimentType sentiment = sentimentAnalyzer.analyze(comment.getContent());

        return SentimentResponse.builder()
                .commentId(comment.getId())
                .content(comment.getContent())
                .sentiment(sentiment)
                .score(score)
                .build();
    }

    @Override
    public SentimentSummaryResponse getSentimentSummaryByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }
        List<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        long positive = 0, negative = 0, neutral = 0;
        for (Comment comment : comments) {
            SentimentType s = sentimentAnalyzer.analyze(comment.getContent());
            if (s == SentimentType.POSITIVE) positive++;
            else if (s == SentimentType.NEGATIVE) negative++;
            else neutral++;
        }
        SentimentType dominant;
        if (positive >= negative && positive >= neutral) dominant = SentimentType.POSITIVE;
        else if (negative >= positive && negative >= neutral) dominant = SentimentType.NEGATIVE;
        else dominant = SentimentType.NEUTRAL;

        return SentimentSummaryResponse.builder()
                .postId(postId)
                .totalComments(comments.size())
                .positive(positive)
                .negative(negative)
                .neutral(neutral)
                .dominantSentiment(dominant)
                .build();
    }

    // ────────────────────────────────────────────────────────
    // Toxicity Detection
    // ────────────────────────────────────────────────────────

    @Override
    public ToxicityResponse analyzeCommentToxicity(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));

        ToxicityDetector.ToxicityResult result = toxicityDetector.analyze(comment.getContent());

        return ToxicityResponse.builder()
                .commentId(comment.getId())
                .content(comment.getContent())
                .toxic(result.isToxic())
                .toxicityLevel(result.getLevel())
                .detectedWords(result.getDetectedWords())
                .build();
    }

    @Override
    public List<ToxicityResponse> getToxicCommentsByPost(Long postId) {        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(comment -> {
                    ToxicityDetector.ToxicityResult result = toxicityDetector.analyze(comment.getContent());
                    return ToxicityResponse.builder()
                            .commentId(comment.getId())
                            .content(comment.getContent())
                            .toxic(result.isToxic())
                            .toxicityLevel(result.getLevel())
                            .detectedWords(result.getDetectedWords())
                            .build();
                })
                .filter(ToxicityResponse::isToxic)
                .collect(Collectors.toList());
    }

    @Override
    public List<CommentWithSentimentResponse> getAllCommentsWithSentiment() {
        return commentRepository.findAll()
                .stream()
                .map(comment -> {
                    int score = sentimentAnalyzer.computeScore(comment.getContent());
                    SentimentType sentiment = sentimentAnalyzer.analyze(comment.getContent());
                    return CommentWithSentimentResponse.builder()
                            .id(comment.getId())
                            .authorId(comment.getAuthorId())
                            .content(comment.getContent())
                            .createdAt(comment.getCreatedAt())
                            .postId(comment.getPost().getId())
                            .sentiment(sentiment)
                            .score(score)
                            .build();
                })
                .collect(Collectors.toList());
    }
}
