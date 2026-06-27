import { TicketComment } from "./ticket-comment.model";
import { TicketPriority, TicketStatus, TicketType } from "./ticket.enums";

export interface Ticket {
  id: number;
  ticketKey: string;
  title: string;
  description: string;

  ticketType: TicketType;      
  ticketStatus: TicketStatus;  
  ticketPriority: TicketPriority; 
  createdById: number;
  assignedToId: number | null;

  createdAt: string;
  updatedAt: string;

  comments: TicketComment[];
}
