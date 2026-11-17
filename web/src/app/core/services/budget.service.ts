import { HttpClient } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { BudgetAlert, BudgetLevel, BudgetRow } from '../models/budget.model';
import { httpErrorMessage } from '../utils/http-error';
import { AccountService } from './account.service';
import { SessionService } from './session.service';

interface BudgetApi {
  id: number;
  categoryId: number;
  categoryName: string;
  month: string;
  amount: number;
  spent: number;
  remaining: number;
  percent: number;
  level: BudgetLevel;
}

interface Result {
  success: boolean;
  message: string;
}

function monthOf(d: Date): string {
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
}

@Injectable({ providedIn: 'root' })
export class BudgetService {
  private http = inject(HttpClient);
  private session = inject(SessionService);
  private accountService = inject(AccountService);

  readonly currentMonth = monthOf(new Date());

  // Budgets déjà chargés, par mois
  private readonly _byMonth = signal<Record<string, BudgetRow[]>>({});
  private readonly _history = signal<BudgetAlert[]>([]);

  // US16 : historique des alertes enregistrées (la plus récente d'abord)
  readonly history = this._history.asReadonly();

  // Alertes actuelles du mois en cours (bannières) : budgets à 80 % ou plus
  readonly alerts = computed(() =>
    (this._byMonth()[this.currentMonth] ?? []).filter(r => r.level !== 'OK')
  );

  constructor() {
    effect(() => {
      const user = this.session.currentUser();
      this.accountService.accounts(); // recharge aussi quand un compte est connecté
      untracked(() => {
        if (user?.role === 'USER') {
          void this.reload();
        } else {
          this._byMonth.set({});
          this._history.set([]);
        }
      });
    });
  }

  // Lecture seule : les composants appellent load(month) pour charger un mois
  rowsForMonth(month: string): BudgetRow[] {
    return this._byMonth()[month] ?? [];
  }

  async load(month: string): Promise<void> {
    try {
      const list = await firstValueFrom(
        this.http.get<BudgetApi[]>(`${API_URL}/budgets`, { params: { month } })
      );
      this._byMonth.update(map => ({ ...map, [month]: list.map(b => this.toRow(b)) }));
    } catch {
      /* le 401 est géré par l'intercepteur */
    }
  }

  async loadHistory(): Promise<void> {
    try {
      this._history.set(await firstValueFrom(this.http.get<BudgetAlert[]>(`${API_URL}/alerts`)));
    } catch {
      /* le 401 est géré par l'intercepteur */
    }
  }

  // Recharge le mois en cours, les mois déjà ouverts et l'historique
  async reload(): Promise<void> {
    const months = new Set([this.currentMonth, ...Object.keys(this._byMonth())]);
    await Promise.all([...[...months].map(m => this.load(m)), this.loadHistory()]);
  }

  // US14 : définir un budget
  async add(categoryId: number, month: string, amount: number): Promise<Result> {
    if (!(amount > 0)) {
      return { success: false, message: 'Le montant doit être supérieur à 0.' };
    }
    try {
      await firstValueFrom(this.http.post(`${API_URL}/budgets`, { categoryId, month, amount }));
      await this.reload();
      return { success: true, message: 'Budget ajouté.' };
    } catch (err) {
      return { success: false, message: httpErrorMessage(err) };
    }
  }

  // US14 : modifier le montant
  async update(id: number, amount: number): Promise<Result> {
    if (!(amount > 0)) {
      return { success: false, message: 'Le montant doit être supérieur à 0.' };
    }
    try {
      await firstValueFrom(this.http.put(`${API_URL}/budgets/${id}`, { amount }));
      await this.reload();
      return { success: true, message: 'Budget modifié.' };
    } catch (err) {
      return { success: false, message: httpErrorMessage(err) };
    }
  }

  // US14 : supprimer (l'historique des alertes est conservé)
  async remove(id: number): Promise<Result> {
    try {
      await firstValueFrom(this.http.delete(`${API_URL}/budgets/${id}`));
      await this.reload();
      return { success: true, message: 'Budget supprimé.' };
    } catch (err) {
      return { success: false, message: httpErrorMessage(err) };
    }
  }

  private toRow(b: BudgetApi): BudgetRow {
    return {
      budget: { id: b.id, categoryId: b.categoryId, month: b.month, amount: Number(b.amount) },
      categoryName: b.categoryName,
      spent: Number(b.spent),
      remaining: Number(b.remaining),
      percent: Number(b.percent),
      level: b.level,
    };
  }
}