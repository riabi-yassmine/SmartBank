import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Transaction } from '../models/transaction.model';

export interface DashboardSummary {
  month: string;
  totalBalance: number;
  income: number;
  incomeCount: number;
  expenses: number;
  net: number;
  balanceChangePercent: number | null;
  expensesChangePercent: number | null;
  budgetUsedPercent: number | null;
  expensesByCategory: { categoryId: number; name: string; amount: number; percent: number }[];
  balanceEvolution: { month: string; balance: number }[];
  recentTransactions: Transaction[];
}

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);

  // US11, US12, US13 : tableau de bord du mois (null si l'API est injoignable)
  async load(month: string): Promise<DashboardSummary | null> {
    try {
      return await firstValueFrom(
        this.http.get<DashboardSummary>(`${API_URL}/dashboard/summary`, { params: { month } })
      );
    } catch {
      return null;
    }
  }
}