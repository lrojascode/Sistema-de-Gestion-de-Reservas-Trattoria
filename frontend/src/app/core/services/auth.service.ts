import { Injectable, inject, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { User, LoginResponse } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private apiUrl = 'http://localhost:8080/api';

  // Signal para almacenar el estado del usuario actual de manera reactiva
  private currentUserSignal = signal<User | null>(null);

  // Exponer señales computadas públicas
  public currentUser = this.currentUserSignal.asReadonly();
  public isLoggedIn = computed(() => this.currentUserSignal() !== null);
  public isAdmin = computed(() => this.currentUserSignal()?.rol === 'ADMIN');

  constructor() {
    this.restoreSession();
  }

  private restoreSession(): void {
    const storedUser = localStorage.getItem('danoi_user');
    if (storedUser) {
      try {
        const user: User = JSON.parse(storedUser);
        this.currentUserSignal.set(user);
      } catch (e) {
        this.logout();
      }
    }
  }

  public login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`, { email, password }).pipe(
      tap((res) => {
        const user: User = {
          id: res.id,
          nombre: res.nombre,
          email: res.email,
          rol: res.rol,
          token: res.token
        };
        localStorage.setItem('danoi_user', JSON.stringify(user));
        this.currentUserSignal.set(user);
      })
    );
  }

  public logout(): void {
    localStorage.removeItem('danoi_user');
    this.currentUserSignal.set(null);
    this.router.navigate(['/login']);
  }

  public getToken(): string | null {
    return this.currentUserSignal()?.token || null;
  }
}
