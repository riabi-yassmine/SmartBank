import { HttpErrorResponse } from '@angular/common/http';

export function httpErrorMessage(
  err: unknown,
  fallback = 'Une erreur est survenue. Réessayez.'
): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Serveur injoignable. Vérifiez que le backend est démarré.';
    }
    const message = err.error?.message;
    if (typeof message === 'string' && message) {
      return message;
    }
  }
  return fallback;
}