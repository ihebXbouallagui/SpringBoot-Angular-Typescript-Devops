package tn.esprit.blogservice.dto.response;

import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PostResponse {
    private Long id;
    private Long authorId;
    private String title;
    private String content;
    private String imageUrl;
    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    private List<CommentResponse> comments = new ArrayList<>();

    @Builder.Default
    private List<ReactionResponse> reactions = new ArrayList<>();
}
