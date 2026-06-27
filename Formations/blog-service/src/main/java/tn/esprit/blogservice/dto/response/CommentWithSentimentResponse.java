package tn.esprit.blogservice.dto.response;

import lombok.*;
import tn.esprit.blogservice.entity.enums.SentimentType;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentWithSentimentResponse {
    private Long id;
    private Long authorId;
    private String content;
    private Instant createdAt;
    private Long postId;
    private SentimentType sentiment;
    private int score;
}
