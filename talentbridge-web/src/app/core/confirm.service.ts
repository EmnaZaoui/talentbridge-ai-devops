import { Injectable, signal } from '@angular/core';

export interface ConfirmOptions { title: string; message: string; danger?: boolean; }

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly current = signal<ConfirmOptions | null>(null);
  private resolve?: (ok: boolean) => void;

  ask(options: ConfirmOptions): Promise<boolean> {
    this.resolve?.(false);
    this.current.set(options);
    return new Promise(resolve => this.resolve = resolve);
  }
  answer(ok: boolean) {
    this.current.set(null);
    this.resolve?.(ok);
    this.resolve = undefined;
  }
}
