import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = route => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const user = auth.currentUser();

  // Pas connecté -> page de connexion
  if (!user) {
    return router.createUrlTree(['/login']);
  }

  // Mauvais rôle -> redirection vers son propre espace
  const requiredRole = route.data['role'];
  if (requiredRole && user.role !== requiredRole) {
    return router.createUrlTree([auth.homeUrl()]);
  }

  return true;
};