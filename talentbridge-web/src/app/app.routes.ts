import { inject } from '@angular/core';
import { CanActivateFn, Router, Routes } from '@angular/router';
import { AuthService } from './core/auth.service';
import { authGuard, guestGuard, roleGuard } from './core/security';
import { Account } from './features/account/account';
import { Admin } from './features/admin/admin';
import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';
import { Applications } from './features/candidate/applications/applications';
import { Cvs } from './features/candidate/cvs/cvs';
import { Dashboard } from './features/candidate/dashboard/dashboard';
import { Profile } from './features/candidate/profile/profile';
import { Offers } from './features/offers/offers';
import { Assistant } from './features/recruiter/assistant/assistant';
import { Company } from './features/recruiter/company/company';
import { ManageOffers } from './features/recruiter/manage-offers/manage-offers';
import { Matching } from './features/recruiter/matching/matching';
import { Overview } from './features/recruiter/overview/overview';
import { Pipeline } from './features/recruiter/pipeline/pipeline';
import { Shell } from './layout/shell/shell';

const candidate = [roleGuard('CANDIDATE')];
const hasCompany: CanActivateFn = () =>
  inject(AuthService).user()?.companyId ? true : inject(Router).parseUrl('/company');
const recruiter = [roleGuard('RECRUITER'), hasCompany];

export const routes: Routes = [
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'register', component: Register, canActivate: [guestGuard] },
  { path: '', component: Shell, canActivate: [authGuard], children: [
      { path: 'offers', component: Offers },
      { path: 'dashboard', component: Dashboard, canActivate: candidate },
      { path: 'profile', component: Profile, canActivate: candidate },
      { path: 'cvs', component: Cvs, canActivate: candidate },
      { path: 'applications', component: Applications, canActivate: candidate },
      { path: 'company', component: Company, canActivate: [roleGuard('RECRUITER')] },
      { path: 'overview', component: Overview, canActivate: recruiter },
      { path: 'manage-offers', component: ManageOffers, canActivate: recruiter },
      { path: 'pipeline', component: Pipeline, canActivate: recruiter },
      { path: 'matching', component: Matching, canActivate: recruiter },
      { path: 'assistant', component: Assistant, canActivate: recruiter },
      { path: 'admin', component: Admin, canActivate: [roleGuard('ADMIN')] },
      { path: 'account', component: Account },
      { path: '', pathMatch: 'full', redirectTo: () => {
          const auth = inject(AuthService);
          return auth.has('CANDIDATE') ? '/dashboard' : auth.has('RECRUITER') ? '/overview' : '/admin';
        } }
    ]},
  { path: '**', redirectTo: '' }
];
