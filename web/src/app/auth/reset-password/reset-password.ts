
import { Component, inject } from '@angular/core';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import {
  PASSWORD_RULE_MESSAGE,
  checkPassword
} from '../../core/utils/password';

@Component({
  selector: 'app-reset-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css'
})
export class ResetPassword {
  private auth = inject(AuthService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  token = this.route.snapshot.queryParamMap.get('token') ?? '';
  password = '';
  confirm = '';
  error = '';
  success = '';
  loading = false;

  get check() {
    return checkPassword(this.password);
  }

  async reset(): Promise<void> {
    this.error = '';
    this.success = '';

    if (!this.token) {
      this.error = 'Lien de réinitialisation invalide.';
      return;
    }

    if (!this.check.valid) {
      this.error = PASSWORD_RULE_MESSAGE;
      return;
    }

    if (this.password !== this.confirm) {
      this.error = 'Les mots de passe ne correspondent pas.';
      return;
    }

    if (this.loading) return;

    this.loading = true;
    const result = await this.auth.resetPassword(
      this.token,
      this.password
    );
    this.loading = false;

    if (!result.success) {
      this.error = result.message;
      return;
    }

    this.success = result.message;
  }
}
