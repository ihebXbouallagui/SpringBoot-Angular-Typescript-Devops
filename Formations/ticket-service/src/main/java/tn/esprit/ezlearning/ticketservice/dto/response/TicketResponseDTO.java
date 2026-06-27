package tn.esprit.ezlearning.ticketservice.dto.response;

import lombok.Builder;
import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketPriority;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketType;

import java.time.Instant;
import java.util.List;

@Data
@Builder
public class TicketResponseDTO {
    private Long id;
    private String ticketKey;
    private String title;
    private String description;
    private TicketType ticketType;
    private TicketStatus ticketStatus;
    private TicketPriority ticketPriority;
    private Long createdById;
    private Long assignedToId;
    private Instant createdAt;
    private Instant updatedAt;

    private List<TicketCommentResponse> comments;
}
