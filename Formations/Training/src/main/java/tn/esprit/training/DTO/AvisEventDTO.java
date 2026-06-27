package tn.esprit.training.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvisEventDTO {
    private Long id;
    private Long formationId;
    private String studentEmail;
    private String studentName;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
