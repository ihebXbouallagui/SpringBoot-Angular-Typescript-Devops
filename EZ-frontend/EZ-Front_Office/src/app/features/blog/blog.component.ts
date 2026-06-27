import { Component, OnInit } from '@angular/core';
import { TicketPriority, TicketStatus, TicketType } from './ticket.enums';
import { Ticket } from './ticket.model';
import { TicketService } from './ticket.service';
import { finalize } from 'rxjs';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-blog',
  standalone: true,
  imports: [CommonModule,FormsModule,ReactiveFormsModule,DatePipe],
  templateUrl: './blog.component.html',
  styleUrl: './blog.component.scss'
})
export class BlogComponent implements OnInit{
  readonly currentUserId = 1; 
  viewMode: 'board' | 'list' = 'board';
  search = '';
  selectedType: TicketType | 'ALL' = 'ALL';
  selectedStatus: TicketStatus | 'ALL' = 'ALL';
  loading = false;
  errorMsg = '';
  tickets: Ticket[] = [];
  modalCreate = false;
  modalEdit = false;
  modalDetails = false;
  selectedTicket: Ticket | null = null;

  createModel = {
    title: '',
    description: '',
    ticketType: TicketType.BUG as TicketType
  };

  editModel = {
    title: '',
    description: ''
  };

  commentModel = {
    message: ''
  };
  readonly columns: { key: TicketStatus; label: string; icon: string }[] = [
    { key: TicketStatus.OPEN, label: 'To Do', icon: 'fas fa-circle-dot' },
    { key: TicketStatus.IN_PROGRESS, label: 'In Progress', icon: 'fas fa-spinner' },
    { key: TicketStatus.RESOLVED, label: 'Resolved', icon: 'fas fa-check-circle' },
    { key: TicketStatus.CLOSED, label: 'Closed', icon: 'fas fa-lock' }
  ];
  readonly allTypes = [TicketType.BUG, TicketType.FEATURE, TicketType.QUESTION, TicketType.TASK];
  readonly allStatuses = [TicketStatus.OPEN, TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CLOSED];
  constructor(private ticketService: TicketService) {}

  ngOnInit(): void {
    this.loadTickets();
  }
  loadTickets(): void {
    this.loading = true;
    this.errorMsg = '';
    this.ticketService.getTicketsCreatedBy(this.currentUserId)
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (data) => {
          this.tickets = (data || [])
            .filter((t) => t.createdById === this.currentUserId)
            .map((t) => ({ ...t, comments: t.comments || [] }))
            .sort((a, b) => new Date(b.updatedAt).getTime() - new Date(a.updatedAt).getTime());
        },
        error: (err) => {
          this.errorMsg = err?.error?.message || 'Failed to load tickets';
        }
      });
  }
  createTicket(): void {
    if (!this.createModel.title.trim() || !this.createModel.description.trim()) return;

    this.loading = true;
    this.ticketService.createTicket({
      title: this.createModel.title.trim(),
      description: this.createModel.description.trim(),
      ticketType: this.createModel.ticketType,
      createdById: this.currentUserId
    })
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => {
          this.closeCreate();
          this.loadTickets();
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.closeCreate();
            this.loadTickets();
          } else {
            this.errorMsg = this.getCreateErrorMessage(err);
          }
        }
      });
  }
  private getCreateErrorMessage(err: HttpErrorResponse): string {
    if (err.status === 409) {
      return 'A similar ticket already exists. Please update the existing ticket or change the title/description.';
    }

    return err?.error?.message || 'Create ticket failed';
  }
    updateTicket(): void {
    if (!this.selectedTicket) return;
    if (!this.canManageTicket(this.selectedTicket)) {
      this.errorMsg = this.manageRestrictionMessage(this.selectedTicket);
      return;
    }
    if (!this.editModel.title.trim() || !this.editModel.description.trim()) return;

    this.loading = true;
    this.ticketService.updateTicket(this.selectedTicket.id, {
      title: this.editModel.title.trim(),
      description: this.editModel.description.trim()
    })
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => {
          this.closeEdit();
          this.loadTickets();
        },
        error: (err) => {
          this.errorMsg = err?.error?.message || 'Update ticket failed';
        }
      });
  }
    deleteTicket(ticket: Ticket): void {
    if (!this.canManageTicket(ticket)) {
      this.errorMsg = this.manageRestrictionMessage(ticket);
      return;
    }

    const ok = confirm(`Delete ticket ${ticket.ticketKey}?`);
    if (!ok) return;

    this.loading = true;
    this.ticketService.deleteTicket(ticket.id)
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => this.loadTickets(),
        error: (err) => {
          this.errorMsg = err?.error?.message || 'Delete failed';
        }
      });
  }
    addComment(): void {
    if (!this.selectedTicket) return;
    if (!this.isOwner(this.selectedTicket)) {
      this.errorMsg = 'You can only comment on your own tickets.';
      return;
    }
    if (!this.commentModel.message.trim()) return;

    this.loading = true;
    this.ticketService.addResponse(this.selectedTicket.id, {
      authorId: this.currentUserId,
      message: this.commentModel.message.trim()
    })
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => {
          this.commentModel.message = '';
          this.refreshSelectedTicket();
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.commentModel.message = '';
            this.refreshSelectedTicket();
          } else {
            this.errorMsg = err?.error?.message || 'Add comment failed';
          }
        }
      });
  }
  refreshSelectedTicket(): void {
    if (!this.selectedTicket) return;

    this.ticketService.getTicketById(this.selectedTicket.id).subscribe({
      next: (ticket) => {
        if (!this.isOwner(ticket)) {
          this.closeDetails();
          this.errorMsg = 'This ticket is not available in your account.';
          return;
        }

        this.selectedTicket = { ...ticket, comments: ticket.comments || [] };
        const index = this.tickets.findIndex((t) => t.id === ticket.id);
        if (index >= 0) this.tickets[index] = this.selectedTicket;
      }
    });
  }

  onCreateTicket(): void {
    this.modalCreate = true;
    this.errorMsg = '';
  }

  closeCreate(): void {
    this.modalCreate = false;
    this.createModel.title = '';
    this.createModel.description = '';
    this.createModel.ticketType = TicketType.BUG;
  }

  onEditTicket(ticket: Ticket): void {
    if (!this.canManageTicket(ticket)) {
      this.errorMsg = this.manageRestrictionMessage(ticket);
      return;
    }

    this.selectedTicket = ticket;
    this.modalEdit = true;
    this.errorMsg = '';

    this.editModel.title = ticket.title;
    this.editModel.description = ticket.description;
  }

  closeEdit(): void {
    this.modalEdit = false;
    this.selectedTicket = null;
  }

  onOpenTicket(ticket: Ticket): void {
    if (!this.isOwner(ticket)) {
      this.errorMsg = 'You can only view your own tickets.';
      return;
    }

    this.selectedTicket = ticket;
    this.modalDetails = true;
    this.errorMsg = '';
    this.refreshSelectedTicket();
  }

  closeDetails(): void {
    this.modalDetails = false;
    this.selectedTicket = null;
    this.commentModel.message = '';
  }
  get filteredTickets(): Ticket[] {
    const q = this.search.trim().toLowerCase();

    return this.tickets.filter((t) => {
      const matchesSearch =
        !q ||
        (t.ticketKey || '').toLowerCase().includes(q) ||
        (t.title || '').toLowerCase().includes(q) ||
        (t.description || '').toLowerCase().includes(q) ||
        (t.ticketStatus || '').toLowerCase().includes(q);

      const matchesType = this.selectedType === 'ALL' || t.ticketType === this.selectedType;
      const matchesStatus = this.selectedStatus === 'ALL' || t.ticketStatus === this.selectedStatus;

      return this.isOwner(t) && matchesSearch && matchesType && matchesStatus;
    });
  }
  get totalTickets(): number {
    return this.filteredTickets.length;
  }

  ticketsInColumn(status: TicketStatus): Ticket[] {
    return this.filteredTickets.filter((t) => t.ticketStatus === status);
  }

  countByStatus(status: TicketStatus): number {
    return this.filteredTickets.filter((t) => t.ticketStatus === status).length;
  }
  isOwner(ticket: Ticket): boolean {
    return ticket.createdById === this.currentUserId;
  }
  canManageTicket(ticket: Ticket): boolean {
    return this.isOwner(ticket) && ticket.ticketStatus === TicketStatus.OPEN;
  }
  manageRestrictionMessage(ticket: Ticket): string {
    if (!this.isOwner(ticket)) return 'You can only manage your own tickets.';
    if (ticket.ticketStatus !== TicketStatus.OPEN) {
      return 'Only OPEN tickets can be updated or deleted.';
    }
    return '';
  }
  manageRestrictionTitle(ticket: Ticket): string {
    return this.canManageTicket(ticket) ? 'Edit or delete ticket' : this.manageRestrictionMessage(ticket);
  }
  statusPillClass(status: TicketStatus): string {
    switch (status) {
      case TicketStatus.OPEN:
        return 'pill pill-open';
      case TicketStatus.IN_PROGRESS:
        return 'pill pill-progress';
      case TicketStatus.RESOLVED:
        return 'pill pill-resolved';
      case TicketStatus.CLOSED:
        return 'pill pill-closed';
      default:
        return 'pill';
    }
  }
  priorityClass(priority: TicketPriority): string {
    switch (priority) {
      case TicketPriority.CRITICAL:
        return 'prio prio-critical';
      case TicketPriority.HIGH:
        return 'prio prio-high';
      case TicketPriority.MEDIUM:
        return 'prio prio-medium';
      case TicketPriority.LOW:
        return 'prio prio-low';
      default:
        return 'prio';
    }
  }
  typeIcon(type: TicketType): string {
    switch (type) {
      case TicketType.BUG:
        return 'fas fa-bug';
      case TicketType.FEATURE:
        return 'fas fa-sparkles';
      case TicketType.QUESTION:
        return 'fas fa-circle-question';
      case TicketType.TASK:
        return 'fas fa-list-check';
      default:
        return 'fas fa-ticket';
    }
  }
  getCommentsCount(ticket: Ticket): number {
    return (ticket.comments || []).length;
  }

}
