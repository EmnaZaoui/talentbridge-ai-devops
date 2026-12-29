import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CONTRACT, LEVEL } from '../../core/labels';
import { Cv, Offer, Page } from '../../core/models';
import { RecruitmentService } from '../../core/recruitment.service';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-offers',
  imports: [FormsModule, RouterLink, Icon],
  template: `
    <div class="stack">
      <div><h1>Offres d’emploi</h1><p class="muted">{{ page()?.totalElements ?? 0 }} offre(s) publiée(s)</p></div>
      <form class="card filters" (ngSubmit)="load(0)">
        <input name="keyword" [(ngModel)]="filter.keyword" placeholder="Poste ou mot-clé">
        <input name="skill" [(ngModel)]="filter.skill" placeholder="Compétence">
        <input name="location" [(ngModel)]="filter.location" placeholder="Ville">
        <select name="contractType" [(ngModel)]="filter.contractType">
          <option value="">Tous les contrats</option>
          @for (t of types; track t[0]) { <option [value]="t[0]">{{ t[1] }}</option> }
        </select>
        <button class="btn"><app-icon name="search" />Rechercher</button>
      </form>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <div class="grid">
        @for (o of page()?.content; track o.id) {
          <article class="card stack" tabindex="0" (click)="open(o)" (keyup.enter)="open(o)">
            <div class="row between">
              <span class="logo">{{ o.companyName[0] }}</span>
              @if (applied().has(o.id)) { <span class="badge ACCEPTED">Déjà postulé</span> }
            </div>
            <div><h3>{{ o.title }}</h3><p class="muted">{{ o.companyName }}</p></div>
            <div class="row">
              <span class="pill"><app-icon name="pin" />{{ o.location }}</span>
              <span class="pill"><app-icon name="briefcase" />{{ contract[o.contractType] }}</span>
            </div>
          </article>
        } @empty { <p class="muted">Aucune offre trouvée.</p> }
      </div>
      @if (page(); as p) {
        <div class="row">
          <button class="btn ghost" [disabled]="p.page === 0" (click)="load(p.page - 1)">Précédent</button>
          <span class="muted">Page {{ p.page + 1 }} sur {{ p.totalPages || 1 }}</span>
          <button class="btn ghost" [disabled]="p.page + 1 >= p.totalPages" (click)="load(p.page + 1)">Suivant</button>
        </div>
      }
    </div>

    @if (selected(); as o) {
      <div class="backdrop" (click)="selected.set(null)"></div>
      <section class="drawer stack">
        <div class="row between"><h2>{{ o.title }}</h2>
          <button class="btn ghost" (click)="selected.set(null)" aria-label="Fermer"><app-icon name="close" /></button></div>
        <p class="muted">{{ o.companyName }} · {{ o.location }} · {{ contract[o.contractType] }}</p>
        <p>{{ o.description }}</p>
        @if (o.responsibilities) { <div><h3>Missions</h3><p>{{ o.responsibilities }}</p></div> }
        <p class="muted">{{ o.minExperienceYears }} an(s) d’expérience · {{ level[o.educationLevel] }}</p>
        <div><h3>Compétences requises</h3>
          <div class="row">@for (s of o.requiredSkills; track s) { <span class="pill">{{ s }}</span> }</div></div>
        @if (o.preferredSkills.length) {
          <div><h3>Appréciées</h3>
            <div class="row">@for (s of o.preferredSkills; track s) { <span class="pill">{{ s }}</span> }</div></div>
        }
        @if (isCandidate && !applied().has(o.id)) {
          @if (cvs().length) {
            <label>CV à joindre<select [(ngModel)]="cvId">
              @for (c of cvs(); track c.id) { <option [ngValue]="c.id">{{ c.fileName }}</option> }
            </select></label>
            <label>Lettre de motivation<textarea [(ngModel)]="letter" maxlength="3000"></textarea></label>
            <button class="btn" [disabled]="!cvId || busy()" (click)="apply(o)">Envoyer ma candidature</button>
          } @else {
            <p class="muted">Ajoutez d’abord un CV dans <a routerLink="/cvs"><b>Mes CV</b></a>.</p>
          }
        }
        @if (message()) { <p [class]="success() ? 'success' : 'error'">{{ message() }}</p> }
      </section>
    }`,
  styles: `
    .filters{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:10px}
    article{cursor:pointer;transition:.2s} article:hover{border-color:var(--mauve);transform:translateY(-2px)}
    .logo{width:42px;height:42px;border-radius:12px;background:var(--mauve-soft);display:grid;place-items:center;font-weight:700}
    .backdrop{position:fixed;inset:0;background:rgba(20,26,46,.3);z-index:5}
    .drawer{position:fixed;z-index:6;top:0;right:0;bottom:0;width:min(520px,100%);background:#fff;padding:28px;overflow-y:auto;align-content:start}`
})
export class Offers {
  private http = inject(HttpClient);
  private api = inject(RecruitmentService);
  isCandidate = inject(AuthService).has('CANDIDATE');
  types = Object.entries(CONTRACT);
  contract = CONTRACT;
  level = LEVEL;
  filter = { keyword: '', skill: '', location: '', contractType: '' };
  cvId: number | null = null;
  letter = '';
  page = signal<Page<Offer> | null>(null);
  selected = signal<Offer | null>(null);
  cvs = signal<Cv[]>([]);
  applied = signal(new Set<number>());
  busy = signal(false);
  message = signal('');
  success = signal(false);
  error = signal('');

  constructor() {
    this.load(0);
    if (this.isCandidate) {
      this.api.cvs().subscribe(c => { this.cvs.set(c); this.cvId = c[0]?.id ?? null; });
      this.api.applications().subscribe(p => this.applied.set(new Set(p.content.map(a => a.offerId))));
    }
  }

  load(number: number) {
    let params = new HttpParams().set('page', number).set('size', 9);
    for (const [key, value] of Object.entries(this.filter)) if (value) params = params.set(key, value);
    this.http.get<Page<Offer>>('/api/jobs/offers', { params }).subscribe({
      next: p => { this.page.set(p); this.error.set(''); },
      error: () => this.error.set('Impossible de charger les offres.')
    });
  }

  open(offer: Offer) {
    this.selected.set(offer);
    this.message.set('');
    this.letter = '';
  }

  apply(offer: Offer) {
    if (!this.cvId) return;
    this.busy.set(true);
    this.api.apply(offer.id, this.cvId, this.letter).subscribe({
      next: () => {
        this.applied.update(set => new Set(set).add(offer.id));
        this.done('Candidature envoyée', true);
      },
      error: e => this.done(e.error?.detail ?? 'Envoi impossible', false)
    });
  }

  private done(text: string, ok: boolean) {
    this.message.set(text);
    this.success.set(ok);
    this.busy.set(false);
  }
}
