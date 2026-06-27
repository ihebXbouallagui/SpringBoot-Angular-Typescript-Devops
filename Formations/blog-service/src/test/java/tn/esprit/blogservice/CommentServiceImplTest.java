package tn.esprit.blogservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.blogservice.dto.request.CreateCommentRequest;
import tn.esprit.blogservice.dto.response.CommentResponse;
import tn.esprit.blogservice.dto.response.SentimentResponse;
import tn.esprit.blogservice.dto.response.ToxicityResponse;
import tn.esprit.blogservice.entity.Comment;
import tn.esprit.blogservice.entity.Post;
import tn.esprit.blogservice.entity.enums.SentimentType;
import tn.esprit.blogservice.entity.enums.ToxicityLevel;
import tn.esprit.blogservice.exceptions.ResourceNotFoundException;
import tn.esprit.blogservice.exceptions.ToxicCommentException;
import tn.esprit.blogservice.repository.CommentRepository;
import tn.esprit.blogservice.repository.PostRepository;
import tn.esprit.blogservice.service.CommentServiceImpl;
import tn.esprit.blogservice.service.SentimentAnalyzer;
import tn.esprit.blogservice.service.ToxicityDetector;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private SentimentAnalyzer sentimentAnalyzer;

    @Mock
    private ToxicityDetector toxicityDetector;

    @InjectMocks
    private CommentServiceImpl commentService;

    private Post post;
    private Comment comment;

    @BeforeEach
    void setUp() {
        post = Post.builder()
                .id(1L)
                .authorId(1L)
                .content("Test post")
                .build();

        comment = Comment.builder()
                .id(1L)
                .authorId(1L)
                .content("Great article, very helpful!")
                .post(post)
                .build();
    }

    // ── createComment tests ──────────────────────────────────

    @Test
    void shouldCreateComment_whenCommentIsNotToxic() {
        // ARRANGE
        CreateCommentRequest request = new CreateCommentRequest(1L, "Great article!", 1L);

        ToxicityDetector.ToxicityResult notToxic =
                new ToxicityDetector.ToxicityResult(false, ToxicityLevel.NONE, java.util.List.of());

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(toxicityDetector.analyze("Great article!")).thenReturn(notToxic);
        when(commentRepository.save(any(Comment.class))).thenReturn(comment);

        // ACT
        CommentResponse response = commentService.createComment(request);

        // ASSERT
        assertNotNull(response);
        verify(commentRepository, times(1)).save(any(Comment.class));
    }

    @Test
    void shouldThrowToxicCommentException_whenCommentIsToxic() {
        // ARRANGE
        CreateCommentRequest request = new CreateCommentRequest(1L, "You are an idiot", 1L);

        ToxicityDetector.ToxicityResult toxic =
                new ToxicityDetector.ToxicityResult(true, ToxicityLevel.MILD, java.util.List.of("idiot"));

        when(postRepository.findById(1L)).thenReturn(Optional.of(post));
        when(toxicityDetector.analyze("You are an idiot")).thenReturn(toxic);

        // ACT + ASSERT
        assertThrows(ToxicCommentException.class, () ->
                commentService.createComment(request)
        );

        // Vérifier que save n'a jamais été appelé
        verify(commentRepository, never()).save(any());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenPostNotFound() {
        // ARRANGE
        CreateCommentRequest request = new CreateCommentRequest(1L, "Nice post", 99L);
        when(postRepository.findById(99L)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(ResourceNotFoundException.class, () ->
                commentService.createComment(request)
        );
    }

    // ── analyzeCommentSentiment tests ────────────────────────

    @Test
    void shouldReturnPositiveSentiment_whenCommentIsPositive() {
        // ARRANGE
        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(sentimentAnalyzer.computeScore("Great article, very helpful!")).thenReturn(4);
        when(sentimentAnalyzer.analyze("Great article, very helpful!")).thenReturn(SentimentType.POSITIVE);

        // ACT
        SentimentResponse response = commentService.analyzeCommentSentiment(1L);

        // ASSERT
        assertEquals(SentimentType.POSITIVE, response.getSentiment());
        assertEquals(4, response.getScore());
        assertEquals(1L, response.getCommentId());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenCommentNotFoundForSentiment() {
        when(commentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.analyzeCommentSentiment(99L)
        );
    }

    // ── analyzeCommentToxicity tests ─────────────────────────

    @Test
    void shouldReturnNotToxic_whenCommentIsClean() {
        // ARRANGE
        ToxicityDetector.ToxicityResult notToxic =
                new ToxicityDetector.ToxicityResult(false, ToxicityLevel.NONE, java.util.List.of());

        when(commentRepository.findById(1L)).thenReturn(Optional.of(comment));
        when(toxicityDetector.analyze("Great article, very helpful!")).thenReturn(notToxic);

        // ACT
        ToxicityResponse response = commentService.analyzeCommentToxicity(1L);

        // ASSERT
        assertFalse(response.isToxic());
        assertEquals(ToxicityLevel.NONE, response.getToxicityLevel());
        assertTrue(response.getDetectedWords().isEmpty());
    }

    @Test
    void shouldReturnToxic_whenCommentContainsBadWords() {
        // ARRANGE
        Comment toxicComment = Comment.builder()
                .id(2L)
                .authorId(2L)
                .content("You are an idiot")
                .post(post)
                .build();

        ToxicityDetector.ToxicityResult toxic =
                new ToxicityDetector.ToxicityResult(true, ToxicityLevel.MILD, java.util.List.of("idiot"));

        when(commentRepository.findById(2L)).thenReturn(Optional.of(toxicComment));
        when(toxicityDetector.analyze("You are an idiot")).thenReturn(toxic);

        // ACT
        ToxicityResponse response = commentService.analyzeCommentToxicity(2L);

        // ASSERT
        assertTrue(response.isToxic());
        assertEquals(ToxicityLevel.MILD, response.getToxicityLevel());
        assertTrue(response.getDetectedWords().contains("idiot"));
    }

    @Test
    void shouldThrowResourceNotFoundException_whenCommentNotFoundForToxicity() {
        when(commentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                commentService.analyzeCommentToxicity(99L)
        );
    }
}
