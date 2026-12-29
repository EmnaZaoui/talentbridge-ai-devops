import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { STATUS } from '../../../core/labels';
import { Application } from '../../../core/models';
import { RecruitmentService } from '../../../core/recruitment.service';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-applications',
  imports: [DatePipe, Icon],
  template: `
    <div class="stack">
      <div><h1>Mes candidatures</h1><p class="muted">Suivez chaque étape de votre recrutement.</p></div>
      @if (error()) { <p class="error">{{ error() }}</p> }
      @for (a of apps(); track a.id) {
        <div class="card stack">
          <div class="row between">
            <div><h3>{{ a.offerTitle }}</h3>
              <p class="muted">{{ a.offer?.companyName ?? 'Entreprise momentanément indisponible' }} · envoyée le {{ a.appliedAt | date:'dd/MM/yyyy' }}</p></div>
            <span class="badge {{ a.status }}">{{ labels[a.status] }}</span>
          </div>
          <ol>
            @for (step of steps; track step) {
              <li [class.done]="reached(a, step)">
                <i>@if (reached(a, step)) { <app-icon name="check" /> }</i>{{ labels[step] }}
              </li>
            }
          </ol>
          @for (i of a.interviews; track i.id) {
            <p class="row"><app-icon name="calendar" />{{ i.scheduledAt | date:'dd/MM/yyyy HH:mm' }} · {{ i.locationOrLink }}
              @if (i.status === 'CANCELLED') { <span class="badge REJECTED">Annulé</span> }</p>
          }
        </div>
      } @empty { <p class="muted">Vous n’avez pas encore postulé.</p> }
    </div>`,
  styles: `
    ol{display:grid;grid-template-columns:repeat(5,1fr);list-style:none;text-align:center;font-size:.8rem;color:var(--muted)}
    li{display:grid;justify-items:center;gap:6px;border-top:2px solid var(--line)}
    li.done{border-color:var(--teal);color:var(--ink);font-weight:600}
    i{width:26px;height:26px;margin-top:-14px;border-radius:50%;background:#fff;border:2px solid var(--line);display:grid;place-items:center}
    li.done i{background:var(--teal);border-color:var(--teal);color:#fff}`
})
export class Applications {
  private api = inject(RecruitmentService);
  labels = STATUS;
  steps = ['APPLIED', 'CV_SCREENING', 'SHORTLISTED', 'INTERVIEW', 'ACCEPTED'];
  apps = signal<Application[]>([]);
  error = signal('');

  constructor() {
    this.api.applications().subscribe({
      next: p => this.apps.set(p.content),
      error: () => this.error.set('Impossible de charger vos candidatures.')
    });
  }

  reached(a: Application, step: string) { return a.history.some(h => h.status === step); }
}
