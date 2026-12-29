import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ConfirmModal } from './shared/confirm-modal/confirm-modal';

@Component({ selector: 'app-root', imports: [RouterOutlet, ConfirmModal],
  template: '<router-outlet /><app-confirm-modal />' })
export class App {}
