import { Component, OnInit, inject, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ChatService, ChatConversation, ChatContent } from '../../core/services/chat.service';
import { catchError, of } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-chat-widget',
  imports: [CommonModule, FormsModule],
  templateUrl: './chat-widget.component.html',
  styleUrl: './chat-widget.component.scss'
})
export class ChatWidgetComponent implements OnInit, AfterViewChecked {
  private readonly chatService = inject(ChatService);
  
  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;
  private shouldScroll = false;

  isOpen = false;
  isMinimized = false;
  currentUserId = 1;
  
  conversation: ChatConversation | null = null;
  messages: ChatContent[] = [];
  userMessage = '';
  loading = false;
  sending = false;
  hasUnread = false;

  ngOnInit(): void {
    // Initialisation différée pour éviter les erreurs
    setTimeout(() => {
      this.initializeChat();
    }, 1000);
  }

  ngAfterViewChecked(): void {
    if (this.shouldScroll) {
      this.scrollToBottom();
      this.shouldScroll = false;
    }
  }

  initializeChat(): void {
    this.chatService.getConversationsByUser(this.currentUserId).pipe(
      catchError(() => of([]))
    ).subscribe({
      next: (conversations) => {
        if (conversations.length > 0) {
          this.conversation = conversations[0];
          this.loadMessages();
        } else {
          this.startNewConversation();
        }
      }
    });
  }

  startNewConversation(): void {
    this.chatService.startConversation(this.currentUserId).pipe(
      catchError(() => of(null))
    ).subscribe({
      next: (conv) => {
        if (conv) {
          this.conversation = conv;
          this.messages = [{
            idMessage: 0,
            senderMessage: 'BOT',
            messageText: '👋 Bonjour! Je suis votre assistant virtuel EZ-Learning. Comment puis-je vous aider aujourd\'hui?',
            sentAt: new Date().toISOString()
          }];
          this.shouldScroll = true;
        }
      }
    });
  }

  loadMessages(): void {
    if (!this.conversation) return;
    
    this.chatService.getMessages(this.conversation.idConversation).pipe(
      catchError(() => of([]))
    ).subscribe({
      next: (msgs) => {
        this.messages = msgs;
        this.shouldScroll = true;
      }
    });
  }

  toggleChat(): void {
    this.isOpen = !this.isOpen;
    this.isMinimized = false;
    this.hasUnread = false;
    
    if (this.isOpen && this.messages.length === 0 && !this.conversation) {
      this.initializeChat();
    }
  }

  minimizeChat(): void {
    this.isMinimized = true;
  }

  maximizeChat(): void {
    this.isMinimized = false;
  }

  closeChat(): void {
    this.isOpen = false;
    this.isMinimized = false;
  }

  sendMessage(): void {
    if (!this.userMessage.trim() || !this.conversation || this.sending) return;

    const messageText = this.userMessage.trim();
    this.userMessage = '';
    this.sending = true;

    const tempMessage: ChatContent = {
      senderMessage: 'USER',
      messageText: messageText,
      sentAt: new Date().toISOString()
    };
    this.messages.push(tempMessage);
    this.shouldScroll = true;

    this.chatService.addMessage(this.conversation.idConversation, messageText, 'USER').pipe(
      catchError(() => of(null))
    ).subscribe({
      next: () => {
        this.loadMessages();
        this.sending = false;
      },
      error: () => {
        this.messages.pop();
        this.sending = false;
      }
    });
  }

  private scrollToBottom(): void {
    try {
      if (this.messagesContainer?.nativeElement) {
        this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
      }
    } catch(err) { }
  }

  formatTime(date: string): string {
    if (!date) return '';
    try {
      const d = new Date(date);
      return d.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
    } catch {
      return '';
    }
  }
}
