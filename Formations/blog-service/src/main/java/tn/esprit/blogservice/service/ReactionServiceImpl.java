package tn.esprit.blogservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.blogservice.dto.request.CreateReactionRequest;
import tn.esprit.blogservice.dto.request.UpdateReactionRequest;
import tn.esprit.blogservice.dto.response.ReactionResponse;
import tn.esprit.blogservice.entity.Post;
import tn.esprit.blogservice.entity.Reaction;
import tn.esprit.blogservice.entity.enums.ReactionType;
import tn.esprit.blogservice.exceptions.DuplicateReactionException;
import tn.esprit.blogservice.exceptions.ResourceNotFoundException;
import tn.esprit.blogservice.repository.PostRepository;
import tn.esprit.blogservice.repository.ReactionRepository;
import tn.esprit.blogservice.service.ReactionService;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReactionServiceImpl implements ReactionService {
    private final ReactionRepository reactionRepository;
    private final PostRepository postRepository;

    @Override
    public ReactionResponse createReaction(CreateReactionRequest request) {
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + request.getPostId()));

        if (reactionRepository.existsByPostIdAndUserId(request.getPostId(), request.getUserId())) {
            throw new DuplicateReactionException(
                    "User with id " + request.getUserId() + " already reacted to post with id " + request.getPostId()
            );
        }

        Reaction reaction = Reaction.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .post(post)
                .build();

        Reaction savedReaction = reactionRepository.save(reaction);
        return mapToReactionResponse(savedReaction);
    }

    @Override
    public ReactionResponse getReactionById(Long reactionId) {
        Reaction reaction = reactionRepository.findById(reactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reaction not found with id: " + reactionId));

        return mapToReactionResponse(reaction);
    }

    @Override
    public List<ReactionResponse> getReactionsByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return reactionRepository.findByPostId(postId)
                .stream()
                .map(this::mapToReactionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReactionResponse> getReactionsByUserId(Long userId) {
        return reactionRepository.findByUserId(userId)
                .stream()
                .map(this::mapToReactionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ReactionResponse updateReaction(Long reactionId, UpdateReactionRequest request) {
        Reaction reaction = reactionRepository.findById(reactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reaction not found with id: " + reactionId));

        reaction.setType(request.getType());

        Reaction updatedReaction = reactionRepository.save(reaction);
        return mapToReactionResponse(updatedReaction);
    }

    @Override
    public void deleteReaction(Long reactionId) {
        Reaction reaction = reactionRepository.findById(reactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Reaction not found with id: " + reactionId));

        reactionRepository.delete(reaction);
    }

    @Override
    public void deleteReactionByPostIdAndUserId(Long postId, Long userId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        Reaction reaction = reactionRepository.findByPostIdAndUserId(postId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reaction not found for post id " + postId + " and user id " + userId
                ));

        reactionRepository.delete(reaction);
    }

    @Override
    public long countReactionsByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        return reactionRepository.countByPostId(postId);
    }

    @Override
    public Map<ReactionType, Long> countReactionsByType(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found with id: " + postId);
        }

        Map<ReactionType, Long> result = new EnumMap<>(ReactionType.class);

        for (ReactionType type : ReactionType.values()) {
            result.put(type, reactionRepository.countByPostIdAndType(postId, type));
        }

        return result;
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
}
