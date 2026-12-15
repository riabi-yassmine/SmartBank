import {
  Component,
  ElementRef,
  OnDestroy,
  computed,
  effect,
  inject,
  signal,
  untracked,
  viewChild,
} from '@angular/core';
import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Chart, registerables } from 'chart.js';
import { AccountService } from '../../core/services/account.service';
import { CategoryService } from '../../core/services/category.service';
import { DashboardService, DashboardSummary } from '../../core/services/dashboard.service';

Chart.register(...registerables);

interface Note {
  text: string;
  cls: 'good' | 'warn' | 'bad' | 'neutral';
}

@Component({
  selector: 'app-client-dashboard',
  imports: [CurrencyPipe, DecimalPipe, FormsModule, RouterLink],
  templateUrl: './client-dashboard.html',
  styleUrl: './client-dashboard.css'
})
export class ClientDashboard implements OnDestroy {
  private accountService = inject(AccountService);
  private categoryService = inject(CategoryService);
  private dashboardService = inject(DashboardService);

  readonly colors = ['#4F46E5', '#FF7A1A', '#22C3E6', '#34D399', '#F472B6', '#FBBF24', '#A78BFA', '#60A5FA'];
  private readonly monthNames = ['Janv', 'Févr', 'Mars', 'Avr', 'Mai', 'Juin', 'Juil', 'Août', 'Sept', 'Oct', 'Nov', 'Déc'];
  private categories = this.categoryService.getCategories();

  hasAccounts = computed(() => this.accountService.accounts().length > 0);

  month = signal(this.currentMonth());
  summary = signal<DashboardSummary | null>(null);
  error = signal('');

  // ---------- US11 / US12 : chiffres du mois (calculés par le backend) ----------
  total = computed(() => this.summary()?.totalBalance ?? 0);
  revenus = computed(() => this.summary()?.income ?? 0);
  depenses = computed(() => this.summary()?.expenses ?? 0);

  balanceNote = computed<Note | null>(() => {
    const pct = this.summary()?.balanceChangePercent;
    if (pct === null || pct === undefined) return null;
    return {
      text: `${pct >= 0 ? '↑' : '↓'} ${this.fmt(pct)} % ce mois-ci`,
      cls: pct >= 0 ? 'good' : 'bad',
    };
  });

  revenusNote = computed<Note>(() => {
    const n = this.summary()?.incomeCount ?? 0;
    return { text: `${n} opération${n > 1 ? 's' : ''}`, cls: 'good' };
  });

  depensesNote = computed<Note>(() => {
    const pct = this.summary()?.expensesChangePercent;
    if (pct === null || pct === undefined) {
      return { text: 'Pas de données le mois dernier', cls: 'neutral' };
    }
    return {
      text: `${pct >= 0 ? '↑' : '↓'} ${this.fmt(pct)} % vs mois dernier`,
      cls: pct >= 0 ? 'warn' : 'good',
    };
  });

  // ---------- Budget utilisé ----------
  budgetLabel = computed(() => {
    const p = this.summary()?.budgetUsedPercent;
    return p === null || p === undefined ? '-' : `${Math.round(p)} %`;
  });

  budgetNote = computed<Note>(() => {
    const p = this.summary()?.budgetUsedPercent;
    if (p === null || p === undefined) return { text: 'Aucun budget défini', cls: 'neutral' };
    if (p >= 100) return { text: 'Budget dépassé', cls: 'bad' };
    if (p >= 80) return { text: 'À surveiller', cls: 'warn' };
    return { text: 'Dans la limite prévue', cls: 'good' };
  });

  // ---------- US13 : dépenses par catégorie ----------
  expensesByCategory = computed(() => this.summary()?.expensesByCategory ?? []);

  // ---------- Évolution du solde (6 mois) ----------
  evolution = computed(() =>
    (this.summary()?.balanceEvolution ?? []).map(p => ({
      label: this.monthNames[Number(p.month.slice(5)) - 1],
      balance: p.balance,
    }))
  );

  // ---------- Transactions récentes ----------
  recent = computed(() =>
    (this.summary()?.recentTransactions ?? []).map(t => ({ ...t, amount: Number(t.amount) }))
  );

  // ---------- Graphiques ----------
  private pieCanvas = viewChild<ElementRef<HTMLCanvasElement>>('pieCanvas');
  private lineCanvas = viewChild<ElementRef<HTMLCanvasElement>>('lineCanvas');
  private pieChart?: Chart;
  private lineChart?: Chart;

  constructor() {
    // Charge le tableau de bord du mois choisi depuis l'API
    effect(() => {
      const m = this.month();
      untracked(() => void this.load(m));
    });

    effect(() => {
      const canvas = this.pieCanvas();
      const data = this.expensesByCategory();
      const total = this.depenses();

      this.pieChart?.destroy();
      this.pieChart = undefined;
      if (!canvas || data.length === 0) return;

      this.pieChart = new Chart(canvas.nativeElement, {
        type: 'doughnut',
        data: {
          labels: data.map(d => d.name),
          datasets: [
            {
              data: data.map(d => d.amount),
              backgroundColor: data.map((_, i) => this.colors[i % this.colors.length]),
              borderWidth: 4,
              borderColor: '#ffffff',
              borderRadius: 8,
            },
          ],
        },
        options: {
          maintainAspectRatio: false,
          cutout: '62%',
          plugins: { legend: { display: false } },
        },
        plugins: [
          {
            id: 'centerText',
            afterDraw: chart => {
              const { ctx, chartArea } = chart;
              const x = (chartArea.left + chartArea.right) / 2;
              const y = (chartArea.top + chartArea.bottom) / 2;
              ctx.save();
              ctx.textAlign = 'center';
              ctx.fillStyle = '#1E1B4B';
              ctx.font = 'bold 20px Segoe UI, Arial, sans-serif';
              ctx.fillText(Math.round(total).toString(), x, y);
              ctx.fillStyle = '#6B7280';
              ctx.font = '12px Segoe UI, Arial, sans-serif';
              ctx.fillText('DT', x, y + 18);
              ctx.restore();
            },
          },
        ],
      });
    });

    effect(() => {
      const canvas = this.lineCanvas();
      const points = this.evolution();

      this.lineChart?.destroy();
      this.lineChart = undefined;
      if (!canvas || points.length === 0) return;

      this.lineChart = new Chart(canvas.nativeElement, {
        type: 'line',
        data: {
          labels: points.map(p => p.label),
          datasets: [
            {
              data: points.map(p => p.balance),
              borderColor: '#FF7A1A',
              backgroundColor: '#FF7A1A',
              borderWidth: 3,
              tension: 0.45,
              pointRadius: 4,
              pointBackgroundColor: '#ffffff',
              pointBorderColor: '#4338CA',
              pointBorderWidth: 2,
              fill: false,
            },
          ],
        },
        options: {
          maintainAspectRatio: false,
          plugins: { legend: { display: false } },
          scales: { x: { grid: { display: false } } },
        },
      });
    });
  }

  private async load(month: string): Promise<void> {
    if (!/^\d{4}-\d{2}$/.test(month)) return;
    const result = await this.dashboardService.load(month);
    if (month !== this.month()) return; // un autre mois a été choisi entre-temps
    this.summary.set(result);
    this.error.set(result ? '' : 'Impossible de charger le tableau de bord.');
  }

  private currentMonth(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  }

  private fmt(value: number): string {
    return Math.abs(value).toLocaleString('fr-FR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
  }

  categoryName(id: number): string {
    return this.categories.find(c => c.id === id)?.name ?? '-';
  }

  ngOnDestroy(): void {
    this.pieChart?.destroy();
    this.lineChart?.destroy();
  }
}