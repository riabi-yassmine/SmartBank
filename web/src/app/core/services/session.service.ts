import { Injectable, signal } from '@angular/core';
import { User } from '../models/user.model';

const TOKEN_KEY = 'smartbank_token';
const USER_KEY = 'smartbank_user_data';

@Injectable({ providedIn: 'root' })
export class SessionService {
  readonly currentUser = signal<User | null>(this.readUser());

  token(): string | null {
    try {
      return localStorage.getItem(TOKEN_KEY);
    } catch {
      return null;
    }
  }

  start(token: string, user: User): void {
    try {
      localStorage.setItem(TOKEN_KEY, token);
      localStorage.setItem(USER_KEY, JSON.stringify(user));
      localStorage.removeItem('smartbank_user'); // ancienne clé de la version fictive
    } catch {
      /* stockage indisponible */
    }
    this.currentUser.set(user);
  }

  update(user: User): void {
    try {
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    } catch {
      /* stockage indisponible */
    }
    this.currentUser.set(user);
  }

  clear(): void {
    try {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    } catch {
      /* stockage indisponible */
    }
    this.currentUser.set(null);
  }

  private readUser(): User | null {
    try {
      if (!localStorage.getItem(TOKEN_KEY)) return null;
      const raw = localStorage.getItem(USER_KEY);
      return raw ? (JSON.parse(raw) as User) : null;
    } catch {
      return null;
    }
  }
}