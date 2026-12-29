import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { AuthResponse, Role } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  readonly session = signal<AuthResponse | null>(JSON.parse(localStorage.getItem('tb') ?? 'null'));
  readonly user = computed(() => this.session()?.user ?? null);

  has(role: Role) { return this.user()?.roles.includes(role) ?? false; }

  login(email: string, password: string) {
    return this.http.post<AuthResponse>('/api/auth/login', { email, password }).pipe(tap(r => this.save(r)));
  }
  register(data: object) {
    return this.http.post<AuthResponse>('/api/auth/register', data).pipe(tap(r => this.save(r)));
  }
  save(session: AuthResponse) {
    localStorage.setItem('tb', JSON.stringify(session));
    this.session.set(session);
  }
  logout() {
    localStorage.removeItem('tb');
    this.session.set(null);
    this.router.navigateByUrl('/login');
  }
}
