import { Component, ElementRef, effect, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { errorText } from '../../../core/labels';
import { RecruiterApplication } from '../../../core/models';
import { PlatformService } from '../../../core/platform.service';
import { RecruiterService } from '../../../core/recruiter.service';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-assistant',
  imports: [FormsModule, Icon],
  template: `
    <div class="stack">
      <h1>Assistant de recrutement</h1>
      <div class="row">
        @for (t of tabs; track t[0]) {
          <button class="btn" [class.ghost]="tab() !== t[0]" (click)="select(t[0])">{{ t[1] }}</button>
        }
      </div>

      @if (tab() === 'chat') {
        <div class="card chat">
          <div class="row between"><p class="muted">Réponses basées sur les données de votre entreprise.</p>
            <button class="btn ghost" (click)="reset()">Nouvelle conversation</button></div>
          <div class="thread">
            @for (m of platform.messages(); track $index) { <div class="bubble" [class.mine]="m.mine">{{ m.text }}</div> }
            @empty {
              <div class="row">@for (s of suggestions; track s) { <button class="btn ghost" (click)="send(s)">{{ s }}</button> }</div>
            }
            @if (busy()) { <div class="bubble muted">L’assistant réfléchit…</div> }
            <div #end></div>
          </div>
          <form class="composer" (ngSubmit)="send(question)">
            <input name="q" [(ngModel)]="question" placeholder="Posez votre question" maxlength="2000" autocomplete="off">
            <button class="btn" [disabled]="busy() || !question.trim()"><app-icon name="send" />Envoyer</button>
          </form>
        </div>
      }

      @if (tab() === 'offer') {
        <div class="card stack">
          <div class="grid">
            <label>Poste<input [(ngModel)]="job.title"></label>
            <label>Compétences (virgules)<input [(ngModel)]="job.skills"></label>
            <label>Expérience (années)<input type="number" min="0" [(ngModel)]="job.experienceYears"></label>
            <label>Lieu<input [(ngModel)]="job.location"></label>
          </div>
          <label>Précisions<textarea [(ngModel)]="job.notes" maxlength="500"></textarea></label>
          <button class="btn" [disabled]="busy() || !job.title || !job.skills" (click)="generateOffer()">
            {{ busy() ? 'Rédaction…' : 'Générer la description' }}</button>
        </div>
      }

      @if (tab() === 'questions') {
        <div class="card row">
          <select class="pick" [(ngModel)]="applicationId">
            <option [ngValue]="null">Choisir une candidature</option>
            @for (a of apps(); track a.id) { <option [ngValue]="a.id">{{ a.candidateName }} · {{ a.offerTitle }}</option> }
          </select>
          <button class="btn" [disabled]="busy() || !applicationId" (click)="generateQuestions()">
            {{ busy() ? 'Préparation…' : 'Générer les questions' }}</button>
          <p class="muted">La candidature doit avoir été analysée dans Matching IA.</p>
        </div>
      }

      @if (tab() !== 'chat' && result()) {
        <div class="card stack">
          <button class="btn ghost copy" (click)="copy()"><app-icon name="copy" />{{ copied() ? 'Copié' : 'Copier' }}</button>
          <p class="text">{{ result() }}</p>
        </div>
      }
      @if (error()) { <p class="error">{{ error() }}</p> }
    </div>`,
  styles: `
    .chat{display:grid;gap:14px}
    .thread{height:52vh;overflow-y:auto;display:flex;flex-direction:column;gap:12px;padding:8px}
    .bubble{max-width:75%;align-self:flex-start;background:#f3f6ff;border-radius:16px 16px 16px 4px;padding:12px 16px;white-space:pre-wrap}
    .bubble.mine{align-self:flex-end;background:linear-gradient(100deg,#4f7fe8,#8b6cf0);color:#fff;border-radius:16px 16px 4px 16px}
    .composer{display:flex;gap:10px} .pick{max-width:380px} .copy{justify-self:end} .text{white-space:pre-wrap}`
})
export class Assistant {
  platform = inject(PlatformService);
  private recruiter = inject(RecruiterService);
  private end = viewChild<ElementRef<HTMLElement>>('end');
  tabs: [string, string][] = [['chat', 'Discussion'], ['offer', 'Rédiger une offre'], ['questions', 'Questions d’entretien']];
  suggestions = ['Quelles sont mes offres ?', 'Donne-moi les statistiques de recrutement'];
  tab = signal('chat');
  apps = signal<RecruiterApplication[]>([]);
  applicationId: number | null = null;
  job = { title: '', skills: '', experienceYears: 0, location: '', notes: '' };
  question = '';
  busy = signal(false);
  result = signal('');
  copied = signal(false);
  error = signal('');

  constructor() {
    this.platform.openChat();
    this.recruiter.applications().subscribe({ next: a => this.apps.set(a), error: () => {} });
    effect(() => {
      this.platform.messages();
      this.busy();
      setTimeout(() => this.end()?.nativeElement.scrollIntoView({ block: 'nearest' }));
    });
  }

  select(tab: string) {
    this.tab.set(tab);
    this.result.set('');
    this.error.set('');
  }

  send(text: string) {
    if (!text.trim() || this.busy()) return;
    const conversation = this.platform.conversationId;
    this.platform.messages.update(m => [...m, { mine: true, text }]);
    this.question = '';
    this.busy.set(true);
    this.error.set('');
    this.platform.chat(text).subscribe({
      next: r => {
        this.busy.set(false);
        if (conversation === this.platform.conversationId)
          this.platform.messages.update(m => [...m, { mine: false, text: r.answer }]);
      },
      error: e => { this.busy.set(false); this.error.set(errorText(e)); }
    });
  }

  reset() {
    this.platform.resetChat().subscribe({
      next: () => this.platform.clearChat(), error: e => this.error.set(errorText(e))
    });
  }

  generateOffer() {
    const skills = this.job.skills.split(',').map(s => s.trim()).filter(Boolean);
    this.generate(this.platform.jobDescription({ ...this.job, skills }));
  }
  generateQuestions() { this.generate(this.platform.questions(this.applicationId!)); }

  copy() { navigator.clipboard.writeText(this.result()).then(() => this.copied.set(true)); }

  private generate(request: ReturnType<PlatformService['questions']>) {
    const tab = this.tab();
    this.busy.set(true);
    this.result.set('');
    this.error.set('');
    this.copied.set(false);
    request.subscribe({
      next: r => { this.busy.set(false); if (this.tab() === tab) this.result.set(r.text); },
      error: e => { this.busy.set(false); this.error.set(errorText(e)); }
    });
  }
}
