import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../../core/auth.service';
import { ConfirmService } from '../../../core/confirm.service';
import { LEVEL } from '../../../core/labels';
import { Profile as ProfileData } from '../../../core/models';
import { RecruitmentService } from '../../../core/recruitment.service';
import { Icon } from '../../../shared/icon/icon';

type ListKey = 'experiences' | 'educations' | 'certifications' | 'projects';

const BLANK: Record<ListKey, object> = {
  experiences: { title: '', company: '', startDate: '', endDate: '', description: '' },
  educations: { level: 'LICENCE', school: '', field: '', graduationYear: null },
  certifications: { name: '', issuer: '', obtainedYear: null },
  projects: { name: '', description: '', url: '' }
};

@Component({
  selector: 'app-profile',
  imports: [FormsModule, Icon],
  template: `
    @let p = form();
    <div class="stack">
      <div class="row between">
        <div><h1>Mon profil</h1><p class="muted">Un profil complet améliore l’analyse de vos candidatures.</p></div>
        <button class="btn" (click)="save()" [disabled]="busy() || !p.fullName">Enregistrer</button>
      </div>
      @if (message()) { <p [class]="failed() ? 'error' : 'success'">{{ message() }}</p> }

      <div class="card stack">
        <h2>Informations générales</h2>
        <div class="grid">
          <label>Nom complet<input [(ngModel)]="p.fullName"></label>
          <label>Titre professionnel<input [(ngModel)]="p.headline"></label>
          <label>Téléphone<input [(ngModel)]="p.phone"></label>
          <label>Ville<input [(ngModel)]="p.location"></label>
        </div>
        <label>Présentation<textarea [(ngModel)]="p.summary"></textarea></label>
      </div>

      <div class="card stack">
        <h2>Compétences</h2>
        <div class="row">
          @for (s of p.skills; track s) {
            <span class="pill">{{ s }}<button class="x" (click)="removeSkill(s)" aria-label="Retirer">
              <app-icon name="close" /></button></span>
          }
        </div>
        <div class="row">
          <input class="short" [(ngModel)]="skill" (keyup.enter)="addSkill()" placeholder="Ajouter une compétence">
          <button class="btn ghost" (click)="addSkill()">Ajouter</button>
        </div>
      </div>

      <div class="card stack">
        <div class="row between"><h2>Expériences</h2>
          <button class="btn ghost" (click)="add('experiences')"><app-icon name="plus" />Ajouter</button></div>
        @for (e of p.experiences; track e) {
          <div class="item stack">
            <div class="grid">
              <label>Poste<input [(ngModel)]="e.title"></label>
              <label>Entreprise<input [(ngModel)]="e.company"></label>
              <label>Début<input type="date" [(ngModel)]="e.startDate"></label>
              <label>Fin (vide si en cours)<input type="date" [(ngModel)]="e.endDate"></label>
            </div>
            <label>Description<textarea [(ngModel)]="e.description"></textarea></label>
            <button class="btn ghost del" (click)="remove('experiences', $index)"><app-icon name="trash" />Supprimer</button>
          </div>
        }
      </div>

      <div class="card stack">
        <div class="row between"><h2>Formations</h2>
          <button class="btn ghost" (click)="add('educations')"><app-icon name="plus" />Ajouter</button></div>
        @for (e of p.educations; track e) {
          <div class="item grid">
            <label>Niveau<select [(ngModel)]="e.level">
              @for (l of levels; track l[0]) { <option [value]="l[0]">{{ l[1] }}</option> }
            </select></label>
            <label>Établissement<input [(ngModel)]="e.school"></label>
            <label>Spécialité<input [(ngModel)]="e.field"></label>
            <label>Année<input type="number" [(ngModel)]="e.graduationYear"></label>
            <button class="btn ghost del" (click)="remove('educations', $index)"><app-icon name="trash" />Supprimer</button>
          </div>
        }
      </div>

      <div class="card stack">
        <div class="row between"><h2>Certifications</h2>
          <button class="btn ghost" (click)="add('certifications')"><app-icon name="plus" />Ajouter</button></div>
        @for (c of p.certifications; track c) {
          <div class="item grid">
            <label>Nom<input [(ngModel)]="c.name"></label>
            <label>Organisme<input [(ngModel)]="c.issuer"></label>
            <label>Année<input type="number" [(ngModel)]="c.obtainedYear"></label>
            <button class="btn ghost del" (click)="remove('certifications', $index)"><app-icon name="trash" />Supprimer</button>
          </div>
        }
      </div>

      <div class="card stack">
        <div class="row between"><h2>Projets</h2>
          <button class="btn ghost" (click)="add('projects')"><app-icon name="plus" />Ajouter</button></div>
        @for (x of p.projects; track x) {
          <div class="item stack">
            <div class="grid">
              <label>Nom<input [(ngModel)]="x.name"></label>
              <label>Lien<input [(ngModel)]="x.url"></label>
            </div>
            <label>Description<textarea [(ngModel)]="x.description"></textarea></label>
            <button class="btn ghost del" (click)="remove('projects', $index)"><app-icon name="trash" />Supprimer</button>
          </div>
        }
      </div>
    </div>`,
  styles: `
    .item{border-top:1px solid var(--line);padding-top:16px} .short{max-width:300px}
    .del{justify-self:start;align-self:end} .x{border:0;background:none;cursor:pointer;display:flex}`
})
export class Profile {
  private api = inject(RecruitmentService);
  private dialog = inject(ConfirmService);
  levels = Object.entries(LEVEL);
  skill = '';
  busy = signal(false);
  message = signal('');
  failed = signal(false);
  form = signal<ProfileData>({ fullName: inject(AuthService).user()?.fullName ?? '', phone: '', location: '',
    headline: '', summary: '', skills: [], experiences: [], educations: [], certifications: [], projects: [] });

  constructor() {
    this.api.profile().subscribe({
      next: p => this.form.set(p),
      error: e => { if (e.status !== 404) this.show('Profil indisponible', true); }
    });
  }

  addSkill() {
    const value = this.skill.trim().toLowerCase();
    if (value && !this.form().skills.includes(value))
      this.form.update(f => ({ ...f, skills: [...f.skills, value] }));
    this.skill = '';
  }

  async removeSkill(s: string) {
    if (!await this.dialog.ask({ title: 'Retirer la compétence', message: s, danger: true })) return;
    this.form.update(f => ({ ...f, skills: f.skills.filter(x => x !== s) }));
  }

  add(key: ListKey) {
    this.form.update(f => ({ ...f, [key]: [...(f[key] as object[]), { ...BLANK[key] }] }) as ProfileData);
  }

  async remove(key: ListKey, index: number) {
    if (!await this.dialog.ask({ title: 'Supprimer cet élément',
      message: 'Il sera retiré après enregistrement du profil.', danger: true })) return;
    this.form.update(f => ({ ...f, [key]: (f[key] as object[]).filter((_, i) => i !== index) }) as ProfileData);
  }

  save() {
    this.busy.set(true);
    const f = this.form();
    const body = { ...f, experiences: f.experiences.map(e => ({ ...e, endDate: e.endDate || null })) };
    this.api.saveProfile(body).subscribe({
      next: p => { this.form.set(p); this.show('Profil enregistré', false); },
      error: e => this.show(e.error?.errors?.join(', ') ?? e.error?.detail ?? 'Vérifiez les champs saisis', true)
    });
  }

  private show(text: string, failed: boolean) {
    this.message.set(text);
    this.failed.set(failed);
    this.busy.set(false);
  }
}
