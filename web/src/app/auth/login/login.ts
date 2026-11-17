import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { PASSWORD_RULE_MESSAGE, checkPassword } from '../../core/utils/password';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';
  error = signal('');
  loading = signal(false);

  async submit(): Promise<void> {
    if (this.loading()) return;

    if (!this.email.trim() || !this.password) {
      this.error.set('Veuillez saisir votre e-mail et votre mot de passe.');
      return;
    }
    if (!checkPassword(this.password).valid) {
      this.error.set(PASSWORD_RULE_MESSAGE);
      return;
    }

    this.loading.set(true);
    this.error.set('');
    const result = await this.auth.login(this.email, this.password);
    this.loading.set(false);

    if (!result.success) {
      this.error.set(result.message);
      return;
    }
    this.router.navigate([this.auth.homeUrl()]);
  }
}