import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { errorText } from '../../core/labels';
import { PlatformService } from '../../core/platform.service';

@Component({
  selector: 'app-account',
  imports: [FormsModule],
  template: `
    <div class="stack">
      <div><h1>Mon compte</h1><p class="muted">{{ auth.user()?.email }}</p></div>
      @if (message()) { <p class="muted" role="status">{{ message() }}</p> }
      <div class="grid">
        <div class="card stack"><h2>Coordonnées</h2>
          <label>Nom complet<input [(ngModel)]="me.fullName"></label>
          <label>Téléphone<input [(ngModel)]="me.phone"></label>
          <button class="btn" [disabled]="!me.fullName" (click)="update()">Enregistrer</button></div>
        <div class="card stack"><h2>Mot de passe</h2>
          <label>Actuel<input type="password" [(ngModel)]="secret.currentPassword"></label>
          <label>Nouveau (8 caractères minimum)<input type="password" [(ngModel)]="secret.newPassword"></label>
          <button class="btn" [disabled]="!secret.currentPassword || secret.newPassword.length < 8" (click)="password()">Changer</button></div>
        @if (auth.has('RECRUITER') && auth.user()?.companyId) {
          <div class="card stack"><h2>Ajouter un collègue recruteur</h2>
            <label>Nom complet<input [(ngModel)]="colleague.fullName"></label>
            <label>E-mail<input type="email" [(ngModel)]="colleague.email"></label>
            <label>Mot de passe provisoire<input type="password" [(ngModel)]="colleague.password" autocomplete="new-password"></label>
            <button class="btn" [disabled]="!colleague.fullName || !colleague.email || colleague.password.length < 8"
              (click)="add()">Ajouter</button></div>
        }
      </div>
    </div>`
})
export class Account {
  auth = inject(AuthService);
  private api = inject(PlatformService);
  me = { fullName: this.auth.user()?.fullName ?? '', phone: this.auth.user()?.phone ?? '' };
  secret = { currentPassword: '', newPassword: '' };
  colleague = { fullName: '', email: '', password: '' };
  message = signal('');

  constructor() {
    this.api.me().subscribe(u => this.me = { fullName: u.fullName, phone: u.phone ?? '' });
  }

  update() {
    this.api.updateMe(this.me).subscribe({
      next: user => {
        this.auth.save({ token: this.auth.session()!.token, user });
        this.message.set('Compte mis à jour');
      },
      error: e => this.message.set(errorText(e))
    });
  }
  password() {
    this.api.password(this.secret).subscribe({
      next: () => { this.secret = { currentPassword: '', newPassword: '' }; this.message.set('Mot de passe modifié'); },
      error: e => this.message.set(errorText(e))
    });
  }
  add() {
    this.api.colleague(this.colleague).subscribe({
      next: () => { this.colleague = { fullName: '', email: '', password: '' }; this.message.set('Recruteur ajouté'); },
      error: e => this.message.set(errorText(e))
    });
  }
}
