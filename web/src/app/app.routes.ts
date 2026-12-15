
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  // Pages publiques
  {
    path: 'login',
    loadComponent: () =>
      import('./auth/login/login').then(m => m.Login),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('./auth/register/register').then(m => m.Register),
  },
  {
    path: 'forgot-password',
    loadComponent: () =>
      import('./auth/forgot-password/forgot-password').then(m => m.ForgotPassword),
  },
  {
    path: 'reset-password',
    loadComponent: () =>
      import('./auth/reset-password/reset-password').then(m => m.ResetPassword),
  },

  // Espace CLIENT (rôle USER)
  {
    path: 'client',
    canActivate: [authGuard],
    data: { role: 'USER' },
    loadComponent: () =>
      import('./layouts/client-layout/client-layout').then(m => m.ClientLayout),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./client/client-dashboard/client-dashboard').then(m => m.ClientDashboard),
      },
      {
        path: 'accounts',
        loadComponent: () =>
          import('./client/accounts/accounts').then(m => m.Accounts),
      },
      {
        path: 'transactions',
        loadComponent: () =>
          import('./client/transactions/transactions').then(m => m.Transactions),
      },
      {
        path: 'transactions/:id',
        loadComponent: () =>
          import('./client/transaction-detail/transaction-detail').then(m => m.TransactionDetail),
      },
      {
        path: 'budgets',
        loadComponent: () =>
          import('./client/budgets/budgets').then(m => m.Budgets),
      },
      {
        path: 'forecast',
        loadComponent: () =>
          import('./client/forecast/forecast').then(m => m.Forecast),
      },
    ],
  },

  // Espace ADMIN (rôle ADMIN)
  {
    path: 'admin',
    canActivate: [authGuard],
    data: { role: 'ADMIN' },
    loadComponent: () =>
      import('./layouts/admin-layout/admin-layout').then(m => m.AdminLayout),
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./admin/admin-dashboard/admin-dashboard').then(m => m.AdminDashboard),
      },
      {
        path: 'users',
        loadComponent: () =>
          import('./admin/users/users').then(m => m.Users),
      },
      {
        path: 'transactions',
        loadComponent: () =>
          import('./admin/transactions/transactions').then(m => m.AdminTransactions),
      },
      {
        path: 'profile',
        loadComponent: () =>
          import('./admin/profile/profile').then(m => m.Profile),
      },
    ],
  },

  // Toujours EN DERNIER
  { path: '**', redirectTo: 'login' },
];
