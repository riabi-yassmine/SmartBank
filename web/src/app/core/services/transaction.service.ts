import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, effect, inject, signal, untracked } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Transaction } from '../models/transaction.model';
import { httpErrorMessage } from '../utils/http-error';
import { AccountService } from './account.service';
import { BudgetService } from './budget.service';
import { SessionService } from './session.service';

interface RefreshResult {
  newTransactions: number;
  message: string;
  refreshedAt: string;
}

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private http = inject(HttpClient);
  private session = inject(SessionService);
  private accountService = inject(AccountService);
  private budgetService = inject(BudgetService);

  private readonly _transactions = signal<Transaction[]>([]);

  // Transactions de l'utilisateur connecté, la plus récente d'abord (US05)
  readonly transactions = this._transactions.asReadonly();

  // Temporaire : le dashboard admin utilise maintenant sa propre API
  readonly allTransactions = this._transactions.asReadonly();

  readonly lastRefresh = signal<Date | null>(null);

  constructor() {
    effect(() => {
      const user = this.session.currentUser();
      this.accountService.accounts(); // recharge aussi quand un compte est connecté
      untracked(() => {
        if (user?.role === 'USER') {
          void this.load();
        } else {
          this._transactions.set([]);
          this.lastRefresh.set(null);
        }
      });
    });
  }

  async load(): Promise<void> {
    try {
      const list = await firstValueFrom(this.http.get<Transaction[]>(`${API_URL}/transactions`));
      this._transactions.set(list.map(t => ({ ...t, amount: Number(t.amount) })));
    } catch {
      /* le 401 est géré par l'intercepteur */
    }
  }

  // US07 : détail d'une transaction (null si introuvable ou pas à l'utilisateur)
  async getById(id: number): Promise<Transaction | null> {
    try {
      const t = await firstValueFrom(this.http.get<Transaction>(`${API_URL}/transactions/${id}`));
      return { ...t, amount: Number(t.amount) };
    } catch {
      return null;
    }
  }

  // US08 : actualiser soldes, transactions et alertes de budget
  async refresh(): Promise<{ success: boolean; message: string }> {
    try {
      const res = await firstValueFrom(
        this.http.post<RefreshResult>(`${API_URL}/transactions/refresh`, {})
      );
      await Promise.all([this.load(), this.accountService.load(), this.budgetService.reload()]);
      this.lastRefresh.set(new Date());
      return { success: true, message: res.message };
    } catch (err) {
      if (err instanceof HttpErrorResponse && err.status === 0) {
        return { success: false, message: "Impossible d'actualiser : connexion indisponible." };
      }
      return { success: false, message: httpErrorMessage(err, "Impossible d'actualiser les données.") };
    }
  }
}