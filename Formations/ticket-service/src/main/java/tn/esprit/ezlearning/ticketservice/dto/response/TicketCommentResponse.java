package tn.esprit.ezlearning.ticketservice.dto.response;

import lombok.Builder;
import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;

import java.time.Instant;

@Data
@Builder
public class TicketCommentResponse {
    private Long id;
    private Long authorId;
    private String message;
    private Instant createdAt;
    private Instant updatedAt;
}
