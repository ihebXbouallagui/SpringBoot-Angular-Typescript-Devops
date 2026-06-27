export interface TicketComment {
  id: number;
  authorId: number;
  message: string;
  createdAt: string;
  updatedAt?: string;
}
