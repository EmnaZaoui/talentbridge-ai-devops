import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { AuthService } from './auth.service';
import { User } from './models';

export interface ChatMessage { mine: boolean; text: string; }

@Injectable({ providedIn: 'root' })
export class PlatformService {
  private http = inject(HttpClient);
  private auth = inject(AuthService);

  // la discussion survit à la navigation, mais jamais au changement de compte
  private owner: number | undefined;
  conversationId = crypto.randomUUID();
  readonly messages = signal<ChatMessage[]>([]);

  openChat() {
    if (this.owner !== this.auth.user()?.id) {
      this.owner = this.auth.user()?.id;
      this.clearChat();
    }
  }
  clearChat() {
    this.conversationId = crypto.randomUUID();
    this.messages.set([]);
  }
  chat(message: string) {
    return this.http.post<{ answer: string }>('/api/ai/chat', { message, conversationId: this.conversationId });
  }
  resetChat() { return this.http.delete(`/api/ai/chat/${this.conversationId}`); }
  jobDescription(body: object) { return this.http.post<{ text: string }>('/api/ai/generate/job-description', body); }
  questions(applicationId: number) {
    return this.http.post<{ text: string }>(`/api/ai/generate/interview-questions/${applicationId}`, {});
  }

  users() { return this.http.get<User[]>('/api/users'); }
  setEnabled(id: number, value: boolean) { return this.http.patch<User>(`/api/users/${id}/enabled?value=${value}`, {}); }
  companies() { return this.http.get<{ id: number; name: string; location: string }[]>('/api/jobs/companies'); }

  me() { return this.http.get<User>('/api/users/me'); }
  updateMe(body: object) { return this.http.put<User>('/api/users/me', body); }
  password(body: object) { return this.http.put('/api/users/me/password', body); }
  colleague(body: object) { return this.http.post<User>('/api/users/colleagues', body); }
}
