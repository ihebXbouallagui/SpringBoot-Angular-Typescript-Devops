package tn.esprit.blogservice.service;

import tn.esprit.blogservice.dto.request.CreateReactionRequest;
import tn.esprit.blogservice.dto.request.UpdateReactionRequest;
import tn.esprit.blogservice.dto.response.ReactionResponse;
import tn.esprit.blogservice.entity.enums.ReactionType;

import java.util.List;
import java.util.Map;

public interface ReactionService {

    ReactionResponse createReaction(CreateReactionRequest request);

    ReactionResponse getReactionById(Long reactionId);

    List<ReactionResponse> getReactionsByPostId(Long postId);

    List<ReactionResponse> getReactionsByUserId(Long userId);

    ReactionResponse updateReaction(Long reactionId, UpdateReactionRequest request);

    void deleteReaction(Long reactionId);

    void deleteReactionByPostIdAndUserId(Long postId, Long userId);

    long countReactionsByPostId(Long postId);

    Map<ReactionType, Long> countReactionsByType(Long postId);
}
