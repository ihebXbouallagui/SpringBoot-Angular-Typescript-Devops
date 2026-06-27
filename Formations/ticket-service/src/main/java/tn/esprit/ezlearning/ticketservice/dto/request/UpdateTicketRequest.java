package tn.esprit.ezlearning.ticketservice.dto.request;

import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketPriority;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketType;
@Data
public class UpdateTicketRequest {
    private String title;
    private String description;
    private TicketPriority ticketPriority;
    private Long assignedToId;
}
