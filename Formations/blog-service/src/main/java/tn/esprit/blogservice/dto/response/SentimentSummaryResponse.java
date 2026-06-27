package tn.esprit.blogservice.dto.response;

import lombok.*;
import tn.esprit.blogservice.entity.enums.SentimentType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentimentSummaryResponse {
    private Long postId;
    private long totalComments;
    private long positive;
    private long negative;
    private long neutral;
    private SentimentType dominantSentiment;
}
