import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { API_URL } from '../config/api';
import { SessionService } from '../services/session.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const session = inject(SessionService);
  const router = inject(Router);

  if (!req.url.startsWith(API_URL)) {
    return next(req);
  }

  // login et register ne reçoivent jamais de token (un ancien token rendrait la requête invalide)
  const isAuthCall =
    req.url.startsWith(`${API_URL}/auth/login`) || req.url.startsWith(`${API_URL}/auth/register`);

  const token = session.token();
  const request =
    token && !isAuthCall ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(request).pipe(
    catchError((err: HttpErrorResponse) => {
      // Token expiré ou compte désactivé : on ferme la session
      if (err.status === 401 && !isAuthCall && session.token()) {
        session.clear();
        router.navigate(['/login']);
      }
      return throwError(() => err);
    })
  );
};