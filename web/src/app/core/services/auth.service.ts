import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { User } from '../models/user.model';
import { SessionService } from './session.service';

export interface AuthResult {
  success: boolean;
  message: string;
}

interface AuthResponse {
  token: string;
  user: User;
}

const PENDING_MESSAGE = 'Fonctionnalité en cours de raccordement au backend.';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private session = inject(SessionService);

  readonly currentUser = this.session.currentUser;
  readonly isLoggedIn = computed(() => this.currentUser() !== null);
  readonly isAdmin = computed(() => this.currentUser()?.role === 'ADMIN');

  constructor() {
    // Vérifie en arrière-plan que la session est toujours valide (compte actif, token non expiré)
    if (this.session.token()) {
      this.http.get<User>(`${API_URL}/auth/me`).subscribe({
        next: user => this.session.update(user),
        error: () => {
          /* le 401 est géré par l'intercepteur */
        },
      });
    }
  }

  // US02 : connexion
  async login(email: string, password: string): Promise<AuthResult> {
    try {
      const res = await firstValueFrom(
        this.http.post<AuthResponse>(`${API_URL}/auth/login`, { email: email.trim(), password })
      );
      this.session.start(res.token, res.user);
      return { success: true, message: '' };
    } catch (err) {
      return { success: false, message: this.errorMessage(err) };
    }
  }

  // US01 : inscription
  async register(name: string, email: string, password: string, acceptCgu: boolean): Promise<AuthResult> {
    try {
      await firstValueFrom(
        this.http.post<User>(`${API_URL}/auth/register`, {
          name: name.trim(),
          email: email.trim(),
          password,
          acceptCgu,
        })
      );
      return {
        success: true,
        message: 'Compte créé avec succès ! Consultez votre boîte e-mail pour vérifier votre adresse avant de vous connecter.'
      };
    } catch (err) {
      return { success: false, message: this.errorMessage(err) };
    }
  }

  // US03 : déconnexion (le JWT est sans état : il suffit de supprimer le token)
  logout(): void {
    this.session.clear();
    this.router.navigate(['/login']);
  }

  confirmLogout(): void {
    if (confirm('Êtes-vous sûr de vouloir vous déconnecter ?')) {
      this.logout();
    }
  }

  homeUrl(): string {
    return this.currentUser()?.role === 'ADMIN' ? '/admin' : '/client';
  }

  
async requestPasswordReset(email: string): Promise<AuthResult> {
  try {
    const res = await firstValueFrom(
      this.http.post<{ message: string }>(
        `${API_URL}/auth/forgot-password`,
        { email: email.trim() }
      )
    );

    return {
      success: true,
      message: res.message
    };
  } catch (err) {
    return {
      success: false,
      message: this.errorMessage(err)
    };
  }
}

async resetPassword(token: string, newPassword: string): Promise<AuthResult> {
  try {
    const res = await firstValueFrom(
      this.http.post<{ message: string }>(
        `${API_URL}/auth/reset-password`,
        { token, newPassword }
      )
    );

    return {
      success: true,
      message: res.message
    };
  } catch (err) {
    return {
      success: false,
      message: this.errorMessage(err)
    };
  }
}


  // US34 : changer le mot de passe de l'utilisateur connecté
  async changePassword(currentPassword: string, newPassword: string): Promise<AuthResult> {
    try {
      const res = await firstValueFrom(
        this.http.put<{ message: string }>(`${API_URL}/auth/password`, { currentPassword, newPassword })
      );
      return { success: true, message: res.message };
    } catch (err) {
      return { success: false, message: this.errorMessage(err) };
    }
  }
  private errorMessage(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      if (err.status === 0) {
        return 'Serveur injoignable. Vérifiez que le backend est démarré.';
      }
      const message = err.error?.message;
      if (typeof message === 'string' && message) {
        return message;
      }
    }
    return 'Une erreur est survenue. Réessayez.';
  }
}