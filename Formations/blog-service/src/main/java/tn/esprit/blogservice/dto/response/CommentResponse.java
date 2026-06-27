package tn.esprit.blogservice.dto.response;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {
    private Long id;
    private Long authorId;
    private String content;
    private Instant createdAt;
    private Instant updatedAt;
    private Long postId;
}
