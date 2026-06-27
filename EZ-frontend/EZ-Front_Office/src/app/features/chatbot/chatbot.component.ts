import { Component, OnInit, ViewChild, ElementRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { ChatbotService, ChatMessage } from '../../core/services/chatbot.service';

@Component({
  standalone: true,
  selector: 'app-chatbot',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './chatbot.component.html',
  styleUrl: './chatbot.component.scss'
})
export class ChatbotComponent implements OnInit {
  private readonly chatbotService = inject(ChatbotService);
  
  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;

  messages: ChatMessage[] = [];
  newMessage = '';
  isTyping = false;
  loading = false;

  ngOnInit(): void {
    // Welcome message
    this.messages.push({
      text: 'Bonjour! Je suis votre assistant virtuel. Comment puis-je vous aider aujourd\'hui?',
      isUser: false,
      timestamp: new Date()
    });
  }

  sendMessage(): void {
    if (!this.newMessage.trim() || this.loading) return;

    // Add user message
    this.messages.push({
      text: this.newMessage,
      isUser: true,
      timestamp: new Date()
    });

    const userMessage = this.newMessage;
    this.newMessage = '';
    this.scrollToBottom();

    // Show typing indicator
    this.isTyping = true;
    this.loading = true;

    // Call backend API
    this.chatbotService.sendMessage(userMessage).subscribe({
      next: (response) => {
        this.isTyping = false;
        this.loading = false;
        
        // Add bot response
        this.messages.push({
          text: response.message,
          isUser: false,
          timestamp: new Date(response.timestamp)
        });
        
        this.scrollToBottom();
      },
      error: (error) => {
        console.error('Error sending message:', error);
        this.isTyping = false;
        this.loading = false;
        
        // Fallback response
        this.messages.push({
          text: 'Désolé, je rencontre un problème technique. Veuillez réessayer dans quelques instants.',
          isUser: false,
          timestamp: new Date()
        });
        
        this.scrollToBottom();
      }
    });
  }

  startNewConversation(): void {
    this.messages = [];
    this.messages.push({
      text: 'Bonjour! Je suis votre assistant virtuel. Comment puis-je vous aider aujourd\'hui?',
      isUser: false,
      timestamp: new Date()
    });
  }

  formatTime(date: Date): string {
    return date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      if (this.messagesContainer) {
        this.messagesContainer.nativeElement.scrollTop =
          this.messagesContainer.nativeElement.scrollHeight;
      }
    }, 100);
  }
}
