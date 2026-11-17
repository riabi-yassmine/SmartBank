export interface Budget {
  id: number;
  userId?: number;
  categoryId: number;
  month: string; // format AAAA-MM
  amount: number;
}

export type BudgetLevel = 'OK' | 'WARNING' | 'DANGER';

export interface BudgetRow {
  budget: Budget;
  categoryName: string;
  spent: number;
  remaining: number;
  percent: number;
  level: BudgetLevel;
}

export interface BudgetAlert {
  id: number;
  userId?: number;
  budgetId: number;
  categoryName: string;
  month: string;
  level: 'WARNING' | 'DANGER';
  percent: number;
  createdAt: string;
}