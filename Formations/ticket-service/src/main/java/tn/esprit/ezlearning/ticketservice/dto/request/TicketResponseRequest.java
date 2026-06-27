package tn.esprit.ezlearning.ticketservice.dto.request;

import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
@Data
public class TicketResponseRequest {
    private Long authorId;
    private String message;
    private TicketStatus newStatus;
}
