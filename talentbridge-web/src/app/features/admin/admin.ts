import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { errorText } from '../../core/labels';
import { User } from '../../core/models';
import { PlatformService } from '../../core/platform.service';

@Component({
  selector: 'app-admin',
  imports: [FormsModule],
  template: `
    <div class="stack">
      <h1>Administration de la plateforme</h1>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <div class="grid">
        @for (k of kpis(); track k.label) {
          <div class="card"><p class="muted">{{ k.label }}</p><strong>{{ k.value }}</strong></div>
        }
      </div>
      <div class="card stack">
        <div class="row between"><h2>Utilisateurs</h2>
          <input class="search" [ngModel]="query()" (ngModelChange)="query.set($event)" placeholder="Nom ou e-mail"></div>
        <div class="table"><table>
          <tr><th>Nom</th><th>E-mail</th><th>Rôle</th><th>État</th><th></th></tr>
          @for (u of filtered(); track u.id) {
            <tr><td>{{ u.fullName }}</td><td>{{ u.email }}</td><td><span class="pill">{{ u.roles.join(', ') }}</span></td>
              <td><span class="badge" [class.ACCEPTED]="u.enabled" [class.REJECTED]="!u.enabled">
                {{ u.enabled ? 'Actif' : 'Désactivé' }}</span></td>
              <td>@if (!u.roles.includes('ADMIN')) {
                <button class="btn ghost" (click)="toggle(u)">{{ u.enabled ? 'Désactiver' : 'Activer' }}</button> }</td></tr>
          }
        </table></div>
      </div>
      <div class="card stack"><h2>Entreprises</h2>
        @for (c of companies(); track c.id) {
          <div class="row between"><b>{{ c.name }}</b><span class="muted">{{ c.location }}</span></div>
        } @empty { <p class="muted">Aucune entreprise.</p> }
      </div>
    </div>`,
  styles: `.search{max-width:260px} .table{overflow-x:auto}
    table{width:100%;border-collapse:collapse} td,th{padding:11px;text-align:left;border-bottom:1px solid var(--line)}
    th{background:#f3f6ff}`
})
export class Admin {
  private api = inject(PlatformService);
  users = signal<User[]>([]);
  companies = signal<{ id: number; name: string; location: string }[]>([]);
  query = signal('');
  error = signal('');

  filtered = computed(() => {
    const q = this.query().toLowerCase();
    return this.users().filter(u => `${u.fullName} ${u.email}`.toLowerCase().includes(q));
  });
  kpis = computed(() => [
    { label: 'Utilisateurs', value: this.users().length },
    { label: 'Candidats', value: this.users().filter(u => u.roles.includes('CANDIDATE')).length },
    { label: 'Recruteurs', value: this.users().filter(u => u.roles.includes('RECRUITER')).length },
    { label: 'Entreprises', value: this.companies().length }
  ]);

  constructor() {
    this.load();
    this.api.companies().subscribe({ next: c => this.companies.set(c), error: e => this.error.set(errorText(e)) });
  }
  load() {
    this.api.users().subscribe({ next: u => this.users.set(u), error: e => this.error.set(errorText(e)) });
  }
  toggle(u: User) {
    this.api.setEnabled(u.id, !u.enabled).subscribe({
      next: () => { this.error.set(''); this.load(); }, error: e => this.error.set(errorText(e))
    });
  }
}
