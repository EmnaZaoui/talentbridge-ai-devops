import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../../../core/auth.service';
import { STATUS } from '../../../core/labels';
import { Application, Cv, Profile } from '../../../core/models';
import { RecruitmentService } from '../../../core/recruitment.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, DatePipe],
  template: `
    <div class="stack">
      <div class="row between">
        <div><h1>Bonjour, {{ auth.user()?.fullName }}</h1><p class="muted">Voici l’état de vos démarches.</p></div>
        <a class="btn" routerLink="/offers">Explorer les offres</a>
      </div>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <div class="grid">
        <div class="card"><p class="muted">Candidatures</p><strong>{{ apps().length }}</strong></div>
        <div class="card"><p class="muted">Entretiens à venir</p><strong>{{ interviews().length }}</strong></div>
        <div class="card"><p class="muted">CV déposés</p><strong>{{ cvs().length }}</strong></div>
      </div>
      <div class="grid">
        <div class="card stack">
          <h2>Candidatures par étape</h2>
          <div class="bars">
            @for (b of bars(); track b.label) {
              <div><b>{{ b.count }}</b><i [style.height.px]="b.height"></i><small>{{ b.label }}</small></div>
            }
          </div>
        </div>
        <div class="card stack center">
          <h2>Profil complété</h2>
          <div class="ring" [style.background]="ring()"><span>{{ completion() }}%</span></div>
          <a class="btn ghost" routerLink="/profile">Compléter mon profil</a>
        </div>
      </div>
      <div class="card stack">
        <h2>Prochains entretiens</h2>
        @for (i of interviews(); track i.id) {
          <div class="row between">
            <div><b>{{ i.title }}</b><p class="muted">{{ i.locationOrLink }}</p></div>
            <span class="pill">{{ i.scheduledAt | date:'dd/MM/yyyy HH:mm' }}</span>
          </div>
        } @empty { <p class="muted">Aucun entretien planifié.</p> }
      </div>
    </div>`,
  styles: `
    strong{font-size:2.2rem;font-weight:600}
    .bars{display:flex;gap:10px;align-items:flex-end;text-align:center;height:190px}
    .bars div{flex:1;display:grid;gap:5px;min-width:0} small{color:var(--muted);font-size:.72rem}
    .bars i{display:block;border-radius:10px;background:linear-gradient(var(--blue),#9bb8f6)}
    .bars div:nth-child(even) i{background:linear-gradient(var(--teal),#a5dfdc)}
    .center{justify-items:center}
    .ring{width:130px;height:130px;border-radius:50%;display:grid;place-items:center}
    .ring span{width:106px;height:106px;border-radius:50%;background:#fff;display:grid;place-items:center;font-size:1.6rem;font-weight:600}`
})
export class Dashboard {
  auth = inject(AuthService);
  private api = inject(RecruitmentService);
  apps = signal<Application[]>([]);
  cvs = signal<Cv[]>([]);
  profile = signal<Profile | null>(null);
  error = signal('');

  interviews = computed(() => this.apps()
    .flatMap(a => a.interviews.map(i => ({ ...i, title: a.offerTitle })))
    .filter(i => i.status === 'SCHEDULED' && new Date(i.scheduledAt) > new Date())
    .sort((a, b) => a.scheduledAt.localeCompare(b.scheduledAt)));

  bars = computed(() => Object.entries(STATUS).map(([key, label]) => {
    const count = this.apps().filter(a => a.status === key).length;
    return { label, count, height: 8 + count / Math.max(this.apps().length, 1) * 120 };
  }));

  completion = computed(() => {
    const p = this.profile();
    const checks = [p?.headline, p?.summary, p?.location, p?.skills.length,
      p?.experiences.length, p?.educations.length, this.cvs().length];
    return Math.round(checks.filter(Boolean).length / checks.length * 100);
  });
  ring = computed(() => `conic-gradient(var(--teal) ${this.completion()}%, var(--line) 0)`);

  constructor() {
    forkJoin({
      apps: this.api.applications(),
      cvs: this.api.cvs(),
      profile: this.api.profile().pipe(catchError(() => of(null)))
    }).subscribe({
      next: r => { this.apps.set(r.apps.content); this.cvs.set(r.cvs); this.profile.set(r.profile); },
      error: () => this.error.set('Certaines données sont indisponibles.')
    });
  }
}
