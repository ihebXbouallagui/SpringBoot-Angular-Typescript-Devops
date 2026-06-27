package tn.esprit.blogservice.dto.response;

import lombok.*;
import tn.esprit.blogservice.entity.enums.ToxicityLevel;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToxicityResponse {
    private Long commentId;
    private String content;
    private boolean toxic;
    private ToxicityLevel toxicityLevel;
    private List<String> detectedWords;
}
