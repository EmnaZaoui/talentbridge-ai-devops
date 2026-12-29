import { HttpClient } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth.service';
import { errorText } from '../../../core/labels';
import { AuthResponse } from '../../../core/models';

@Component({
  selector: 'app-company',
  imports: [FormsModule],
  template: `
    @let c = form();
    <div class="stack">
      <div><h1>{{ exists() ? 'Mon entreprise' : 'Créez votre espace entreprise' }}</h1>
        <p class="muted">Ces informations accompagnent vos offres.</p></div>
      <div class="card stack">
        <div class="grid">
          <label>Nom<input [(ngModel)]="c.name"></label>
          <label>Ville<input [(ngModel)]="c.location"></label>
          <label>Site web<input [(ngModel)]="c.website"></label>
        </div>
        <label>Description<textarea [(ngModel)]="c.description" maxlength="2000"></textarea></label>
        @if (message()) { <p class="muted">{{ message() }}</p> }
        <button class="btn" (click)="save()" [disabled]="!c.name">Enregistrer</button>
      </div>
    </div>`
})
export class Company {
  private http = inject(HttpClient);
  private auth = inject(AuthService);
  private router = inject(Router);
  exists = signal(!!this.auth.user()?.companyId);
  form = signal({ name: '', location: '', website: '', description: '' });
  message = signal('');

  constructor() {
    if (this.exists()) this.http.get<any>('/api/jobs/companies/me').subscribe({
      next: c => this.form.set(c), error: e => this.message.set(errorText(e))
    });
  }

  save() {
    const onError = (e: unknown) => this.message.set(errorText(e));
    if (this.exists()) {
      this.http.put('/api/jobs/companies/me', this.form())
        .subscribe({ next: () => this.message.set('Modifications enregistrées'), error: onError });
    } else {
      this.http.post<AuthResponse>('/api/users/me/company', this.form()).subscribe({
        next: r => { this.auth.save(r); this.router.navigateByUrl('/overview'); }, // nouveau token
        error: onError
      });
    }
  }
}
