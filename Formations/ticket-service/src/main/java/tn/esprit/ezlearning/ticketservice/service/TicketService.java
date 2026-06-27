package tn.esprit.ezlearning.ticketservice.service;

import tn.esprit.ezlearning.ticketservice.dto.request.CreateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.TicketResponseRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.UpdateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.response.TicketCommentResponse;

import tn.esprit.ezlearning.ticketservice.dto.response.TicketResponseDTO;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;

import java.util.List;

public interface TicketService {

    Ticket createTicket(CreateTicketRequest request);

    Ticket updateTicket(Long ticketId, UpdateTicketRequest request);

    void deleteTicket(Long ticketId);

    TicketResponseDTO getTicketById(Long ticketId);

    List<TicketResponseDTO> getAllTickets();

    List<TicketResponseDTO> getTicketsCreatedBy(Long createdById);

    List<TicketResponseDTO> getTicketsByStatus(TicketStatus status);

    List<TicketResponseDTO> getTicketsByAssignedTo(Long assignedToId);


    // ────────────────────────────────────────────────────────
    // CRUD propre pour les réponses (TicketResponse)
    // ────────────────────────────────────────────────────────

    TicketCommentResponse addResponse(Long ticketId, TicketResponseRequest responseRequest);

    List<TicketCommentResponse> getResponsesByTicket(Long ticketId);

    TicketCommentResponse getResponse(Long ticketId, Long responseId);

    TicketCommentResponse updateResponse(Long ticketId, Long responseId, TicketResponseRequest request);

    void deleteResponse(Long ticketId, Long responseId);
}