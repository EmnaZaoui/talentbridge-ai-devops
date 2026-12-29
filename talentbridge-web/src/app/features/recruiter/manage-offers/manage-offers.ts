import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CONTRACT, LEVEL, errorText } from '../../../core/labels';
import { ManagedOffer, Weights } from '../../../core/models';
import { RecruiterService } from '../../../core/recruiter.service';
import { Icon } from '../../../shared/icon/icon';

const EMPTY_DRAFT = { title: '', description: '', responsibilities: '', location: '', contractType: 'CDI',
  educationLevel: 'LICENCE', minExperienceYears: 0, required: '', preferred: '' };
const DEFAULT_WEIGHTS: Weights = { requiredSkills: 40, preferredSkills: 15, experience: 20, education: 10, semantic: 15 };
const STATE: Record<string, string> = { DRAFT: 'Brouillon', PUBLISHED: 'Publiée', ARCHIVED: 'Archivée' };

@Component({
  selector: 'app-manage-offers',
  imports: [FormsModule, Icon],
  template: `
    <div class="stack">
      <div class="row between"><h1>Mes offres</h1>
        <button class="btn" (click)="edit(null)"><app-icon name="plus" />Nouvelle offre</button></div>
      @if (message()) { <p class="error">{{ message() }}</p> }
      <div class="grid">
        @for (o of offers(); track o.id) {
          <article class="card stack" [class]="'card stack ' + o.status">
            <div class="row between"><h3>{{ o.title }}</h3><span class="badge">{{ state[o.status] }}</span></div>
            <p class="muted">{{ o.location }} · {{ contract[o.contractType] }}</p>
            <div class="row">@for (s of o.requiredSkills; track s) { <span class="pill">{{ s }}</span> }</div>
            <div class="row">
              @if (o.status === 'ARCHIVED') {
                <button class="btn" (click)="run('restore', o.id)">Restaurer</button>
              } @else {
                <button class="btn ghost" (click)="edit(o)"><app-icon name="edit" />Modifier</button>
                <button class="btn ghost" (click)="run('archive', o.id)">Archiver</button>
              }
              @if (o.status === 'DRAFT') {
                <button class="btn" (click)="run('publish', o.id)">Publier</button>
                <button class="btn danger" (click)="run('deleteOffer', o.id)" aria-label="Supprimer"><app-icon name="trash" /></button>
              }
            </div>
          </article>
        } @empty { <p class="muted">Aucune offre pour le moment.</p> }
      </div>
    </div>

    @if (draft(); as d) {
      <div class="backdrop" (click)="draft.set(null)"></div>
      <section class="drawer">
        <div class="row between"><h2>{{ editing() ? 'Modifier l’offre' : 'Nouvelle offre' }}</h2>
          <button class="btn ghost" (click)="draft.set(null)" aria-label="Fermer"><app-icon name="close" /></button></div>
        <label>Titre<input [(ngModel)]="d.title"></label>
        <label>Description<textarea [(ngModel)]="d.description"></textarea></label>
        <label>Missions<textarea [(ngModel)]="d.responsibilities"></textarea></label>
        <div class="grid">
          <label>Ville<input [(ngModel)]="d.location"></label>
          <label>Contrat<select [(ngModel)]="d.contractType">
            @for (t of contracts; track t[0]) { <option [value]="t[0]">{{ t[1] }}</option> }</select></label>
          <label>Niveau<select [(ngModel)]="d.educationLevel">
            @for (l of levels; track l[0]) { <option [value]="l[0]">{{ l[1] }}</option> }</select></label>
          <label>Expérience (années)<input type="number" min="0" max="40" [(ngModel)]="d.minExperienceYears"></label>
        </div>
        <label>Compétences requises (séparées par des virgules)<input [(ngModel)]="d.required"></label>
        <label>Compétences appréciées<input [(ngModel)]="d.preferred"></label>
        <h3>Critères de matching (total : {{ total() }} / 100)</h3>
        <div class="grid">
          @for (c of criteria; track c[0]) {
            <label>{{ c[1] }}<input type="number" min="0" max="100" [(ngModel)]="weights[c[0]]"></label>
          }
        </div>
        @if (formError()) { <p class="error">{{ formError() }}</p> }
        <button class="btn" (click)="save()" [disabled]="total() !== 100">Enregistrer</button>
      </section>
    }`,
  styles: `article{border-top:5px solid var(--blue)} article.PUBLISHED{border-top-color:var(--green)}
    article.DRAFT{border-top-color:var(--amber)} article.ARCHIVED{border-top-color:var(--violet)}`
})
export class ManageOffers {
  private api = inject(RecruiterService);
  state = STATE;
  contract = CONTRACT;
  contracts = Object.entries(CONTRACT);
  levels = Object.entries(LEVEL);
  criteria: [keyof Weights, string][] = [['requiredSkills', 'Compétences requises'],
    ['preferredSkills', 'Compétences appréciées'], ['experience', 'Expérience'],
    ['education', 'Formation'], ['semantic', 'Proximité sémantique']];
  offers = signal<ManagedOffer[]>([]);
  draft = signal<typeof EMPTY_DRAFT | null>(null);
  editing = signal<number | null>(null);
  weights: Weights = { ...DEFAULT_WEIGHTS };
  message = signal('');
  formError = signal('');

  constructor() { this.load(); }

  load() {
    this.api.offers().subscribe({ next: p => this.offers.set(p.content), error: e => this.message.set(errorText(e)) });
  }
  total() { return Object.values(this.weights).reduce((a, b) => a + (b || 0), 0); }

  edit(o: ManagedOffer | null) {
    this.editing.set(o?.id ?? null);
    this.weights = { ...(o?.weights ?? DEFAULT_WEIGHTS) };
    this.formError.set('');
    this.draft.set(o ? { title: o.title, description: o.description, responsibilities: o.responsibilities ?? '',
      location: o.location, contractType: o.contractType, educationLevel: o.educationLevel,
      minExperienceYears: o.minExperienceYears, required: o.requiredSkills.join(', '),
      preferred: o.preferredSkills.join(', ') } : { ...EMPTY_DRAFT });
  }

  save() {
    const { required, preferred, ...rest } = this.draft()!;
    const list = (text: string) => text.split(',').map(s => s.trim()).filter(Boolean);
    const body = { ...rest, requiredSkills: list(required), preferredSkills: list(preferred) };
    this.api.saveOffer(this.editing(), body).subscribe({
      next: offer => {
        this.editing.set(offer.id);
        this.api.criteria(offer.id, this.weights).subscribe({
          next: () => { this.draft.set(null); this.load(); },
          error: e => this.formError.set(errorText(e))
        });
      },
      error: e => this.formError.set(errorText(e))
    });
  }

  run(action: 'publish' | 'archive' | 'restore' | 'deleteOffer', id: number) {
    this.api[action](id).subscribe({
      next: () => { this.message.set(''); this.load(); },
      error: e => this.message.set(errorText(e))
    });
  }
}
