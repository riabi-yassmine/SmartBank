import { HttpClient } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Account } from '../models/account.model';
import { httpErrorMessage } from '../utils/http-error';
import { SessionService } from './session.service';

@Injectable({ providedIn: 'root' })
export class AccountService {
  private http = inject(HttpClient);
  private session = inject(SessionService);

  private readonly _accounts = signal<Account[]>([]);

  // Comptes de l'utilisateur connecté
  readonly accounts = this._accounts.asReadonly();

  // Temporaire : le dashboard admin utilisera une API dédiée (Sprint 2)
  readonly allAccounts = this._accounts.asReadonly();

  readonly total = computed(() => this._accounts().reduce((sum, a) => sum + a.balance, 0));

  constructor() {
    // Recharge les comptes à chaque changement d'utilisateur (connexion / déconnexion)
    effect(() => {
      const user = this.session.currentUser();
      untracked(() => {
        if (user?.role === 'USER') {
          void this.load();
        } else {
          this._accounts.set([]);
        }
      });
    });
  }

  async load(): Promise<void> {
    try {
      const list = await firstValueFrom(this.http.get<Account[]>(`${API_URL}/accounts`));
      this._accounts.set(list.map(a => ({ ...a, balance: Number(a.balance) })));
    } catch {
      /* le 401 est géré par l'intercepteur */
    }
  }

  // US04 : connecter un compte fictif
  async connect(
    bankId: number,
    login: string,
    password: string
  ): Promise<{ success: boolean; message: string }> {
    if (!login.trim() || !password) {
      return { success: false, message: "Saisissez l'identifiant et le mot de passe." };
    }
    try {
      const dto = await firstValueFrom(
        this.http.post<Account>(`${API_URL}/accounts/connect`, {
          bankId,
          login: login.trim(),
          password,
        })
      );
      const account = { ...dto, balance: Number(dto.balance) };
      this._accounts.update(list => [...list, account]);
      return { success: true, message: `Compte « ${account.name} » connecté avec succès.` };
    } catch (err) {
      return { success: false, message: httpErrorMessage(err) };
    }
  }
}