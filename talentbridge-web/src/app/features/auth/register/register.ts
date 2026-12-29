import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  template: `
    <form class="card" #f="ngForm" (ngSubmit)="submit()">
      <img src="logo.webp" alt="TalentBridge AI">
      <h2>Créer votre compte</h2>
      <select name="role" [(ngModel)]="data.role">
        <option value="CANDIDATE">Je cherche un emploi</option>
        <option value="RECRUITER">Je recrute</option>
      </select>
      <input name="fullName" [(ngModel)]="data.fullName" placeholder="Nom complet" required>
      <input type="email" name="email" [(ngModel)]="data.email" placeholder="E-mail" required email>
      <input type="password" name="password" [(ngModel)]="data.password"
             placeholder="Mot de passe (8 caractères minimum)" required minlength="8">
      @if (error()) { <p class="error">{{ error() }}</p> }
      <button class="btn" [disabled]="f.invalid">S’inscrire</button>
      <p class="muted">Déjà inscrit ? <a routerLink="/login"><b>Se connecter</b></a></p>
    </form>`,
  styles: `:host{display:grid;place-items:center;min-height:100vh;background:#fcfbff;padding:20px}
    form{width:100%;max-width:400px;display:grid;gap:14px;text-align:center;border:1px solid var(--line)}
    img{height:100px;margin:auto}`
})
export class Register {
  private auth = inject(AuthService);
  private router = inject(Router);
  data = { role: 'CANDIDATE', fullName: '', email: '', password: '' };
  error = signal('');

  submit() {
    this.auth.register(this.data).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: e => this.error.set(e.error?.detail ?? 'Inscription impossible')
    });
  }
}
