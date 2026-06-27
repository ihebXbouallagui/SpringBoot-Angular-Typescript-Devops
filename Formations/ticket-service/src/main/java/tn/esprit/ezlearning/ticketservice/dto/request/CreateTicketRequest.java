package tn.esprit.ezlearning.ticketservice.dto.request;

import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketPriority;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketType;

@Data
public class CreateTicketRequest {
    private String title;
    private String description;
    private TicketType ticketType;
    private Long createdById;

}
