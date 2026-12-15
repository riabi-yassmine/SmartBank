import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';

// §A.10 : transaction vue par l'administrateur (lecture seule)
export interface AdminTransaction {
  id: number;
  reference: string;
  date: string;
  type: 'REVENU' | 'DEPENSE';
  amount: number;
  description: string;
  categoryName: string;
  bankName: string;
  maskedNumber: string;
  userId: number | null;
  userName: string | null;
  userEmail: string | null;
  synced: boolean;
  suspicious: boolean;
  anomalyReason: string | null;
}

export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface AdminTransactionFilters {
  from?: string;
  to?: string;
  type?: string;
  user?: string;
  suspicious?: boolean;
  page?: number;
  size?: number;
}

@Injectable({ providedIn: 'root' })
export class AdminTransactionService {
  private http = inject(HttpClient);

  search(filters: AdminTransactionFilters): Promise<Page<AdminTransaction>> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filters)) {
      if (value !== undefined && value !== null && value !== '' && value !== false) {
        params = params.set(key, String(value));
      }
    }
    return firstValueFrom(this.http.get<Page<AdminTransaction>>(`${API_URL}/admin/transactions`, { params }));
  }

  // US33 : relancer l'analyse IA de toute la plateforme
  analyze(): Promise<{ modelAvailable: boolean; message: string }> {
    return firstValueFrom(
      this.http.post<{ modelAvailable: boolean; message: string }>(`${API_URL}/admin/anomalies/analyze`, {})
    );
  }
}
