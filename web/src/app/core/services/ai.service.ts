import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Transaction } from '../models/transaction.model';

// US26 : transactions inhabituelles « à vérifier » et qualité du modèle
export interface AnomalyReport {
  modelAvailable: boolean;
  notice: string;
  method: string | null;
  precision: number | null;
  recall: number | null;
  f1: number | null;
  evaluationNotice: string;
  transactions: Transaction[];
}

// CDC §6 : habitudes de dépenses et recommandations
export interface CategoryHabit {
  category: string;
  monthlyAverage: number;
  share: number;
  lastMonth: number;
  changePercent: number | null;
}

export interface Insights {
  period: string;
  monthsAnalyzed: number;
  monthlyIncome: number;
  monthlyExpenses: number;
  savingsRate: number | null;
  categories: CategoryHabit[];
  recommendations: string[];
  notice: string;
}

@Injectable({ providedIn: 'root' })
export class AiService {
  private http = inject(HttpClient);

  anomalies(): Promise<AnomalyReport> {
    return firstValueFrom(this.http.get<AnomalyReport>(`${API_URL}/ai/anomalies`));
  }

  insights(): Promise<Insights> {
    return firstValueFrom(this.http.get<Insights>(`${API_URL}/ai/insights`));
  }
}
