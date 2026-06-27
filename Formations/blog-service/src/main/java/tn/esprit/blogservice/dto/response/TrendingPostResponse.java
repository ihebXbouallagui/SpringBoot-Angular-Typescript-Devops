package tn.esprit.blogservice.dto.response;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrendingPostResponse {
    private Long id;
    private Long authorId;
    private String content;
    private String imageUrl;
    private Instant createdAt;
    private Instant updatedAt;
    private long commentsCount;
    private long reactionsCount;
    private double trendingScore;
}
