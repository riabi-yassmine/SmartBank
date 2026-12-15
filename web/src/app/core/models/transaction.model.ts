export interface Transaction {
  id: number;
  accountId: number;
  type: 'REVENU' | 'DEPENSE';
  amount: number;
  date: string;
  description: string;
  categoryId: number;
  // Champs fournis par l'API
  reference?: string;
  accountName?: string;
  maskedNumber?: string;
  bankName?: string;
  categoryName?: string;
  // US25 : alerte IA « à vérifier »
  suspicious?: boolean;
  anomalyReason?: string | null;
}