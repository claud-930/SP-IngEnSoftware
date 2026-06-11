import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface UserSession {
  token: string;
  email: string;
  name: string;
  provider: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private base = `${environment.apiUrl}/auth`;
  
  readonly currentUser = signal<UserSession | null>(null);
  readonly isLoggedIn = computed(() => this.currentUser() !== null);

  constructor(private http: HttpClient) {
    if (typeof localStorage !== 'undefined') {
      const savedSession = localStorage.getItem('flowgov_auth_session');
      if (savedSession) {
        try {
          this.currentUser.set(JSON.parse(savedSession));
        } catch (e) {
          localStorage.removeItem('flowgov_auth_session');
        }
      }
    }
  }

  login(email: string, password: string): Observable<UserSession> {
    return this.http.post<UserSession>(`${this.base}/login`, { email, password }).pipe(
      tap(session => this.handleAuthSuccess(session))
    );
  }

  register(name: string, email: string, password: string): Observable<UserSession> {
    return this.http.post<UserSession>(`${this.base}/register`, { name, email, password, provider: 'LOCAL' }).pipe(
      tap(session => this.handleAuthSuccess(session))
    );
  }

  ssoLogin(name: string, email: string, provider: 'GOOGLE' | 'ICLOUD'): Observable<UserSession> {
    return this.http.post<UserSession>(`${this.base}/sso`, { name, email, provider }).pipe(
      tap(session => this.handleAuthSuccess(session))
    );
  }

  logout(): void {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem('flowgov_auth_session');
    }
    this.currentUser.set(null);
  }

  private handleAuthSuccess(session: UserSession): void {
    if (typeof localStorage !== 'undefined') {
      localStorage.setItem('flowgov_auth_session', JSON.stringify(session));
    }
    this.currentUser.set(session);
  }
}
