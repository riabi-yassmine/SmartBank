import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Transaction } from '../../core/models/transaction.model';
import { TransactionService } from '../../core/services/transaction.service';

@Component({
  selector: 'app-transaction-detail',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './transaction-detail.html',
  styleUrl: './transaction-detail.css'
})
export class TransactionDetail {
  private route = inject(ActivatedRoute);
  private transactionService = inject(TransactionService);

  // null si la transaction n'existe pas ou n'appartient pas à l'utilisateur
  transaction = signal<Transaction | null>(null);
  loading = signal(true);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.transactionService.getById(id).then(t => {
      this.transaction.set(t);
      this.loading.set(false);
    });
  }
}