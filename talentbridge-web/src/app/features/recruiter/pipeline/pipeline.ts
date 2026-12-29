import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LEVEL, STATUS, STATUS_COLOR, errorText } from '../../../core/labels';
import { ManagedOffer, Match, Profile, RecruiterApplication } from '../../../core/models';
import { RecruiterService } from '../../../core/recruiter.service';
import { Icon } from '../../../shared/icon/icon';

const NEXT: Record<string, string[]> = { APPLIED: ['CV_SCREENING', 'REJECTED'],
  CV_SCREENING: ['SHORTLISTED', 'REJECTED'], SHORTLISTED: ['INTERVIEW', 'REJECTED'],
  INTERVIEW: ['ACCEPTED', 'REJECTED'], ACCEPTED: [], REJECTED: [] };

@Component({
  selector: 'app-pipeline',
  imports: [FormsModule, DatePipe, Icon],
  template: `
    <div class="stack">
      <div class="row between"><h1>Candidatures</h1>
        <select class="filter" [ngModel]="offerId()" (ngModelChange)="filter($event)">
          <option [ngValue]="null">Toutes les offres</option>
          @for (o of offers(); track o.id) { <option [ngValue]="o.id">{{ o.title }}</option> }
        </select></div>
      @if (message()) { <p class="error">{{ message() }}</p> }
      <div class="board">
        @for (s of statuses; track s) {
          <div class="column" [style.--c]="color[s]">
            <h3>{{ labels[s] }}</h3>
            @for (a of apps(); track a.id) {
              @if (a.status === s) {
                <button class="card" (click)="open(a)"><b>{{ a.candidateName }}</b>
                  <span class="muted">{{ a.offerTitle }}</span>
                  <span class="muted">{{ a.appliedAt | date:'dd/MM/yyyy' }}</span></button>
              }
            }
          </div>
        }
      </div>
    </div>

    @if (selected(); as a) {
      <div class="backdrop" (click)="selected.set(null)"></div>
      <section class="drawer">
        <div class="row between"><div><h2>{{ a.candidateName }}</h2><p class="muted">{{ a.candidateEmail }} · {{ a.offerTitle }}</p></div>
          <button class="btn ghost" (click)="selected.set(null)" aria-label="Fermer"><app-icon name="close" /></button></div>
        @if (message()) { <p class="error">{{ message() }}</p> }
        <div class="row">
          @for (s of next[a.status]; track s) {
            <button class="btn" [class.danger]="s === 'REJECTED'" (click)="move(a, s)">{{ labels[s] }}</button>
          }
          <button class="btn ghost" (click)="download(a)"><app-icon name="download" />CV</button>
        </div>
        @if (match(); as m) {
          <div class="box"><b>Score IA : {{ m.totalScore }} / 100</b><p>{{ m.explanation }}</p></div>
        }
        @if (profile(); as p) {
          <div><h3>Profil</h3><p>{{ p.headline }}</p><p class="muted">{{ p.summary }}</p>
            <div class="row">@for (s of p.skills; track s) { <span class="pill">{{ s }}</span> }</div>
            @for (e of p.experiences; track $index) { <p>{{ e.title }} · {{ e.company }} ({{ e.startDate }} – {{ e.endDate ?? 'en cours' }})</p> }
            @for (e of p.educations; track $index) { <p>{{ level[e.level] }} · {{ e.school }}</p> }
            @for (c of p.certifications; track $index) { <p>{{ c.name }} · {{ c.issuer }}</p> }
            @for (x of p.projects; track $index) { <p><b>{{ x.name }}</b> {{ x.description }}</p> }
          </div>
        }
        @if (a.coverLetter) { <div><h3>Lettre de motivation</h3><p>{{ a.coverLetter }}</p></div> }

        <div class="stack"><h3>Entretiens</h3>
          @for (i of a.interviews; track i.id) {
            <div class="box row between">
              <span>{{ i.scheduledAt | date:'dd/MM/yyyy HH:mm' }} · {{ i.locationOrLink }} · {{ interviewLabel[i.status] }}</span>
              @if (i.status === 'SCHEDULED') {
                <span class="row">
                  <button class="btn ghost" (click)="close(a, i.id, 'COMPLETED')">Terminé</button>
                  <button class="btn ghost" (click)="close(a, i.id, 'CANCELLED')">Annuler</button></span>
              }
            </div>
          }
          @if (a.status === 'SHORTLISTED' || a.status === 'INTERVIEW') {
            <div class="grid">
              <label>Date<input type="datetime-local" [(ngModel)]="date"></label>
              <label>Type<select [(ngModel)]="type"><option value="ONLINE">En ligne</option>
                <option value="ONSITE">Sur site</option><option value="PHONE">Téléphone</option></select></label>
              <label>Lieu ou lien<input [(ngModel)]="place"></label>
            </div>
            <button class="btn" [disabled]="!date || !place" (click)="schedule(a)">
              <app-icon name="calendar" />Planifier</button>
          }
        </div>

        <div class="stack"><h3>Commentaires internes</h3>
          @for (c of a.comments; track c.id) { <div class="box">{{ c.content }}<p class="muted">{{ c.createdAt | date:'dd/MM HH:mm' }}</p></div> }
          <textarea [(ngModel)]="text" placeholder="Ajouter un commentaire"></textarea>
          <button class="btn ghost" [disabled]="!text.trim()" (click)="addComment(a)">Publier</button>
        </div>
        <div><h3>Historique</h3>
          @for (h of a.history; track $index) { <p class="muted">{{ h.changedAt | date:'dd/MM/yyyy HH:mm' }} · {{ labels[h.status] }}</p> }
        </div>
      </section>
    }`,
  styles: `
    .filter{max-width:320px}
    .board{display:grid;grid-auto-flow:column;grid-auto-columns:minmax(220px,1fr);gap:14px;overflow-x:auto;padding-bottom:10px}
    .column{display:grid;gap:10px;align-content:start;background:color-mix(in srgb,var(--c) 10%,#fff);border-top:4px solid var(--c);border-radius:14px;padding:12px;min-height:320px}
    .column button{display:grid;gap:3px;text-align:left;font:inherit;cursor:pointer;padding:14px}
    .box{background:#f5f4ff;border-radius:12px;padding:14px}`
})
export class Pipeline {
  private api = inject(RecruiterService);
  labels = STATUS;
  color = STATUS_COLOR;
  level = LEVEL;
  next = NEXT;
  statuses = Object.keys(STATUS);
  interviewLabel: Record<string, string> = { SCHEDULED: 'Planifié', COMPLETED: 'Terminé', CANCELLED: 'Annulé' };
  offers = signal<ManagedOffer[]>([]);
  offerId = signal<number | null>(null);
  apps = signal<RecruiterApplication[]>([]);
  selected = signal<RecruiterApplication | null>(null);
  profile = signal<Profile | null>(null);
  match = signal<Match | null>(null);
  message = signal('');
  text = '';
  date = '';
  type = 'ONLINE';
  place = '';

  constructor() {
    this.api.offers().subscribe(p => this.offers.set(p.content));
    this.load();
  }

  load() {
    this.api.applications(this.offerId()).subscribe({
      next: a => this.apps.set(a), error: e => this.message.set(errorText(e))
    });
  }
  filter(id: number | null) { this.offerId.set(id); this.load(); }

  open(a: RecruiterApplication) {
    this.selected.set(a);
    this.profile.set(null);
    this.match.set(null);
    this.message.set('');
    this.text = this.date = this.place = '';
    this.api.candidate(a.id).subscribe(p => { if (this.selected()?.id === a.id) this.profile.set(p); });
    this.api.match(a.id).subscribe({
      next: m => { if (this.selected()?.id === a.id) this.match.set(m); },
      error: () => {} // pas encore analysée
    });
  }

  move(a: RecruiterApplication, status: string) { this.apply(this.api.status(a.id, status, '')); }

  schedule(a: RecruiterApplication) {
    this.apply(this.api.schedule(a.id,
      { scheduledAt: new Date(this.date).toISOString(), type: this.type, locationOrLink: this.place }));
  }
  close(a: RecruiterApplication, id: number, status: string) { this.apply(this.api.interview(a.id, id, status, '')); }

  addComment(a: RecruiterApplication) {
    this.api.comment(a.id, this.text).subscribe({
      next: updated => { this.selected.set(updated); this.text = ''; this.message.set(''); this.load(); },
      error: e => this.message.set(errorText(e))
    });
  }

  download(a: RecruiterApplication) {
    this.api.cv(a.id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `CV-${a.candidateName}.${blob.type === 'application/pdf' ? 'pdf' : 'docx'}`;
      link.click();
      URL.revokeObjectURL(url);
    });
  }

  private apply(request: ReturnType<RecruiterService['status']>) {
    request.subscribe({
      next: updated => { this.selected.set(updated); this.message.set(''); this.load(); },
      error: e => this.message.set(errorText(e))
    });
  }
}
