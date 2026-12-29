import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { STATUS, STATUS_COLOR } from '../../../core/labels';
import { ManagedOffer, Match, RecruiterApplication } from '../../../core/models';
import { RecruiterService } from '../../../core/recruiter.service';

@Component({
  selector: 'app-overview',
  imports: [RouterLink],
  template: `
    <div class="stack">
      <div class="row between"><h1>Pilotage du recrutement</h1>
        <a class="btn" routerLink="/manage-offers">Gérer mes offres</a></div>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <div class="grid">
        @for (k of kpis(); track k.label) {
          <div class="card"><p class="muted">{{ k.label }}</p><strong>{{ k.value }}</strong></div>
        }
      </div>
      <div class="grid">
        <div class="card stack"><h2>Candidatures par statut</h2>
          @for (b of statusBars(); track b.label) {
            <div class="line" [style.--c]="b.color"><span>{{ b.label }}</span>
              <div><i [style.width.%]="b.percent"></i></div><b>{{ b.count }}</b></div>
          }
        </div>
        <div class="card stack"><h2>Scores de matching</h2>
          <div class="cols">
            @for (b of scoreBars(); track b.label) {
              <div [style.--c]="b.color"><b>{{ b.count }}</b><i [style.height.px]="b.height"></i><small>{{ b.label }}</small></div>
            }
          </div>
        </div>
      </div>
      <div class="card stack"><h2>Compétences les plus demandées</h2>
        <div class="row">
          @for (s of skills(); track s[0]) { <span class="pill">{{ s[0] }} · {{ s[1] }}</span> }
          @empty { <p class="muted">Publiez une offre pour voir les compétences.</p> }
        </div>
      </div>
    </div>`,
  styles: `
    .line{display:grid;grid-template-columns:110px 1fr 30px;gap:10px;align-items:center;font-size:.9rem}
    .line div{height:10px;border-radius:9px;background:#f0f2f8}
    i{display:block;height:100%;border-radius:9px;background:var(--c)}
    .cols{display:flex;gap:14px;align-items:flex-end;text-align:center;height:200px}
    .cols>div{flex:1;display:grid;gap:6px} .cols i{opacity:.85} small{color:var(--muted)}`
})
export class Overview {
  private api = inject(RecruiterService);
  offers = signal<ManagedOffer[]>([]);
  apps = signal<RecruiterApplication[]>([]);
  matches = signal<Match[]>([]);
  error = signal('');

  kpis = computed(() => [
    { label: 'Offres publiées', value: this.offers().filter(o => o.status === 'PUBLISHED').length },
    { label: 'Candidatures', value: this.apps().length },
    { label: 'Présélectionnés',
      value: this.apps().filter(a => ['SHORTLISTED', 'INTERVIEW', 'ACCEPTED'].includes(a.status)).length },
    { label: 'Entretiens planifiés',
      value: this.apps().flatMap(a => a.interviews).filter(i => i.status === 'SCHEDULED').length }
  ]);

  statusBars = computed(() => Object.entries(STATUS).map(([key, label]) => {
    const count = this.apps().filter(a => a.status === key).length;
    return { label, count, color: STATUS_COLOR[key], percent: count / Math.max(this.apps().length, 1) * 100 };
  }));

  scoreBars = computed(() => [
    { label: '0–39', min: 0, max: 40, color: '#ee7fc0' },
    { label: '40–59', min: 40, max: 60, color: '#f2a945' },
    { label: '60–79', min: 60, max: 80, color: '#4f7fe8' },
    { label: '80–100', min: 80, max: 101, color: '#2fb785' }
  ].map(r => {
    const count = this.matches().filter(m => m.totalScore >= r.min && m.totalScore < r.max).length;
    return { ...r, count, height: 6 + count / Math.max(this.matches().length, 1) * 130 };
  }));

  skills = computed(() => {
    const counts = new Map<string, number>();
    this.offers().flatMap(o => o.requiredSkills).forEach(s => counts.set(s, (counts.get(s) ?? 0) + 1));
    return [...counts].sort((a, b) => b[1] - a[1]).slice(0, 12);
  });

  constructor() {
    this.api.applications().subscribe({
      next: a => this.apps.set(a), error: () => this.error.set('Candidatures indisponibles (mode dégradé).')
    });
    this.api.offers().pipe(
      map(p => p.content),
      switchMap(offers => {
        this.offers.set(offers);
        return offers.length
          ? forkJoin(offers.map(o => this.api.ranking(o.id).pipe(catchError(() => of([] as Match[])))))
          : of([] as Match[][]);
      })
    ).subscribe({
      next: r => this.matches.set(r.flat()),
      error: () => this.error.set('Offres indisponibles (mode dégradé).')
    });
  }
}
