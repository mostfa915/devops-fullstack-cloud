import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface AuthRequest {
  username?: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  role: 'USER' | 'ADMIN';
  type: string;
}

@Injectable({
  providedIn: 'root'
})
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/auth';

  login(request: AuthRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/login`,
      request
    ).pipe(
      tap(response => this.saveSession(response))
    );
  }

  register(request: AuthRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.apiUrl}/register`,
      request
    ).pipe(
      tap(response => this.saveSession(response))
    );
  }

  logout(): void {
    localStorage.removeItem('devops_token');
    localStorage.removeItem('devops_user');
  }

  getToken(): string | null {
    return localStorage.getItem('devops_token');
  }

  getUser(): AuthResponse | null {
    const user = localStorage.getItem('devops_user');

    return user ? JSON.parse(user) as AuthResponse : null;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  isAdmin(): boolean {
    return this.getUser()?.role === 'ADMIN';
  }

  private saveSession(response: AuthResponse): void {
    localStorage.setItem('devops_token', response.token);
    localStorage.setItem('devops_user', JSON.stringify({
      email: response.email,
      role: response.role,
      type: response.type
    }));
  }
}
