package tn.esprit.ezlearning.ticketservice.dto.request;


import lombok.Data;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
@Data
public class UpdateTicketResponseRequest {

    private String message;
    private TicketStatus newStatus;

}

