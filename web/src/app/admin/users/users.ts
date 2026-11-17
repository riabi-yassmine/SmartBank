import { Component, effect, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { User } from '../../core/models/user.model';
import { UserService } from '../../core/services/user.service';
import { httpErrorMessage } from '../../core/utils/http-error';

@Component({
  selector: 'app-users',
  imports: [FormsModule, DatePipe],
  templateUrl: './users.html',
  styleUrl: './users.css'
})
export class Users {
  private userService = inject(UserService);

  search = signal('');
  filteredUsers = signal<User[]>([]);
  loading = signal(true);
  error = signal('');
  message = signal('');
  messageIsError = signal(false);

  constructor() {
    // US30 : la recherche appelle l'API 250 ms après la dernière frappe
    effect(onCleanup => {
      const q = this.search();
      const timer = setTimeout(() => void this.runSearch(q), 250);
      onCleanup(() => clearTimeout(timer));
    });
  }

  private async runSearch(q: string): Promise<void> {
    try {
      const list = await this.userService.search(q);
      if (q === this.search()) {
        this.filteredUsers.set(list);
        this.error.set('');
      }
    } catch (err) {
      this.error.set(httpErrorMessage(err));
    } finally {
      this.loading.set(false);
    }
  }

  // US31 : activer / désactiver
  async toggle(user: User): Promise<void> {
    const action = user.active ? 'désactiver' : 'activer';
    if (!confirm(`Voulez-vous ${action} le compte de ${user.name} ?`)) {
      return;
    }

    const result = await this.userService.setActive(user.id, !user.active);
    this.message.set(result.message);
    this.messageIsError.set(!result.success);

    if (result.success) {
      await this.runSearch(this.search());
    }
  }
}