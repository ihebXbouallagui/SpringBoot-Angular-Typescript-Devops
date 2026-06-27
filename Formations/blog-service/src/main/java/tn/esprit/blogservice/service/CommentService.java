package tn.esprit.blogservice.service;

import tn.esprit.blogservice.dto.request.CreateCommentRequest;
import tn.esprit.blogservice.dto.request.UpdateCommentRequest;
import tn.esprit.blogservice.dto.response.CommentResponse;
import tn.esprit.blogservice.dto.response.CommentWithSentimentResponse;
import tn.esprit.blogservice.dto.response.SentimentResponse;
import tn.esprit.blogservice.dto.response.SentimentSummaryResponse;
import tn.esprit.blogservice.dto.response.ToxicityResponse;

import java.util.List;

public interface CommentService {

    CommentResponse createComment(CreateCommentRequest request);
    CommentResponse getCommentById(Long commentId);
    List<CommentResponse> getCommentsByPostId(Long postId);
    List<CommentResponse> getCommentsByAuthorId(Long authorId);
    CommentResponse updateComment(Long commentId, UpdateCommentRequest request);
    void deleteComment(Long commentId);
    SentimentResponse analyzeCommentSentiment(Long commentId);
    SentimentSummaryResponse getSentimentSummaryByPost(Long postId);
    ToxicityResponse analyzeCommentToxicity(Long commentId);
    List<ToxicityResponse> getToxicCommentsByPost(Long postId);
    List<CommentWithSentimentResponse> getAllCommentsWithSentiment();
}
