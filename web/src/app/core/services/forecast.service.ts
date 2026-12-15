import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';

export interface ForecastPoint {
  month: string;
  predictedBalance: number;
}

export interface ForecastSummary {
  currentBalance: number;
  horizonMonths: number;
  method: string;
  notice: string;

  mae: number | null;
  mse: number | null;
  rmse: number | null;

  evaluationSamples: number;
  evaluationNotice: string;

  forecasts: ForecastPoint[];
}

@Injectable({ providedIn: 'root' })
export class ForecastService {
  private http = inject(HttpClient);

  // Lève une HttpErrorResponse en cas d'échec : la page affiche le message du backend.
  load(): Promise<ForecastSummary> {
    return firstValueFrom(
      this.http.get<ForecastSummary>(`${API_URL}/forecast`)
    );
  }
}
