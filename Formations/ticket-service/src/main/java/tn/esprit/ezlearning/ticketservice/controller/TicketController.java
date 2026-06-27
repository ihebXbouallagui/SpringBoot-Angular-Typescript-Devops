package tn.esprit.ezlearning.ticketservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.ezlearning.ticketservice.dto.request.CreateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.TicketResponseRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.UpdateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.response.TicketCommentResponse;
import tn.esprit.ezlearning.ticketservice.dto.response.TicketResponseDTO;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
import tn.esprit.ezlearning.ticketservice.service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    // ────────────────────────────────────────────────────────
    // CRUD pour les Tickets
    // ────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestBody CreateTicketRequest request) {
        Ticket created = ticketService.createTicket(request);
        return ResponseEntity.ok(created);
    }

    @GetMapping
    public ResponseEntity<List<TicketResponseDTO>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponseDTO> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ticket> updateTicket(
            @PathVariable Long id,
            @RequestBody UpdateTicketRequest request
    ) {
        return ResponseEntity.ok(ticketService.updateTicket(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        ticketService.deleteTicket(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/created-by/{createdById}")
    public ResponseEntity<List<TicketResponseDTO>> getTicketsCreatedBy(@PathVariable Long createdById) {
        return ResponseEntity.ok(ticketService.getTicketsCreatedBy(createdById));
    }

    @GetMapping("/assigned-to/{assignedToId}")
    public ResponseEntity<List<TicketResponseDTO>> getTicketsByAssignedTo(@PathVariable Long assignedToId) {
        return ResponseEntity.ok(ticketService.getTicketsByAssignedTo(assignedToId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TicketResponseDTO>> getTicketsByStatus(@PathVariable TicketStatus status) {
        return ResponseEntity.ok(ticketService.getTicketsByStatus(status));
    }

    // ────────────────────────────────────────────────────────
    // CRUD pour les Réponses (nested sous ticket)
    // ────────────────────────────────────────────────────────

    @PostMapping("/{ticketId}/responses")
    public ResponseEntity<TicketCommentResponse> addResponse(
            @PathVariable Long ticketId,
            @RequestBody TicketResponseRequest request) {
        return ResponseEntity.ok(ticketService.addResponse(ticketId, request));
    }

    @GetMapping("/{ticketId}/responses")
    public ResponseEntity<List<TicketCommentResponse>> getResponsesByTicket(
            @PathVariable Long ticketId) {
        return ResponseEntity.ok(ticketService.getResponsesByTicket(ticketId));
    }

    @GetMapping("/{ticketId}/responses/{responseId}")
    public ResponseEntity<TicketCommentResponse> getResponse(
            @PathVariable Long ticketId,
            @PathVariable Long responseId) {
        return ResponseEntity.ok(ticketService.getResponse(ticketId, responseId));
    }

    @PutMapping("/{ticketId}/responses/{responseId}")
    public ResponseEntity<TicketCommentResponse> updateResponse(
            @PathVariable Long ticketId,
            @PathVariable Long responseId,
            @RequestBody TicketResponseRequest request) {
        return ResponseEntity.ok(ticketService.updateResponse(ticketId, responseId, request));
    }

    @DeleteMapping("/{ticketId}/responses/{responseId}")
    public ResponseEntity<Void> deleteResponse(
            @PathVariable Long ticketId,
            @PathVariable Long responseId) {
        ticketService.deleteResponse(ticketId, responseId);
        return ResponseEntity.noContent().build();
    }
}