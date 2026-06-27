package tn.esprit.training.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonDTO {

    private Long id;
    private String title;
    private String content;
    private String pdfUrl;
    private Integer orderIndex;
    private Long moduleId;
}
