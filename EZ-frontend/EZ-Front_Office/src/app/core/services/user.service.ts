import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, from, switchMap } from 'rxjs';
import { map } from 'rxjs/operators';
import { KeycloakService } from 'keycloak-angular';

export interface User {
  id?: number;
  idUser?: number;
  username?: string;
  firstName?: string;
  lastName?: string;
  email?: string;
  avatarUrl?: string;
  bio?: string;
  isActive?: boolean;
  credits?: number;
  createdAt?: string;
  updatedAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private readonly apiUrl = 'http://localhost:8888/api/users';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private keycloak: KeycloakService
  ) {
    this.initializeCurrentUser();
  }

  private initializeCurrentUser() {
    this.syncUser().subscribe({
      next: (user) => {
        if (user) {
          const normalized = this.normalizeUser(user);
          this.currentUserSubject.next(normalized);
        }
      },
      error: (err) => {
        console.error('Error syncing user:', err);
        // Fallback mock user if sync fails
        const mockUser: User = {
          id: 1,
          idUser: 1,
          username: 'admin',
          firstName: 'Admin',
          lastName: 'System',
          email: 'admin@ezlearning.tn',
          isActive: true
        };
        this.currentUserSubject.next(mockUser);
      }
    });
  }

  syncUser(): Observable<any> {
    return from(this.keycloak.getToken()).pipe(
      switchMap(token => {
        // Corrected URL: removed duplicated /users/
        return this.http.post('http://localhost:8888/api/users/sync', {}, {
          headers: {
            Authorization: 'Bearer ' + token
          }
        });
      }),
      switchMap(() => {
        // Corrected URL: removed duplicated /users/
        return this.http.get('http://localhost:8888/api/users/me');
      })
    );
  }

  getUserInfo() {
    return this.keycloak.getKeycloakInstance().tokenParsed;
  }


  private normalizeUser(user: any): User {
    return {
      id: user.id || user.idUser,
      idUser: user.id || user.idUser,
      username: user.username,
      firstName: user.firstName,
      lastName: user.lastName,
      email: user.email,
      avatarUrl: user.avatarUrl,
      bio: user.bio,
      isActive: user.isActive,
      createdAt: user.createdAt,
      updatedAt: user.updatedAt
    };
  }

  getCurrentUser(): Observable<User | null> {
    return this.currentUser$;
  }

  getCurrentUserId(): number {
    const user = this.currentUserSubject.value;
    return user?.id || user?.idUser || 1;
  }

  getAllActiveUsersExcept(userId: number): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/active/except/${userId}`).pipe(
      map(users => users.map(u => this.normalizeUser(u)))
    );
  }

  getAllActiveUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}`).pipe(
      map(users => users.map(u => this.normalizeUser(u)))
    );
  }

  getUserById(userId: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/${userId}`).pipe(
      map(u => this.normalizeUser(u))
    );
  }

  getFullName(user: User): string {
    if (!user) return 'Utilisateur';
    const firstName = user.firstName || '';
    const lastName = user.lastName || '';
    return `${firstName} ${lastName}`.trim() || user.username || user.email || 'Utilisateur';
  }

  getInitials(user: User): string {
    if (!user) return 'U';
    const firstName = user.firstName || '';
    const lastName = user.lastName || '';
    if (firstName && lastName) {
      return `${firstName.charAt(0)}${lastName.charAt(0)}`.toUpperCase();
    }
    if (user.username) {
      return user.username.substring(0, 2).toUpperCase();
    }
    if (user.email) {
      return user.email.substring(0, 2).toUpperCase();
    }
    return 'U';
  }

  setCurrentUser(user: User) {
    this.currentUserSubject.next(user);
  }
}

