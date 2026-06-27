package tn.esprit.ezlearning.ticketservice.service;

import org.springframework.stereotype.Service;
import tn.esprit.ezlearning.ticketservice.entity.Ticket;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketPriority;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketStatus;
import tn.esprit.ezlearning.ticketservice.entity.enums.TicketType;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class TicketPriorityEngine {
    private static final Map<TicketType,Integer> TYPE_PRIORITY = Map.of(
            TicketType.BUG,20,
            TicketType.TASK,12,
            TicketType.FEATURE,10,
            TicketType.QUESTION,5
    );
    private static final Map<String, Integer> KEYWORDS = Map.ofEntries(
            Map.entry("security", 35),
            Map.entry("vulnerability", 35),
            Map.entry("payment", 25),
            Map.entry("checkout", 25),
            Map.entry("login", 18),
            Map.entry("auth", 18),
            Map.entry("crash", 22),
            Map.entry("freeze", 16),
            Map.entry("500", 20),
            Map.entry("timeout", 16),
            Map.entry("data loss", 30),
            Map.entry("production", 18),
            Map.entry("prod", 18),
            Map.entry("down", 28),
            Map.entry("blocked", 20),
            Map.entry("urgent", 18),
            Map.entry("asap", 12)
    );
    private static final int POINTS_PER_DAY_OPEN=4;

    private static final int UNASSIGNED_OLD_BONUS=8;

    public TicketPriority computePriority(Ticket ticket) {
        int score=computeScore(ticket);
        return mapScore(score);
    }
    private int computeScore(Ticket ticket) {
        int score=0;
        if(ticket.getType()!=null){
            score+=TYPE_PRIORITY.get(ticket.getType());
        }
        String text=ticket.getTitle()+" "+ticket.getDescription();
        text=text.toLowerCase();
        for(var e: KEYWORDS.entrySet()) {
            if(text.contains(e.getKey())) {
                score+=e.getValue();
            }
        }
        if(ticket.getCreatedAt()!=null && (ticket.getStatus().equals(TicketStatus.OPEN) || ticket.getStatus().equals(TicketStatus.IN_PROGRESS))){
            long days= Duration.between(ticket.getCreatedAt(), Instant.now()).toDays();
            score+=(int)(days*POINTS_PER_DAY_OPEN);
            if(ticket.getAssignedToId()==null && days>1){
                score+=UNASSIGNED_OLD_BONUS;
            }
        }
        return Math.min(100,score);

    }
    private TicketPriority mapScore(int score) {
        if(score>=75) return TicketPriority.CRITICAL;
        if(score>=55) return TicketPriority.HIGH;
        if(score>=30) return TicketPriority.MEDIUM;
        return TicketPriority.LOW;
    }
}
