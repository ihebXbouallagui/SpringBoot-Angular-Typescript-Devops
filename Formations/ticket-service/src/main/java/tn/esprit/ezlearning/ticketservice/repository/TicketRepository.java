package tn.esprit.ezlearning.ticketservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket,Long> {
    Optional<Ticket> findByTicketKey(String ticketKey);

    List<Ticket> findAllByCreatedById(Long createdById);
    List<Ticket> findAllByStatus(TicketStatus status);
    List<Ticket> findAllByAssignedToId(Long assignedToId);
}
