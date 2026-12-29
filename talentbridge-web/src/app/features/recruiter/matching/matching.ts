import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { errorText } from '../../../core/labels';
import { ManagedOffer, Match, Similar, Weights } from '../../../core/models';
import { RecruiterService } from '../../../core/recruiter.service';
import { Icon } from '../../../shared/icon/icon';

@Component({
  selector: 'app-matching',
  imports: [FormsModule, Icon],
  template: `
    <div class="stack">
      <div><h1>Matching intelligent</h1><p class="muted">Scores calculés selon vos critères. La décision vous appartient.</p></div>
      <div class="card row">
        <select class="filter" [ngModel]="offerId()" (ngModelChange)="select($event)">
          <option [ngValue]="null">Choisir une offre</option>
          @for (o of offers(); track o.id) { <option [ngValue]="o.id">{{ o.title }}</option> }
        </select>
        <button class="btn" [disabled]="!offerId() || busy()" (click)="analyze()">
          <app-icon name="star" />{{ busy() ? 'Analyse en cours…' : 'Lancer l’analyse' }}</button>
        <button class="btn ghost" [disabled]="!offerId()" (click)="pool()">Vivier de profils proches</button>
        <button class="btn ghost" [disabled]="chosen().length < 2" (click)="compare()">Comparer ({{ chosen().length }})</button>
      </div>
      @if (message()) { <p class="error">{{ message() }}</p> }

      @if (similar().length) {
        <div class="card stack"><h2>Profils proches</h2>
          @for (s of similar(); track s.applicationId) {
            <div class="row between"><span>{{ s.candidateName }}</span>
              <span class="pill">Proximité {{ (s.similarity * 100).toFixed(0) }} %</span></div>
          }
        </div>
      }
      @if (compared().length) {
        <div class="card table"><table>
          <tr><th>Critère</th>@for (m of compared(); track m.applicationId) { <th>{{ m.candidateName }}</th> }</tr>
          <tr><td>Score global</td>@for (m of compared(); track m.applicationId) { <td><b>{{ m.totalScore }}</b></td> }</tr>
          @for (c of criteria; track c.key) {
            <tr><td>{{ c.label }}</td>@for (m of compared(); track m.applicationId) { <td>{{ m.breakdown[c.key] }}</td> }</tr>
          }
          <tr><td>Expérience (ans)</td>@for (m of compared(); track m.applicationId) { <td>{{ m.experienceYears }}</td> }</tr>
        </table></div>
      }

      @for (m of ranking(); track m.applicationId) {
        <div class="card result">
          <div class="ring" [style.background]="ring(m.totalScore)"><span>{{ m.totalScore }}</span></div>
          <div class="stack">
            <div class="row between"><h3>{{ $index + 1 }}. {{ m.candidateName }}</h3>
              <label class="check"><input type="checkbox" [checked]="chosen().includes(m.applicationId)"
                (change)="toggle(m.applicationId)">Comparer</label></div>
            <p class="muted">{{ m.explanation }}</p>
            <div class="row">
              @for (s of m.matched; track s.skill) { <span class="pill ok" [title]="s.evidence">{{ s.skill }}</span> }
              @for (s of m.missingRequired; track s) { <span class="pill ko">Manque : {{ s }}</span> }
              @for (s of m.missingPreferred; track s) { <span class="pill">Souhaitée : {{ s }}</span> }
            </div>
            @for (c of criteria; track c.key) {
              <div class="bar" [style.--c]="c.color"><small>{{ c.label }}</small>
                <div><i [style.width.%]="m.breakdown[c.key]"></i></div><small>{{ m.breakdown[c.key] }}</small></div>
            }
          </div>
        </div>
      } @empty { @if (offerId()) { <p class="muted">Aucun résultat : lancez l’analyse.</p> } }
    </div>`,
  styles: `
    .filter{max-width:320px}
    .result{display:grid;grid-template-columns:auto 1fr;gap:24px;align-items:start}
    .ring{width:110px;height:110px;border-radius:50%;display:grid;place-items:center}
    .ring span{width:86px;height:86px;border-radius:50%;background:#fff;display:grid;place-items:center;font-size:1.5rem;font-weight:700}
    .bar{display:grid;grid-template-columns:140px 1fr 40px;gap:10px;align-items:center}
    .bar div{height:7px;background:#f0f2f8;border-radius:9px} .bar i{display:block;height:100%;border-radius:9px;background:var(--c)}
    .check{display:flex;align-items:center;gap:6px} .check input{width:auto}
    .table{overflow-x:auto} table{width:100%;border-collapse:collapse} td,th{padding:10px;border-bottom:1px solid var(--line);text-align:left}
    th{background:#eef3ff}
    @media(max-width:650px){.result{grid-template-columns:1fr}}`
})
export class Matching {
  private api = inject(RecruiterService);
  criteria: { key: keyof Weights; label: string; color: string }[] = [
    { key: 'requiredSkills', label: 'Requises', color: '#4f7fe8' },
    { key: 'preferredSkills', label: 'Appréciées', color: '#8b6cf0' },
    { key: 'experience', label: 'Expérience', color: '#46bdb8' },
    { key: 'education', label: 'Formation', color: '#f2a945' },
    { key: 'semantic', label: 'Sémantique', color: '#ee7fc0' }];
  offers = signal<ManagedOffer[]>([]);
  offerId = signal<number | null>(null);
  ranking = signal<Match[]>([]);
  compared = signal<Match[]>([]);
  similar = signal<Similar[]>([]);
  chosen = signal<number[]>([]);
  busy = signal(false);
  message = signal('');

  constructor() { this.api.offers().subscribe(p => this.offers.set(p.content)); }

  select(id: number | null) {
    this.offerId.set(id);
    this.ranking.set([]);
    this.compared.set([]);
    this.similar.set([]);
    this.chosen.set([]);
    this.message.set('');
    if (id) this.api.ranking(id).subscribe({
      next: r => { if (this.offerId() === id) this.ranking.set(r); },
      error: e => this.message.set(errorText(e))
    });
  }
  analyze() {
    const id = this.offerId()!;
    this.busy.set(true);
    this.api.analyze(id).subscribe({
      next: r => {
        this.busy.set(false);
        if (this.offerId() !== id) return;
        this.ranking.set(r.ranking);
        this.message.set(r.failures.join(', '));
      },
      error: e => { this.busy.set(false); this.message.set(errorText(e)); }
    });
  }
  pool() {
    this.api.talentPool(this.offerId()!).subscribe({
      next: s => { this.similar.set(s); this.message.set(s.length ? '' : 'Aucun CV analysé pour le moment.'); },
      error: e => this.message.set(errorText(e))
    });
  }
  toggle(id: number) {
    this.chosen.update(list => list.includes(id) ? list.filter(x => x !== id) : [...list, id]);
    this.compared.set([]);
  }
  compare() {
    this.api.compare(this.chosen()).subscribe({
      next: r => this.compared.set(r), error: e => this.message.set(errorText(e))
    });
  }
  ring(score: number) {
    const color = score >= 70 ? '#2fb785' : score >= 45 ? '#f2a945' : '#ee7fc0';
    return `conic-gradient(${color} ${score}%, #eef0f6 0)`;
  }
}
