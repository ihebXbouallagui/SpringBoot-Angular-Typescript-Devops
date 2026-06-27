package tn.esprit.ezlearning.ticketservice.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tn.esprit.ezlearning.ticketservice.dto.request.CreateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.TicketResponseRequest;
import tn.esprit.ezlearning.ticketservice.dto.request.UpdateTicketRequest;
import tn.esprit.ezlearning.ticketservice.dto.response.TicketCommentResponse;
import tn.esprit.ezlearning.ticketservice.dto.response.TicketResponseDTO;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.entity.TicketResponse;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
import tn.esprit.ezlearning.ticketservice.exceptions.ResourceNotFoundException;
import tn.esprit.ezlearning.ticketservice.repository.TicketRepository;
import tn.esprit.ezlearning.ticketservice.repository.TicketResponseRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final TicketResponseRepository ticketResponseRepository;
    private final TicketPriorityEngine ticketPriorityEngine;
    private final TicketDuplicationService ticketDuplicationService;
    private Ticket getTicketOrThrow(Long ticketId) {
        return ticketRepository.findById(ticketId).orElseThrow(
                ()->new ResourceNotFoundException("Ticket non trouvé : "+ticketId)
        );
    }
    private TicketResponseDTO toTicketResponse(Ticket ticket) {

        return TicketResponseDTO.builder()
                .id(ticket.getId())
                .ticketKey(ticket.getTicketKey())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .ticketType(ticket.getType())
                .ticketStatus(ticket.getStatus())
                .ticketPriority(ticket.getPriority())
                .createdById(ticket.getCreatedById())
                .assignedToId(ticket.getAssignedToId())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .comments(getResponsesByTicket(ticket.getId()))
                .build();
    }


    // ────────────────────────────────────────────────────────
    // CRUD for Tickets
    // ────────────────────────────────────────────────────────

    @Override
    public Ticket createTicket(CreateTicketRequest req) {
        ticketDuplicationService.assertNoDuplicate(req);
        Ticket ticket = Ticket.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .type(req.getTicketType())
                .createdById(req.getCreatedById())
                .status(TicketStatus.OPEN)
                .assignedToId(null)
                .build();
        ticket.setPriority(ticketPriorityEngine.computePriority(ticket));
        ticket = ticketRepository.save(ticket);
        ticket.setTicketKey("TKT-" + ticket.getId());
        return ticketRepository.save(ticket);
    }

    @Override
    public Ticket updateTicket(Long ticketId, UpdateTicketRequest req) {
        Ticket ticket = getTicketOrThrow(ticketId);

        if (req.getTitle() != null) ticket.setTitle(req.getTitle());
        if (req.getDescription() != null) ticket.setDescription(req.getDescription());
        ticket.setPriority(ticketPriorityEngine.computePriority(ticket));
        if (req.getAssignedToId() != null) ticket.setAssignedToId(req.getAssignedToId());

        return ticketRepository.save(ticket);
    }
    @Scheduled(fixedDelay = 15*60*1000)
    public void recomputePriority(){
        List<Ticket> tickets=ticketRepository.findAll();
        for(Ticket ticket:tickets){
            if(ticket.getStatus() == TicketStatus.OPEN || ticket.getStatus() == TicketStatus.IN_PROGRESS){
                ticket.setPriority(ticketPriorityEngine.computePriority(ticket));
                ticketRepository.save(ticket);
            }
        }
    }

    @Override
    public void deleteTicket(Long ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        ticketRepository.delete(ticket);
    }

    @Override
    public TicketResponseDTO getTicketById(Long ticketId) {
        Ticket ticket = getTicketOrThrow(ticketId);
        return toTicketResponse(ticket);
    }

    @Override
    public List<TicketResponseDTO> getAllTickets() {

        List<Ticket> tickets = ticketRepository.findAll();
        List<TicketResponseDTO> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            result.add(toTicketResponse(ticket));
        }

        return result;
    }

    @Override
    public List<TicketResponseDTO> getTicketsCreatedBy(Long createdById) {

        List<Ticket> tickets =
                ticketRepository.findAllByCreatedById(createdById);

        List<TicketResponseDTO> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            result.add(toTicketResponse(ticket));
        }

        return result;
    }


    @Override
    public List<TicketResponseDTO> getTicketsByStatus(TicketStatus status) {

        List<Ticket> tickets =
                ticketRepository.findAllByStatus(status);

        List<TicketResponseDTO> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            result.add(toTicketResponse(ticket));
        }

        return result;
    }


    @Override
    public List<TicketResponseDTO> getTicketsByAssignedTo(Long assignedToId) {

        List<Ticket> tickets =
                ticketRepository.findAllByAssignedToId(assignedToId);

        List<TicketResponseDTO> result = new ArrayList<>();

        for (Ticket ticket : tickets) {
            result.add(toTicketResponse(ticket));
        }

        return result;
    }


    // ────────────────────────────────────────────────────────
    // Simple mapper (used for all response/comment read operations)
    // ────────────────────────────────────────────────────────

    private TicketCommentResponse toDto(TicketResponse entity) {
        return TicketCommentResponse.builder()
                .id(entity.getId())
                .authorId(entity.getAuthorId())
                .message(entity.getMessage())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    // ────────────────────────────────────────────────────────
    // CRUD for TicketResponse (responses/comments) – all fixed
    // ────────────────────────────────────────────────────────

    @Override
    public TicketCommentResponse addResponse(Long ticketId, TicketResponseRequest req) {
        Ticket ticket = getTicketOrThrow(ticketId);

        TicketResponse response = TicketResponse.builder()
                .authorId(req.getAuthorId())
                .message(req.getMessage())
                .ticket(ticket)
                .build();

        if (req.getNewStatus() != null) {
            ticket.setStatus(req.getNewStatus());
            ticketRepository.save(ticket);
        }

        return toDto(ticketResponseRepository.save(response));
    }

    @Override
    public List<TicketCommentResponse> getResponsesByTicket(Long ticketId) {
        getTicketOrThrow(ticketId);

        List<TicketResponse> responses=ticketResponseRepository.findAllByTicketIdOrderByCreatedAtAsc(ticketId);
        List<TicketCommentResponse> result=new ArrayList<>();
        for(TicketResponse resp:responses){
            result.add(toDto(resp));
        }
        return result;
    }

    @Override
    public TicketCommentResponse getResponse(Long ticketId, Long responseId) {
        TicketResponse response = ticketResponseRepository.findById(responseId)
                .orElseThrow(() -> new ResourceNotFoundException("Réponse non trouvée : " + responseId));

        if (!response.getTicket().getId().equals(ticketId)) {
            throw new ResourceNotFoundException("Cette réponse n'appartient pas au ticket " + ticketId);
        }

        return toDto(response);
    }

    @Override
    public TicketCommentResponse updateResponse(Long ticketId, Long responseId, TicketResponseRequest request) {
        TicketResponse response = ticketResponseRepository.findById(responseId)
                .orElseThrow(() -> new ResourceNotFoundException("Réponse non trouvée : " + responseId));

        if (!response.getTicket().getId().equals(ticketId)) {
            throw new ResourceNotFoundException("Cette réponse n'appartient pas au ticket " + ticketId);
        }

        if (request.getMessage() != null) {
            response.setMessage(request.getMessage());
        }

        if (request.getNewStatus() != null) {
            Ticket ticket = response.getTicket();
            ticket.setStatus(request.getNewStatus());
            ticketRepository.save(ticket);
        }

        return toDto(ticketResponseRepository.save(response));
    }

    @Override
    public void deleteResponse(Long ticketId, Long responseId) {
        TicketResponse response = ticketResponseRepository.findById(responseId)
                .orElseThrow(() -> new ResourceNotFoundException("Réponse non trouvée : " + responseId));

        if (!response.getTicket().getId().equals(ticketId)) {
            throw new ResourceNotFoundException("Cette réponse n'appartient pas au ticket " + ticketId);
        }

        ticketResponseRepository.delete(response);
    }

}