export interface User {
  id: number;
  name: string;
  email: string;
  role: 'ADMIN' | 'USER';
  active: boolean;
  createdAt: string;
  cguVersion?: string;     // version des CGU acceptée
  cguAcceptedAt?: string;  // date d'acceptation
}