import { ApplicationConfig } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { routes } from './app.routes';
import { confirmInterceptor } from './core/confirm.interceptor';
import { jwtInterceptor } from './core/security';

export const appConfig: ApplicationConfig = {
  providers: [provideRouter(routes),
    provideHttpClient(withInterceptors([confirmInterceptor, jwtInterceptor]))]
};
