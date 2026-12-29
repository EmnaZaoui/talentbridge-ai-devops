import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Cv } from '../../../core/models';
import { RecruitmentService } from '../../../core/recruitment.service';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-cvs',
  imports: [DatePipe, DecimalPipe, Icon],
  template: `
    <div class="stack">
      <div><h1>Mes CV</h1><p class="muted">Formats PDF ou DOCX, 5 Mo maximum.</p></div>
      <label class="card drop">
        <app-icon name="upload" /><span>Choisir un fichier à téléverser</span>
        <input type="file" accept=".pdf,.docx" (change)="upload($event)" hidden>
      </label>
      @if (error()) { <p class="error">{{ error() }}</p> }
      @for (cv of cvs(); track cv.id) {
        <div class="card row between">
          <div class="row"><app-icon name="file" />
            <div><h3>{{ cv.fileName }}</h3>
              <p class="muted">{{ cv.size / 1024 | number:'1.0-0' }} Ko · {{ cv.uploadedAt | date:'dd/MM/yyyy' }}</p></div>
          </div>
          <div class="row">
            <button class="btn ghost" (click)="download(cv)"><app-icon name="download" />Télécharger</button>
            <button class="btn ghost" (click)="remove(cv)" aria-label="Supprimer"><app-icon name="trash" /></button>
          </div>
        </div>
      } @empty { <p class="muted">Aucun CV pour le moment.</p> }
    </div>`,
  styles: `.drop{display:flex;justify-content:center;gap:12px;padding:40px;border:2px dashed var(--mauve);cursor:pointer}`
})
export class Cvs {
  private api = inject(RecruitmentService);
  cvs = signal<Cv[]>([]);
  error = signal('');

  constructor() { this.load(); }

  load() {
    this.api.cvs().subscribe({ next: c => this.cvs.set(c), error: () => this.error.set('CV indisponibles') });
  }
  upload(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';
    if (!file) return;
    if (file.size > 5 * 1024 * 1024) { this.error.set('Fichier supérieur à 5 Mo'); return; }
    this.error.set('');
    this.api.upload(file).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.detail ?? 'Envoi impossible')
    });
  }
  download(cv: Cv) {
    this.api.download(cv.id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = cv.fileName;
      link.click();
      URL.revokeObjectURL(url);
    });
  }
  remove(cv: Cv) {
    this.api.deleteCv(cv.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.detail ?? 'Suppression impossible')
    });
  }
}
