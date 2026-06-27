package tn.esprit.blogservice.dto.response;

import lombok.*;
import tn.esprit.blogservice.entity.enums.ReactionType;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReactionResponse {
    private Long id;
    private Long userId;
    private ReactionType type;
    private Instant createdAt;
    private Long postId;
}
