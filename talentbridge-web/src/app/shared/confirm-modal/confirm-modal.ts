import { Component, inject } from '@angular/core';
import { ConfirmService } from '../../core/confirm.service';

@Component({
  selector: 'app-confirm-modal',
  host: { '(document:keydown.escape)': 'dialog.current() && dialog.answer(false)' },
  template: `
    @if (dialog.current(); as c) {
      <div class="overlay" (click)="dialog.answer(false)">
        <div class="card box" role="dialog" aria-modal="true" (click)="$event.stopPropagation()">
          <h2>{{ c.title }}</h2>
          <p class="muted">{{ c.message }}</p>
          <div class="actions">
            <button class="btn ghost" (click)="dialog.answer(false)">Annuler</button>
            <button class="btn" [class.danger]="c.danger" (click)="dialog.answer(true)">Confirmer</button>
          </div>
        </div>
      </div>
    }`,
  styles: `
    .overlay{position:fixed;inset:0;z-index:20;background:rgba(22,33,63,.35);backdrop-filter:blur(3px);display:grid;place-items:center;padding:20px}
    .box{width:min(420px,100%);display:grid;gap:12px}
    .actions{display:flex;justify-content:flex-end;gap:10px;margin-top:8px}`
})
export class ConfirmModal { dialog = inject(ConfirmService); }
