import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  template: `
    <form class="card" #f="ngForm" (ngSubmit)="submit()">
      <img src="logo.webp" alt="TalentBridge AI">
      <h2>Bon retour parmi nous</h2>
      <label>E-mail<input type="email" name="email" [(ngModel)]="email" required email></label>
      <label>Mot de passe<input type="password" name="password" [(ngModel)]="password" required></label>
      @if (error()) { <p class="error">{{ error() }}</p> }
      <button class="btn" [disabled]="f.invalid || busy()">Se connecter</button>
      <p class="muted">Nouveau ici ? <a routerLink="/register"><b>Créer un compte</b></a></p>
    </form>`,
  styles: `:host{display:grid;place-items:center;min-height:100vh;background:#fcfbff;padding:20px}
    form{width:100%;max-width:400px;display:grid;gap:14px;text-align:center;border:1px solid var(--line)}
    label{text-align:left;font-weight:500} img{height:120px;margin:auto}`
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);
  email = '';
  password = '';
  busy = signal(false);
  error = signal('');

  submit() {
    this.busy.set(true);
    this.auth.login(this.email, this.password).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: e => { this.error.set(e.error?.detail ?? 'Serveur indisponible'); this.busy.set(false); }
    });
  }
}
