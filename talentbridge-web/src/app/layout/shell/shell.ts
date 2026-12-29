import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { ConfirmService } from '../../core/confirm.service';
import { Icon } from '../../shared/icon/icon';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, Icon],
  template: `
    <aside>
      <a routerLink="/"><img src="logo.webp" alt="TalentBridge AI"></a>
      <nav>
        @for (item of menu(); track item.path) {
          <a [routerLink]="item.path" routerLinkActive="on"><app-icon [name]="item.icon" />{{ item.label }}</a>
        }
      </nav>
      <div class="account">
        <a routerLink="/account" class="who">
          <span class="avatar">{{ initials() }}</span>
          <span><b>{{ auth.user()?.fullName }}</b><small>{{ roleLabel() }}</small></span></a>
        <button (click)="logout()" title="Se déconnecter" aria-label="Se déconnecter"><app-icon name="logout" /></button>
      </div>
    </aside>
    <main><router-outlet /></main>`,
  styles: `
    :host{display:grid;grid-template-columns:250px minmax(0,1fr);min-height:100vh}
    aside{background:#fff;border-right:1px solid var(--line);padding:16px;display:flex;flex-direction:column;gap:20px;position:sticky;top:0;height:100vh;overflow-y:auto}
    img{width:190px;height:90px;object-fit:cover;display:block;margin:auto}
    nav{display:grid;gap:4px}
    nav a{display:flex;gap:12px;align-items:center;padding:11px 14px;border-radius:12px;color:var(--muted);font-weight:600}
    nav a:hover{background:#f3f6ff;color:var(--blue)}
    nav a.on{background:linear-gradient(100deg,#e8f0ff,#f1ecfe);color:#3b4fb8}
    .account{margin-top:auto;display:flex;align-items:center;gap:8px;border-top:1px solid var(--line);padding-top:14px}
    .who{flex:1;display:flex;gap:10px;align-items:center;min-width:0} .who>span:last-child{display:grid} small{color:var(--muted)}
    .avatar{width:38px;height:38px;border-radius:50%;background:linear-gradient(135deg,#46bdb8,#4f7fe8);color:#fff;display:grid;place-items:center;font-weight:700}
    button{border:0;background:none;cursor:pointer;color:var(--muted)}
    main{padding:30px 36px 60px;width:100%;max-width:1280px;margin:auto}
    @media(max-width:850px){
      :host{display:block} aside{position:static;height:auto} nav{display:flex;overflow-x:auto}
      nav a{white-space:nowrap} main{padding:18px}
    }`
})
export class Shell {
  auth = inject(AuthService);
  private dialog = inject(ConfirmService);

  menu = computed(() => {
    if (this.auth.has('CANDIDATE')) return [
      { path: '/dashboard', label: 'Tableau de bord', icon: 'home' },
      { path: '/offers', label: 'Offres d’emploi', icon: 'search' },
      { path: '/applications', label: 'Mes candidatures', icon: 'send' },
      { path: '/cvs', label: 'Mes CV', icon: 'file' },
      { path: '/profile', label: 'Mon profil', icon: 'user' }];
    if (this.auth.has('RECRUITER')) return [
      { path: '/overview', label: 'Tableau de bord', icon: 'home' },
      { path: '/manage-offers', label: 'Mes offres', icon: 'briefcase' },
      { path: '/pipeline', label: 'Candidatures', icon: 'board' },
      { path: '/matching', label: 'Matching IA', icon: 'star' },
      { path: '/assistant', label: 'Assistant IA', icon: 'chat' },
      { path: '/company', label: 'Mon entreprise', icon: 'building' }];
    return [{ path: '/admin', label: 'Administration', icon: 'shield' },
      { path: '/offers', label: 'Offres publiées', icon: 'briefcase' }];
  });
  initials = computed(() => (this.auth.user()?.fullName ?? '').split(' ').map(w => w[0]).slice(0, 2).join(''));
  roleLabel = computed(() => this.auth.has('ADMIN') ? 'Administrateur'
    : this.auth.has('RECRUITER') ? 'Recruteur' : 'Candidat');

  async logout() {
    if (await this.dialog.ask({ title: 'Se déconnecter', message: 'Voulez-vous quitter votre session ?' }))
      this.auth.logout();
  }
}
