package tn.esprit.blogservice.dto.response;

import lombok.*;
import tn.esprit.blogservice.entity.enums.SentimentType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SentimentResponse {
    private Long commentId;
    private String content;
    private SentimentType sentiment;
    private int score;
}
