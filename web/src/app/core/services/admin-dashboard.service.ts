import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { User } from '../models/user.model';

export interface AdminOverview {
  totalUsers: number;
  activeUsers: number;
  disabledUsers: number;
  adminCount: number;
  clientCount: number;
  activePercent: number;
  connectedAccounts: number;
  transactionsCount: number;
  incomeCount: number;
  expenseCount: number;
  totalIncome: number;
  totalExpenses: number;
  averageAmount: number;
  suspiciousCount: number;
  latestUsers: User[];
  byCategory: { name: string; count: number; total: number }[];
  byMonth: { month: string; count: number; income: number; expenses: number }[];
}

@Injectable({ providedIn: 'root' })
export class AdminDashboardService {
  private http = inject(HttpClient);

  // US29 + US32 : statistiques de la plateforme (null si l'API est injoignable)
  async load(): Promise<AdminOverview | null> {
    try {
      return await firstValueFrom(this.http.get<AdminOverview>(`${API_URL}/admin/dashboard`));
    } catch {
      return null;
    }
  }
}