import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/auth.service';
import {
  PASSWORD_MIN_LENGTH,
  PASSWORD_RULE_MESSAGE,
  checkPassword,
} from '../../core/utils/password';

@Component({
  selector: 'app-profile',
  imports: [DatePipe, FormsModule],
  templateUrl: './profile.html',
  styleUrl: './profile.css'
})
export class Profile {
  private auth = inject(AuthService);

  user = this.auth.currentUser;
  readonly minLength = PASSWORD_MIN_LENGTH;

  current = '';
  next = '';
  confirm = '';

  error = signal('');
  success = signal('');
  loading = signal(false);

  // Vérification en direct du nouveau mot de passe
  get check() {
    return checkPassword(this.next);
  }

  async submit(): Promise<void> {
    if (this.loading()) return;
    this.error.set('');
    this.success.set('');

    if (!this.current) {
      this.error.set('Saisissez votre mot de passe actuel.');
      return;
    }
    if (!this.check.valid) {
      this.error.set(PASSWORD_RULE_MESSAGE);
      return;
    }
    if (this.next !== this.confirm) {
      this.error.set('Les mots de passe ne correspondent pas.');
      return;
    }

    this.loading.set(true);
    const result = await this.auth.changePassword(this.current, this.next);
    this.loading.set(false);

    if (!result.success) {
      this.error.set(result.message);
      return;
    }

    this.success.set(result.message);
    this.current = this.next = this.confirm = '';
  }
}