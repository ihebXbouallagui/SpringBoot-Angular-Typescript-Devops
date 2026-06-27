import { CommonModule, DatePipe } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { Ticket } from './ticket.model';
import { TicketPriority, TicketStatus, TicketType } from './ticket.enums';
import { TicketService } from './ticket.service';
import { finalize } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

interface TicketCard {
  id: number;
  ticketKey: string;
  title: string;
  description: string;
  ticketType: TicketType;
  ticketStatus: TicketStatus;
  ticketPriority: TicketPriority;
  createdById: number;
  assignedToId?: number | null;
  createdAt: Date;
  updatedAt: Date;
  commentsCount: number;
}


@Component({
  selector: 'app-blog-tickets',
  standalone: true,
  imports: [CommonModule,FormsModule,ReactiveFormsModule,DatePipe],
  templateUrl: './blog-tickets.component.html',
  styleUrl: './blog-tickets.component.scss'
})
export class BlogTicketsComponent {
  // UI state (static for now)
  viewMode: 'board' | 'list' = 'board';
  search = '';
  selectedType: TicketType | 'ALL' = 'ALL';
  selectedPriority: TicketPriority | 'ALL' = 'ALL';

  // Demo data (replace later with your TicketService)
  loading = false;
  errorMsg = '';
  tickets: Ticket[]=[];

  modalCreate = false;
  modalEdit = false;
  modalDetails = false;

  selectedTicket: Ticket | null =null;
  createModel={
    title: '',
    description: '',
    ticketType: TicketType.BUG as TicketType,
    createdById: 1
  };
  editModel ={
    title: '',
    description: '',
    assignedToId: null as number | null
  };
  commentModel = {
    authorId: 1,
    message: '',
    newStatus: '' as '' | TicketStatus
  }

  // Board columns (Jira-like)
  readonly columns: { key: TicketStatus; label: string; icon: string }[] = [
    { key: TicketStatus.OPEN, label: 'To Do', icon: 'fas fa-circle-dot' },
    { key: TicketStatus.IN_PROGRESS, label: 'In Progress', icon: 'fas fa-spinner' },
    { key: TicketStatus.RESOLVED, label: 'Resolved', icon: 'fas fa-check-circle' },
    { key: TicketStatus.CLOSED, label: 'Closed', icon: 'fas fa-lock' }
  ];
  readonly allTypes = [TicketType.BUG, TicketType.FEATURE, TicketType.QUESTION, TicketType.TASK];
  readonly allPriorities = [TicketPriority.CRITICAL, TicketPriority.HIGH, TicketPriority.MEDIUM, TicketPriority.LOW];
  readonly allStatuses = [TicketStatus.OPEN, TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED, TicketStatus.CLOSED];
  readonly STATUS = {
    OPEN: 'OPEN' as TicketStatus,
    IN_PROGRESS: 'IN_PROGRESS' as TicketStatus,
    RESOLVED: 'RESOLVED' as TicketStatus,
    CLOSED: 'CLOSED' as TicketStatus
  };
  constructor(private ticketService: TicketService) {}
  ngOnInit(): void{
    this.loadTickets();
  }
  saveCreate(): void {
    this.errorMsg = '';

    const title = (this.createModel.title || '').trim();
    const description = (this.createModel.description || '').trim();
    const ticketType = this.createModel.ticketType;
    const createdById = Number(this.createModel.createdById);

    // ✅ validations
    if (!title || !description) {
      this.errorMsg = 'Title and description are required';
      return;
    }
    if (!Number.isFinite(createdById) || createdById <= 0) {
      this.errorMsg = 'createdById is required and must be a valid number';
      return;
    }

    this.loading = true;

    this.ticketService.createTicket({
      title,
      description,
      ticketType,
      createdById
    })
    .pipe(finalize(() => (this.loading = false)))
    .subscribe({
      next: () => {
        // close + reset + reload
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
  loadTickets(): void {
    this.loading = true;
    this.errorMsg = '';

    this.ticketService.getAllTickets()
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (data) => {
          // ensure comments array exists
          this.tickets = (data || []).map(t => ({
            ...t,
            comments: t.comments || []
          }));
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
      title: this.createModel.title,
      description: this.createModel.description,
      ticketType: this.createModel.ticketType,
      createdById: 1
    })
    .pipe(finalize(() => (this.loading = false)))
    .subscribe({
      next: () => {
        this.closeCreate();
        this.loadTickets();
      },
      error: (err) => {
        this.errorMsg = err?.error?.message || 'Create ticket failed';
      }
    });
  }
    updateTicket(): void {
    if (!this.selectedTicket) return;

    this.loading = true;
    this.ticketService.updateTicket(this.selectedTicket.id, {
      title: this.editModel.title,
      description: this.editModel.description,
      assignedToId: this.editModel.assignedToId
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
    if (!this.commentModel.message.trim()) return;

    this.loading = true;
    this.ticketService.addResponse(this.selectedTicket.id, {
      authorId: Number(this.commentModel.authorId),
      message: this.commentModel.message,
      newStatus: this.commentModel.newStatus || undefined
    })
    .pipe(finalize(() => (this.loading = false)))
    .subscribe({
      next: () => {
        this.commentModel.message = '';
        this.commentModel.newStatus = '';
        // refresh ticket details from API to get updated comments & status
        this.refreshSelectedTicket();
      },
      error: (err) => {
        if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
          this.commentModel.message = '';
          this.commentModel.newStatus = '';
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
      next: (t) => {
        this.selectedTicket = { ...t, comments: t.comments || [] };
        // also update list cache
        const idx = this.tickets.findIndex(x => x.id === t.id);
        if (idx >= 0) this.tickets[idx] = this.selectedTicket;
      }
    });
  }
  submitted = false;

  onCreateTicket(): void {
    this.modalCreate = true;
    this.errorMsg = '';
    this.submitted = false;
  }
  closeCreate(): void {
    this.modalCreate = false;
    this.submitted = false;
    this.createModel.title = '';
    this.createModel.description = '';
    this.createModel.ticketType = TicketType.BUG;
  }

  submitCreate(): void {
    this.submitted = true;
    if (!this.createModel.title.trim() || !this.createModel.description.trim()) return;
    this.saveCreate();
  }

  onEditTicket(ticket: Ticket): void {
    this.selectedTicket = ticket;
    this.modalEdit = true;
    this.errorMsg = '';

    this.editModel.title = ticket.title;
    this.editModel.description = ticket.description;
    this.editModel.assignedToId = ticket.assignedToId ?? null;
  }
  closeEdit(): void {
    this.modalEdit = false;
    this.selectedTicket = null;
  }

  onOpenTicket(ticket: Ticket): void {
    this.selectedTicket = ticket;
    this.modalDetails = true;
    this.errorMsg = '';
    this.refreshSelectedTicket();
  }
  closeDetails(): void {
    this.modalDetails = false;
    this.selectedTicket = null;
    this.commentModel.message = '';
    this.commentModel.newStatus = '';
  }
  get filteredTickets(): Ticket[] {
    const q = this.search.trim().toLowerCase();

    return this.tickets.filter(t => {
      const matchesSearch =
        !q ||
        (t.ticketKey || '').toLowerCase().includes(q) ||
        (t.title || '').toLowerCase().includes(q) ||
        (t.description || '').toLowerCase().includes(q);

      const matchesType = this.selectedType === 'ALL' || t.ticketType === this.selectedType;
      const matchesPriority = this.selectedPriority === 'ALL' || t.ticketPriority === this.selectedPriority;

      return matchesSearch && matchesType && matchesPriority;
    });
  }
  get totalTickets(): number {
    return this.filteredTickets.length;
  }

  ticketsInColumn(status: TicketStatus): Ticket[] {
    return this.filteredTickets.filter(t => t.ticketStatus === status);
  }

  countByStatus(status: TicketStatus): number {
    return this.filteredTickets.filter(t => t.ticketStatus === status).length;
  }

  countUnassigned(): number {
    return this.filteredTickets.filter(t => !t.assignedToId).length;
  }

  countCritical(): number {
    return this.filteredTickets.filter(t => t.ticketPriority === TicketPriority.CRITICAL).length;
  }
  statusPillClass(status: TicketStatus): string {
    switch (status) {
      case TicketStatus.OPEN: return 'pill pill-open';
      case TicketStatus.IN_PROGRESS: return 'pill pill-progress';
      case TicketStatus.RESOLVED: return 'pill pill-resolved';
      case TicketStatus.CLOSED: return 'pill pill-closed';
      default: return 'pill';
    }
  }

  priorityClass(p: TicketPriority): string {
    switch (p) {
      case TicketPriority.CRITICAL: return 'prio prio-critical';
      case TicketPriority.HIGH: return 'prio prio-high';
      case TicketPriority.MEDIUM: return 'prio prio-medium';
      case TicketPriority.LOW: return 'prio prio-low';
      default: return 'prio';
    }
  }

  typeIcon(type: TicketType): string {
    switch (type) {
      case TicketType.BUG: return 'fas fa-bug';
      case TicketType.FEATURE: return 'fas fa-sparkles';
      case TicketType.QUESTION: return 'fas fa-circle-question';
      case TicketType.TASK: return 'fas fa-list-check';
      default: return 'fas fa-ticket';
    }
  }

  getCommentsCount(t: Ticket): number {
    return (t.comments || []).length;
  }

  // optional shortcuts (buttons in UI)
  onAssign(t: Ticket): void {
    this.onEditTicket(t);
  }
  onTransition(t: Ticket): void {
    this.onOpenTicket(t);
  }
}
