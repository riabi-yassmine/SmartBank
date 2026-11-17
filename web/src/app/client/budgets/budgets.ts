import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BudgetRow } from '../../core/models/budget.model';
import { BudgetService } from '../../core/services/budget.service';
import { CategoryService } from '../../core/services/category.service';

@Component({
  selector: 'app-budgets',
  imports: [FormsModule, CurrencyPipe, DecimalPipe, DatePipe],
  templateUrl: './budgets.html',
  styleUrl: './budgets.css'
})
export class Budgets {
  private budgetService = inject(BudgetService);
  private categoryService = inject(CategoryService);

  categories = this.categoryService.getCategories();

  month = signal(this.budgetService.currentMonth);
  rows = computed(() => this.budgetService.rowsForMonth(this.month()));
  history = this.budgetService.history;

  editingId: number | null = null;
  form = { categoryId: 2, amount: null as number | null };

  message = signal('');
  messageIsError = signal(false);

  private descriptions: Record<string, string> = {
    Salaire: 'Revenus réguliers',
    Alimentation: 'Courses et repas',
    Transport: 'Bus, taxi, carburant',
    Loisirs: 'Sorties et abonnements',
    Santé: 'Soins et pharmacie',
    Factures: 'Électricité, eau, téléphone',
    Éducation: 'Scolarité et livres',
    Autres: 'Dépenses diverses',
  };

  // "Novembre 2026"
  monthLabel = computed(() => {
    const [y, m] = this.month().split('-').map(Number);
    if (!y || !m) return '';
    const label = new Date(y, m - 1, 1).toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' });
    return label.charAt(0).toUpperCase() + label.slice(1);
  });

  // Budget global du mois : total des budgets et total dépensé
  global = computed(() => {
    const rows = this.rows();
    const limit = rows.reduce((s, r) => s + r.budget.amount, 0);
    const spent = rows.reduce((s, r) => s + r.spent, 0);
    const percent = limit > 0 ? (spent / limit) * 100 : 0;
    const level = percent >= 100 ? 'DANGER' : percent >= 80 ? 'WARNING' : 'OK';
    return { limit, spent, percent, level };
  });

  globalWidth = computed(() => Math.min(this.global().percent, 100));

  constructor() {
    // Charge les budgets du mois choisi depuis l'API
    effect(() => {
      const m = this.month();
      untracked(() => {
        if (/^\d{4}-\d{2}$/.test(m)) {
          void this.budgetService.load(m);
        }
      });
    });
    void this.budgetService.loadHistory();
  }

  description(categoryName: string): string {
    return this.descriptions[categoryName] ?? '';
  }

  statusLabel(level: string): string {
    if (level === 'DANGER') return 'Dépassé';
    if (level === 'WARNING') return 'À surveiller';
    return 'Sous contrôle';
  }

  barWidth(row: BudgetRow): number {
    return Math.min(row.percent, 100);
  }

  async submit(): Promise<void> {
    const amount = this.form.amount ?? 0;

    const result =
      this.editingId !== null
        ? await this.budgetService.update(this.editingId, amount)
        : await this.budgetService.add(this.form.categoryId, this.month(), amount);

    this.message.set(result.message);
    this.messageIsError.set(!result.success);

    if (result.success) {
      this.cancelEdit(false);
    }
  }

  startEdit(row: BudgetRow): void {
    this.editingId = row.budget.id;
    this.form = { categoryId: row.budget.categoryId, amount: row.budget.amount };
    this.message.set('');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelEdit(clearMessage = true): void {
    this.editingId = null;
    this.form = { categoryId: 2, amount: null };
    if (clearMessage) this.message.set('');
  }

  async remove(row: BudgetRow): Promise<void> {
    if (!confirm(`Supprimer le budget « ${row.categoryName} » ?`)) {
      return;
    }
    const result = await this.budgetService.remove(row.budget.id);
    this.message.set(result.message);
    this.messageIsError.set(!result.success);
    if (result.success && this.editingId === row.budget.id) {
      this.cancelEdit(false);
    }
  }
}