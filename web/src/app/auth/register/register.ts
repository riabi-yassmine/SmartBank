import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import { PASSWORD_MIN_LENGTH, PASSWORD_RULE_MESSAGE, checkPassword } from '../../core/utils/password';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {
  private auth = inject(AuthService);

  readonly minLength = PASSWORD_MIN_LENGTH;

  name = '';
  email = '';
  password = '';
  confirm = '';
  acceptCgu = false;

  error = signal('');
  success = signal('');
  loading = signal(false);

  // Vérification en direct pendant la saisie
  get check() {
    return checkPassword(this.password);
  }

  async submit(): Promise<void> {
    if (this.loading()) return;
    this.error.set('');
    this.success.set('');

    if (!this.name.trim()) {
      this.error.set('Le nom est obligatoire.');
      return;
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.error.set("L'adresse e-mail n'est pas valide.");
      return;
    }
    if (!this.check.valid) {
      this.error.set(PASSWORD_RULE_MESSAGE);
      return;
    }
    if (this.password !== this.confirm) {
      this.error.set('Les mots de passe ne correspondent pas.');
      return;
    }
    if (!this.acceptCgu) {
      this.error.set("Vous devez accepter les conditions générales d'utilisation.");
      return;
    }

    this.loading.set(true);
    const result = await this.auth.register(this.name, this.email, this.password, this.acceptCgu);
    this.loading.set(false);

    if (!result.success) {
      this.error.set(result.message);
      return;
    }

    this.success.set(result.message);
    this.name = this.email = this.password = this.confirm = '';
    this.acceptCgu = false;
  }
}