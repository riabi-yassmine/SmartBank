import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import {
  AdminTransaction,
  AdminTransactionService,
  Page,
} from '../../core/services/admin-transaction.service';
import { httpErrorMessage } from '../../core/utils/http-error';

// §A.10 + US33 : suivi des transactions et des alertes IA par l'administrateur
@Component({
  selector: 'app-admin-transactions',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './transactions.html',
  styleUrl: './transactions.css',
})
export class AdminTransactions implements OnInit {
  private service = inject(AdminTransactionService);
  private route = inject(ActivatedRoute);

  // Filtres
  from = '';
  to = '';
  type = '';
  user = '';
  suspiciousOnly = false;

  result = signal<Page<AdminTransaction> | null>(null);
  suspiciousCount = signal(0);
  loading = signal(false);
  analyzing = signal(false);
  error = signal('');
  message = signal('');

  private page = 0;
  private readonly size = 20;

  async ngOnInit(): Promise<void> {
    this.suspiciousOnly = this.route.snapshot.queryParamMap.get('suspicious') === 'true';
    await this.search();
  }

  async search(page = 0): Promise<void> {
    this.page = page;
    this.loading.set(true);
    this.error.set('');
    try {
      const [result, suspicious] = await Promise.all([
        this.service.search({
          from: this.from, to: this.to, type: this.type, user: this.user.trim(),
          suspicious: this.suspiciousOnly ? true : undefined,
          page: this.page, size: this.size,
        }),
        this.service.search({ suspicious: true, size: 1 }),
      ]);
      this.result.set(result);
      this.suspiciousCount.set(suspicious.totalElements);
    } catch (err) {
      this.error.set(httpErrorMessage(err, 'Impossible de charger les transactions.'));
    } finally {
      this.loading.set(false);
    }
  }

  today = new Date().toISOString().slice(0, 10);

  // La date de fin ne peut pas précéder la date de début
  onFromChange(): void {
    if (this.from && this.to && this.to < this.from) this.to = this.from;
  }

  onToChange(): void {
    if (this.from && this.to && this.to < this.from) this.to = this.from;
  }

  async reset(): Promise<void> {
    this.from = this.to = this.type = this.user = '';
    this.suspiciousOnly = false;
    await this.search();
  }

  async showSuspicious(): Promise<void> {
    this.suspiciousOnly = true;
    await this.search();
  }

  async analyze(): Promise<void> {
    this.analyzing.set(true);
    this.message.set('');
    try {
      const r = await this.service.analyze();
      this.message.set(r.message);
      await this.search(this.page);
    } catch (err) {
      this.error.set(httpErrorMessage(err, "Impossible de lancer l'analyse IA."));
    } finally {
      this.analyzing.set(false);
    }
  }

  previous(): void {
    void this.search(this.page - 1);
  }

  next(): void {
    void this.search(this.page + 1);
  }
}
