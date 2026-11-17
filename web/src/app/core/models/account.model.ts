export interface Account {
  id: number;
  userId?: number | null;
  bankId: number;
  bankName: string;
  name: string;
  type: 'COURANT' | 'EPARGNE';
  maskedNumber: string;
  balance: number;
  currency: string;
}