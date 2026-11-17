import { HttpClient } from '@angular/common/http';
import { Injectable, effect, inject, signal, untracked } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { User } from '../models/user.model';
import { httpErrorMessage } from '../utils/http-error';
import { SessionService } from './session.service';

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);
  private session = inject(SessionService);

  private readonly _users = signal<User[]>([]);

  // Liste complète (utilisée par le tableau de bord admin)
  readonly users = this._users.asReadonly();

  constructor() {
    // Charge la liste dès qu'un administrateur est connecté
    effect(() => {
      const user = this.session.currentUser();
      untracked(() => {
        if (user?.role === 'ADMIN') {
          void this.load();
        } else {
          this._users.set([]);
        }
      });
    });
  }

  async load(): Promise<void> {
    try {
      this._users.set(await firstValueFrom(this.http.get<User[]>(`${API_URL}/admin/users`)));
    } catch {
      /* le 401 est géré par l'intercepteur */
    }
  }

  // US30 : recherche par nom ou e-mail (côté serveur)
  async search(query: string): Promise<User[]> {
    const q = query.trim();
    return firstValueFrom(
      this.http.get<User[]>(`${API_URL}/admin/users`, { params: q ? { search: q } : {} })
    );
  }

  // US31 : activer ou désactiver un compte
  async setActive(id: number, active: boolean): Promise<{ success: boolean; message: string }> {
    try {
      const updated = await firstValueFrom(
        this.http.patch<User>(`${API_URL}/admin/users/${id}/status`, { active })
      );
      this._users.update(list => list.map(u => (u.id === id ? updated : u)));
      return {
        success: true,
        message: `Le compte de ${updated.name} est maintenant ${updated.active ? 'actif' : 'désactivé'}.`,
      };
    } catch (err) {
      return { success: false, message: httpErrorMessage(err) };
    }
  }
}