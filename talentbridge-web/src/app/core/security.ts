import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { Role } from './models';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const isPublic = req.url.startsWith('/api/auth/');
  const token = auth.session()?.token;
  if (token && !isPublic) req = req.clone({ setHeaders: { Authorization: `Bearer ${token}` } });
  return next(req).pipe(catchError(err => {
    if (err.status === 401 && !isPublic) auth.logout();
    return throwError(() => err);
  }));
};

export const authGuard: CanActivateFn = () =>
  inject(AuthService).session() ? true : inject(Router).parseUrl('/login');

export const guestGuard: CanActivateFn = () =>
  inject(AuthService).session() ? inject(Router).parseUrl('/') : true;

export const roleGuard = (role: Role): CanActivateFn => () =>
  inject(AuthService).has(role) ? true : inject(Router).parseUrl('/offers');
