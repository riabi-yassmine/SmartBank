import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { API_URL } from '../config/api';
import { Bank } from '../models/bank.model';

@Injectable({ providedIn: 'root' })
export class BankService {
  private http = inject(HttpClient);

  private readonly _banks = signal<Bank[]>([]);
  readonly banks = this._banks.asReadonly();

  // US04 : banques de démonstration
  load(): void {
    this.http.get<Bank[]>(`${API_URL}/banks`).subscribe({
      next: list => this._banks.set(list),
      error: () => this._banks.set([]),
    });
  }
}