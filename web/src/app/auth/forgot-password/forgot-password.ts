import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { PASSWORD_RULE_MESSAGE, checkPassword } from '../../core/utils/password';
@Component({
  selector: 'app-forgot-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css'
})
export class ForgotPassword {
  private auth = inject(AuthService);

  step = 1; // 1 = e-mail, 2 = code + nouveau mot de passe, 3 = terminé
  email = '';
  code = '';
  password = '';
  confirm = '';
  demoCode = '';
  error = '';
  success = '';

  sendCode(): void {
    this.error = '';
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.error = "L'adresse e-mail n'est pas valide.";
      return;
    }
    const result = this.auth.requestPasswordReset(this.email);
    // Mode démo : on affiche le code (le backend l'enverra par e-mail)
    this.demoCode = result.code ?? '';
    this.step = 2;
  }

  reset(): void {
    this.error = '';
    if (!this.code.trim()) {
      this.error = 'Saisissez le code reçu.';
      return;
    }
        if (!checkPassword(this.password).valid) {
      this.error = PASSWORD_RULE_MESSAGE;
      return;
    }
    if (this.password !== this.confirm) {
      this.error = 'Les mots de passe ne correspondent pas.';
      return;
    }

    const result = this.auth.resetPassword(this.email, this.code, this.password);
    if (!result.success) {
      this.error = result.message;
      return;
    }
    this.success = result.message;
    this.step = 3;
  }

  back(): void {
    this.step = 1;
    this.error = '';
    this.code = this.password = this.confirm = '';
  }
}