import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AccountService } from '../../core/services/account.service';
import { BankService } from '../../core/services/bank.service';

@Component({
  selector: 'app-accounts',
  imports: [CurrencyPipe, FormsModule],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css'
})
export class Accounts {
  private accountService = inject(AccountService);
  private bankService = inject(BankService);

  accounts = this.accountService.accounts;
  total = this.accountService.total;
  banks = this.bankService.banks;

  showForm = signal(false);
  selectedBankId: number | null = null;
  login = '';
  password = '';

  error = signal('');
  message = signal('');
  loading = signal(false);

  constructor() {
    this.bankService.load();
  }

  toggleForm(): void {
    this.showForm.update(v => !v);
    this.resetForm();
  }

  selectBank(id: number): void {
    this.selectedBankId = id;
    this.error.set('');
  }

  // US04 : connecter un compte fictif
  async connect(): Promise<void> {
    if (this.loading()) return;
    this.message.set('');

    if (this.selectedBankId === null) {
      this.error.set('Sélectionnez une banque.');
      return;
    }

    this.loading.set(true);
    const result = await this.accountService.connect(this.selectedBankId, this.login, this.password);
    this.loading.set(false);

    if (!result.success) {
      this.error.set(result.message);
      this.password = ''; // on ne garde jamais le mot de passe saisi
      return;
    }

    this.message.set(result.message);
    this.showForm.set(false);
    this.resetForm();
  }

  private resetForm(): void {
    this.selectedBankId = null;
    this.login = '';
    this.password = '';
    this.error.set('');
  }
}