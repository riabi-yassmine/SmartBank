
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-forgot-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css'
})
export class ForgotPassword {
  private auth = inject(AuthService);

  step = 1;
  email = '';
  error = '';
  success = '';
  loading = false;

  async sendCode(): Promise<void> {
    this.error = '';
    this.success = '';

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.error = "L'adresse e-mail n'est pas valide.";
      return;
    }

    if (this.loading) return;

    this.loading = true;

    const result = await this.auth.requestPasswordReset(this.email);

    this.loading = false;

    if (!result.success) {
      this.error = result.message;
      return;
    }

    this.success = result.message;
    this.step = 2;
  }
}
