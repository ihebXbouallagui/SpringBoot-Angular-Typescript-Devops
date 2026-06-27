import { Component, OnInit, ViewChild, ElementRef, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DirectMessageService, DirectMessage } from '../../core/services/direct-message.service';
import { UserService, User } from '../../core/services/user.service';
import { CommunicationService, Communication } from '../../core/services/communication.service';

@Component({
  standalone: true,
  selector: 'app-messaging',
  imports: [CommonModule, FormsModule],
  templateUrl: './messaging.component.html',
  styleUrl: './messaging.component.scss'
})
export class MessagingComponent implements OnInit {
  private readonly messageService = inject(DirectMessageService);
  public readonly userService = inject(UserService);
  private readonly communicationService = inject(CommunicationService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;

  // Navigation state
  activeSection: 'home' | 'messages' | 'chatbot' | 'notifications' = 'home';
  showNewConversationModal = false;
  newConversationRecipientId: number | null = null;
  newConversationMessage = '';
  creatingConversation = false;

  // Current user from service
  currentUserId: number = 1;
  currentUserName: string = 'User 1';
  currentUser: User | null = null;

  // List view state
  conversations: any[] = [];
  filteredConversations: any[] = [];
  selectedConversationUserId: number | null = null;
  selectedConversationName: string = '';
  messages: DirectMessage[] = [];
  newMessage = '';
  loading = false;
  sending = false;
  error: string | null = null;
  searchQuery = '';

  // Available users to start new conversations
  availableUsers: User[] = [];
  filteredUsers: User[] = [];
  userSearchQuery = '';
  showUserDropdown = false;
  
  // Notifications
  notifications: Communication[] = [];
  filteredNotifications: Communication[] = [];
  notificationSearchQuery = '';
  unreadNotificationsCount = 0;
  unreadMessagesCount = 0;
  
  // User map for quick lookups
  private userMap: Map<number, User> = new Map();

  ngOnInit(): void {
    this.initializeUsers();
    this.loadNotifications();
  }

  setActiveSection(section: 'home' | 'messages' | 'chatbot' | 'notifications'): void {
    this.activeSection = section;
    this.searchQuery = '';
    this.notificationSearchQuery = '';
    this.userSearchQuery = '';
    
    if (section === 'chatbot') {
      this.router.navigate(['/chatbot']);
    } else if (section === 'notifications') {
      this.loadNotifications();
    } else if (section === 'messages') {
      this.loadConversations();
    }
  }

  goToHome(): void {
    this.activeSection = 'home';
    this.selectedConversationUserId = null;
    this.searchQuery = '';
  }

  filterConversations(): void {
    if (!this.searchQuery.trim()) {
      this.filteredConversations = this.conversations;
    } else {
      const query = this.searchQuery.toLowerCase();
      this.filteredConversations = this.conversations.filter(conv =>
        conv.partnerName.toLowerCase().includes(query) ||
        conv.lastMessage.toLowerCase().includes(query)
      );
    }
  }

  filterNotifications(): void {
    if (!this.notificationSearchQuery.trim()) {
      this.filteredNotifications = this.notifications;
    } else {
      const query = this.notificationSearchQuery.toLowerCase();
      this.filteredNotifications = this.notifications.filter(notif =>
        notif.subject.toLowerCase().includes(query) ||
        notif.message.toLowerCase().includes(query) ||
        (notif.senderName && notif.senderName.toLowerCase().includes(query))
      );
    }
  }

  filterUsers(): void {
    if (!this.userSearchQuery.trim()) {
      this.filteredUsers = this.availableUsers;
    } else {
      const query = this.userSearchQuery.toLowerCase();
      this.filteredUsers = this.availableUsers.filter(user =>
        (user.firstName?.toLowerCase().includes(query) || false) ||
        (user.lastName?.toLowerCase().includes(query) || false) ||
        (user.username?.toLowerCase().includes(query) || false) ||
        (user.email?.toLowerCase().includes(query) || false)
      );
    }
  }

  onRecipientInputFocus(): void {
    this.showUserDropdown = true;
    if (this.filteredUsers.length === 0 && this.availableUsers.length > 0) {
      this.filteredUsers = this.availableUsers;
    }
  }

  onRecipientInputBlur(): void {
    // Delay to allow click on dropdown item
    setTimeout(() => {
      this.showUserDropdown = false;
    }, 200);
  }

  openNewConversationModal(): void {
    this.showNewConversationModal = true;
    this.newConversationRecipientId = null;
    this.newConversationMessage = '';
    this.userSearchQuery = '';
    this.showUserDropdown = false;
    this.filteredUsers = this.availableUsers;
    this.error = null;
  }

  closeNewConversationModal(): void {
    this.showNewConversationModal = false;
    this.newConversationRecipientId = null;
    this.newConversationMessage = '';
    this.userSearchQuery = '';
    this.showUserDropdown = false;
    this.filteredUsers = [];
    this.creatingConversation = false;
    this.error = null;
  }

  selectRecipient(user: User): void {
    this.newConversationRecipientId = user.id || user.idUser || 0;
    this.userSearchQuery = this.userService.getFullName(user);
    this.showUserDropdown = false;
    this.filteredUsers = [];
  }

  sendNewConversationMessage(): void {
    if (!this.newConversationRecipientId || !this.newConversationMessage.trim() || this.sending) {
      this.error = 'Veuillez sélectionner un destinataire et saisir un message.';
      this.cdr.detectChanges();
      return;
    }

    if (this.newConversationMessage.trim().length < 1) {
      this.error = 'Le message ne peut pas être vide.';
      this.cdr.detectChanges();
      return;
    }

    this.sending = true;
    this.error = null;

    const recipient = this.availableUsers.find(u => u.idUser === this.newConversationRecipientId);
    const recipientName = recipient ? this.userService.getFullName(recipient) : 'User';

    this.messageService.sendMessage(
      this.currentUserId,
      this.newConversationRecipientId,
      this.newConversationMessage.trim(),
      this.currentUserName,
      recipientName
    ).subscribe({
      next: () => {
        const recipientId = this.newConversationRecipientId;
        this.closeNewConversationModal();
        this.sending = false;
        
        // Recharger les conversations
        this.loadConversations();
        
        // Attendre que les conversations soient chargées puis ouvrir la conversation
        setTimeout(() => {
          this.setActiveSection('messages');
          if (recipientId) {
            this.selectConversation(recipientId);
          }
        }, 500);
        
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error creating conversation:', err);
        this.error = 'Erreur lors de l\'envoi du message. Vérifiez que le backend est démarré.';
        this.sending = false;
        this.cdr.detectChanges();
      }
    });
  }

  createNewConversation(): void {
    if (!this.newConversationRecipientId || !this.newConversationMessage.trim() || this.creatingConversation) {
      return;
    }

    this.creatingConversation = true;
    this.error = null;

    const recipient = this.availableUsers.find(u => u.idUser === this.newConversationRecipientId);
    const recipientName = recipient ? this.userService.getFullName(recipient) : 'User';

    this.messageService.sendMessage(
      this.currentUserId,
      this.newConversationRecipientId,
      this.newConversationMessage.trim(),
      this.currentUserName,
      recipientName
    ).subscribe({
      next: () => {
        this.closeNewConversationModal();
        this.setActiveSection('messages');
        this.loadConversations();
        setTimeout(() => {
          this.selectConversation(this.newConversationRecipientId!);
        }, 500);
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error creating conversation:', err);
        this.error = 'Erreur lors de l\'envoi du message. Veuillez réessayer.';
        this.creatingConversation = false;
        this.cdr.detectChanges();
      }
    });
  }

  loadNotifications(): void {
    this.communicationService.getAll().subscribe({
      next: (notifications) => {
        this.notifications = notifications.sort((a, b) => 
          new Date(b.createdAt || '').getTime() - new Date(a.createdAt || '').getTime()
        );
        this.filteredNotifications = this.notifications;
        this.unreadNotificationsCount = notifications.filter(n => !n.isRead).length;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error loading notifications:', err);
      }
    });
  }

  markNotificationAsRead(notification: Communication): void {
    if (!notification.isRead) {
      this.communicationService.markAsRead(notification.idCommunication).subscribe({
        next: () => {
          notification.isRead = true;
          this.unreadNotificationsCount = Math.max(0, this.unreadNotificationsCount - 1);
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error marking notification as read:', err);
        }
      });
    }
  }

  deleteNotification(id: number): void {
    this.communicationService.delete(id).subscribe({
      next: () => {
        this.notifications = this.notifications.filter(n => n.idCommunication !== id);
        this.loadNotifications();
      },
      error: (err) => {
        console.error('Error deleting notification:', err);
      }
    });
  }

  getNotificationIcon(type: string): string {
    switch (type) {
      case 'ANNOUNCE': return '📢';
      case 'ALERT': return '⚠️';
      case 'MESSAGE': return '💬';
      default: return '📬';
    }
  }

  getNotificationClass(type: string): string {
    switch (type) {
      case 'ANNOUNCE': return 'notification-announce';
      case 'ALERT': return 'notification-alert';
      case 'MESSAGE': return 'notification-message';
      default: return '';
    }
  }

  private initializeUsers(): void {
    this.userService.getCurrentUser().subscribe(user => {
      if (user) {
        this.currentUser = user;
        this.currentUserId = user.idUser;
        this.currentUserName = this.userService.getFullName(user);
      }
    });

    // Load available users for starting new conversations
    this.loadAvailableUsers();
    
    // Load existing conversations
    this.loadConversations();
  }

  private loadAvailableUsers(): void {
    console.log('Loading available users...');
    this.userService.getAllActiveUsersExcept(this.currentUserId).subscribe({
      next: (users) => {
        console.log('Loaded users:', users);
        this.availableUsers = users;
        this.filteredUsers = users;
        // Create user map for quick lookups
        users.forEach(user => {
          const userId = user.id || user.idUser;
          if (userId) {
            this.userMap.set(userId, user);
          }
        });
        console.log('Available users count:', this.availableUsers.length);
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error loading users:', err);
        console.error('Error details:', err.message, err.status);
        this.error = 'Erreur lors du chargement des utilisateurs. Vérifiez que le backend est démarré.';
        this.cdr.detectChanges();
      }
    });
  }

  loadConversations(): void {
    this.loading = true;
    this.error = null;
    
    // Charger à la fois les messages reçus ET envoyés
    this.messageService.getReceivedMessages(this.currentUserId).subscribe({
      next: (receivedMessages) => {
        this.messageService.getSentMessages(this.currentUserId).subscribe({
          next: (sentMessages) => {
            // Combiner tous les messages
            const allMessages = [...receivedMessages, ...sentMessages];
            
            if (allMessages && allMessages.length > 0) {
              const groups = new Map();
              
              allMessages.forEach(msg => {
                // Déterminer l'ID du partenaire de conversation
                const partnerId = msg.senderId === this.currentUserId ? msg.receiverId : msg.senderId;
                
                if (!groups.has(partnerId)) {
                  groups.set(partnerId, []);
                }
                groups.get(partnerId)!.push(msg);
              });

              this.conversations = Array.from(groups.entries()).map(([partnerId, msgs]: [number, any[]]) => {
                // Trier les messages par date
                msgs.sort((a: any, b: any) => new Date(a.sentAt).getTime() - new Date(b.sentAt).getTime());
                
                const partnerUser = this.userMap.get(partnerId);
                const lastMsg = msgs[msgs.length - 1];
                
                const partnerName = partnerUser 
                  ? this.userService.getFullName(partnerUser) 
                  : (lastMsg.senderId === this.currentUserId ? lastMsg.receiverName : lastMsg.senderName) || 'User';
                
                const unreadCount = msgs.filter((m: any) => !m.isRead && m.receiverId === this.currentUserId).length;
                
                return {
                  partnerId,
                  partnerUser,
                  partnerName,
                  lastMessage: lastMsg.messageText,
                  unreadCount,
                  lastMessageTime: lastMsg.sentAt
                };
              });
              
              // Trier les conversations par date du dernier message
              this.conversations.sort((a, b) => 
                new Date(b.lastMessageTime).getTime() - new Date(a.lastMessageTime).getTime()
              );
              
              this.unreadMessagesCount = this.conversations.reduce((sum, conv) => sum + conv.unreadCount, 0);
            } else {
              this.conversations = [];
              this.unreadMessagesCount = 0;
            }

            this.filteredConversations = this.conversations;
            this.loading = false;
            this.cdr.detectChanges();
          },
          error: (err) => {
            console.error('Error loading sent messages:', err);
            this.loading = false;
            this.cdr.detectChanges();
          }
        });
      },
      error: (err) => {
        console.error('Error loading received messages:', err);
        this.conversations = [];
        this.unreadMessagesCount = 0;
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  selectConversation(partnerId: number): void {
    this.selectedConversationUserId = partnerId;
    const conv = this.conversations.find(c => c.partnerId === partnerId);
    this.selectedConversationName = conv?.partnerName || 'User';
    this.loadMessages(partnerId);
  }

  loadMessages(partnerId: number): void {
    this.messageService.getConversation(this.currentUserId, partnerId).subscribe({
      next: (messages) => {
        this.messages = messages;
        
        // Mark unread messages as read
        messages.forEach(msg => {
          if (!msg.isRead && msg.receiverId === this.currentUserId) {
            this.messageService.markAsRead(msg.idMessage!).subscribe();
          }
        });

        this.scrollToBottom();
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Erreur lors du chargement des messages';
        this.cdr.detectChanges();
      }
    });
  }

  sendMessage(): void {
    if (!this.newMessage.trim() || !this.selectedConversationUserId || this.sending) {
      return;
    }

    const messageText = this.newMessage.trim();
    const partnerId = this.selectedConversationUserId;
    const partnerName = this.conversations.find(c => c.partnerId === partnerId)?.partnerName || 'User';

    this.newMessage = '';
    this.sending = true;
    this.error = null;

    this.messageService.sendMessage(
      this.currentUserId,
      partnerId,
      messageText,
      this.currentUserName,
      partnerName
    ).subscribe({
      next: (message) => {
        // Ajouter le message à l'interface
        this.messages.push(message);
        this.scrollToBottom();
        this.sending = false;
        
        // Recharger les conversations pour mettre à jour le dernier message
        this.loadConversations();
        
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error sending message:', err);
        this.error = 'Erreur lors de l\'envoi du message. Vérifiez que le backend est démarré.';
        this.sending = false;
        this.newMessage = messageText;
        this.cdr.detectChanges();
      }
    });
  }

  startNewConversation(userId: number): void {
    const user = this.availableUsers.find(u => u.idUser === userId);
    if (user) {
      this.setActiveSection('messages');
      this.selectConversation(userId);
    }
  }

  deleteMessage(messageId: number | undefined): void {
    if (!messageId) return;
    
    this.messageService.deleteMessage(messageId).subscribe({
      next: () => {
        this.messages = this.messages.filter(m => m.idMessage !== messageId);
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Erreur lors de la suppression du message';
        this.cdr.detectChanges();
      }
    });
  }

  formatTime(dateString?: string): string {
    if (!dateString) return '';
    const d = new Date(dateString);
    return d.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  formatDate(dateString?: string): string {
    if (!dateString) return '';
    const d = new Date(dateString);
    return d.toLocaleDateString('fr-FR');
  }

  scrollToBottom(): void {
    setTimeout(() => {
      if (this.messagesContainer) {
        this.messagesContainer.nativeElement.scrollTop =
          this.messagesContainer.nativeElement.scrollHeight;
      }
    }, 0);
  }
}
