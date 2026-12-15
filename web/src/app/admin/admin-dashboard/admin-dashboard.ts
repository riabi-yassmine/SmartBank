import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { AdminDashboardService, AdminOverview } from '../../core/services/admin-dashboard.service';

@Component({
  selector: 'app-admin-dashboard',
  imports: [CurrencyPipe, DatePipe, DecimalPipe, RouterLink],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboard {
  private service = inject(AdminDashboardService);

  overview = signal<AdminOverview | null>(null);
  error = signal('');

  // ----- Utilisateurs (US29) -----
  totalUsers = computed(() => this.overview()?.totalUsers ?? 0);
  activeUsers = computed(() => this.overview()?.activeUsers ?? 0);
  disabledUsers = computed(() => this.overview()?.disabledUsers ?? 0);
  adminCount = computed(() => this.overview()?.adminCount ?? 0);
  clientCount = computed(() => this.overview()?.clientCount ?? 0);
  activePercent = computed(() => Number(this.overview()?.activePercent ?? 0));
  latestUsers = computed(() => this.overview()?.latestUsers ?? []);

  // ----- Comptes -----
  accountsCount = computed(() => this.overview()?.connectedAccounts ?? 0);

  // ----- Transactions (US29, US32) -----
  transactionsCount = computed(() => this.overview()?.transactionsCount ?? 0);
  revenusCount = computed(() => this.overview()?.incomeCount ?? 0);
  depensesCount = computed(() => this.overview()?.expenseCount ?? 0);
  totalRevenus = computed(() => Number(this.overview()?.totalIncome ?? 0));
  totalDepenses = computed(() => Number(this.overview()?.totalExpenses ?? 0));
  averageAmount = computed(() => Number(this.overview()?.averageAmount ?? 0));

  // US32 : transactions par catégorie (la barre = part du maximum)
  byCategory = computed(() => {
    const rows = (this.overview()?.byCategory ?? []).map(c => ({
      name: c.name,
      count: c.count,
      total: Number(c.total),
    }));
    const max = Math.max(1, ...rows.map(r => r.count));
    return rows.map(r => ({ ...r, percent: (r.count / max) * 100 }));
  });

  // US32 : transactions par mois (6 derniers mois)
  byMonth = computed(() =>
    (this.overview()?.byMonth ?? []).map(m => ({
      label: `${m.month.slice(5)}/${m.month.slice(0, 4)}`,
      count: m.count,
      revenus: Number(m.income),
      depenses: Number(m.expenses),
    }))
  );

  // Transactions suspectes : branchées sur l'IA au Sprint 4
  get suspiciousCount(): number {
    return this.overview()?.suspiciousCount ?? 0;
  }

  constructor() {
    void this.load();
  }

  private async load(): Promise<void> {
    const result = await this.service.load();
    this.overview.set(result);
    this.error.set(result ? '' : 'Impossible de charger les statistiques.');
  }
}