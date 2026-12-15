
import { Component, computed, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TransactionService } from '../../core/services/transaction.service';
import { AccountService } from '../../core/services/account.service';
import { CategoryService } from '../../core/services/category.service';

@Component({
  selector: 'app-transactions',
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './transactions.html',
  styleUrl: './transactions.css'
})
export class Transactions {

  // Date du jour au format YYYY-MM-DD
  today: string = (() => {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  })();

  private transactionService = inject(TransactionService);
  private accountService = inject(AccountService);
  private categoryService = inject(CategoryService);

  accounts = this.accountService.accounts;
  categories = this.categoryService.getCategories();
  lastRefresh = this.transactionService.lastRefresh;

  // US08
  refreshing = signal(false);
  message = signal('');
  messageIsError = signal(false);

  // US10 : filtres
  filterFrom = signal('');
  filterTo = signal('');
  filterCategory = signal(0);
  filterType = signal<'ALL' | 'REVENU' | 'DEPENSE'>('ALL');

  filteredTransactions = computed(() => {
    const from = this.filterFrom();
    const to = this.filterTo();
    const cat = this.filterCategory();
    const type = this.filterType();

    return this.transactionService.transactions().filter(t => {
      if (from && t.date < from) return false;
      if (to && t.date > to) return false;
      if (cat !== 0 && t.categoryId !== cat) return false;
      if (type !== 'ALL' && t.type !== type) return false;

      return true;
    });
  });

  accountName(id: number): string {
    return this.accounts().find(a => a.id === id)?.name ?? '-';
  }

  categoryName(id: number): string {
    return this.categories.find(c => c.id === id)?.name ?? '-';
  }

  async refresh(): Promise<void> {
    if (this.refreshing()) return;

    this.refreshing.set(true);
    this.message.set('');

    const result = await this.transactionService.refresh();

    this.message.set(result.message);
    this.messageIsError.set(!result.success);
    this.refreshing.set(false);
  }

  // La date de fin ne peut pas précéder la date de début (et inversement)
  dateHint = signal('');

  setFrom(value: string): void {
    this.filterFrom.set(value);
    if (value && this.filterTo() && this.filterTo() < value) {
      this.filterTo.set(value);
      this.dateHint.set('La date de fin a été ajustée : elle ne peut pas précéder la date de début.');
    } else {
      this.dateHint.set('');
    }
  }

  setTo(value: string): void {
    if (value && this.filterFrom() && value < this.filterFrom()) {
      this.filterTo.set(this.filterFrom());
      this.dateHint.set('La date de fin ne peut pas précéder la date de début.');
    } else {
      this.filterTo.set(value);
      this.dateHint.set('');
    }
  }

  resetFilters(): void {
    this.dateHint.set('');
    this.filterFrom.set('');
    this.filterTo.set('');
    this.filterCategory.set(0);
    this.filterType.set('ALL');
  }
}
