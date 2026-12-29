import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { EMPTY, expand, reduce } from 'rxjs';
import { ManagedOffer, Match, Page, Profile, RecruiterApplication, Similar, Weights } from './models';

@Injectable({ providedIn: 'root' })
export class RecruiterService {
  private http = inject(HttpClient);
  private offersUrl = '/api/jobs/offers';
  private appsUrl = '/api/recruitment/company/applications';
  private aiUrl = '/api/ai/matching';

  offers() { return this.http.get<Page<ManagedOffer>>(`${this.offersUrl}/mine?size=50`); }
  saveOffer(id: number | null, body: object) {
    return id ? this.http.put<ManagedOffer>(`${this.offersUrl}/${id}`, body)
      : this.http.post<ManagedOffer>(this.offersUrl, body);
  }
  criteria(id: number, w: Weights) { return this.http.put(`${this.offersUrl}/${id}/criteria`, w); }
  publish(id: number) { return this.http.patch(`${this.offersUrl}/${id}/publish`, {}); }
  archive(id: number) { return this.http.patch(`${this.offersUrl}/${id}/archive`, {}); }
  restore(id: number) { return this.http.patch(`${this.offersUrl}/${id}/restore`, {}); }
  deleteOffer(id: number) { return this.http.delete(`${this.offersUrl}/${id}`); }

  applications(offerId?: number | null) {
    const load = (page: number) => {
      let params = new HttpParams().set('page', page).set('size', 50);
      if (offerId) params = params.set('offerId', offerId);
      return this.http.get<Page<RecruiterApplication>>(this.appsUrl, { params });
    };
    return load(0).pipe(
      expand(p => p.page + 1 < p.totalPages ? load(p.page + 1) : EMPTY),
      reduce((all, p) => all.concat(p.content), [] as RecruiterApplication[]));
  }
  status(id: number, status: string, note: string) {
    return this.http.patch<RecruiterApplication>(`${this.appsUrl}/${id}/status`, { status, note });
  }
  comment(id: number, content: string) {
    return this.http.post<RecruiterApplication>(`${this.appsUrl}/${id}/comments`, { content });
  }
  schedule(id: number, body: object) {
    return this.http.post<RecruiterApplication>(`${this.appsUrl}/${id}/interviews`, body);
  }
  interview(id: number, interviewId: number, status: string, notes: string) {
    return this.http.patch<RecruiterApplication>(`${this.appsUrl}/${id}/interviews/${interviewId}`, { status, notes });
  }
  candidate(id: number) { return this.http.get<Profile>(`${this.appsUrl}/${id}/candidate`); }
  cv(id: number) { return this.http.get(`${this.appsUrl}/${id}/cv`, { responseType: 'blob' }); }

  analyze(offerId: number) {
    return this.http.post<{ ranking: Match[]; failures: string[] }>(`${this.aiUrl}/offers/${offerId}/analyze`, {});
  }
  ranking(offerId: number) { return this.http.get<Match[]>(`${this.aiUrl}/offers/${offerId}/ranking`); }
  match(applicationId: number) { return this.http.get<Match>(`${this.aiUrl}/applications/${applicationId}`); }
  compare(ids: number[]) { return this.http.get<Match[]>(`${this.aiUrl}/compare?applicationIds=${ids.join(',')}`); }
  talentPool(offerId: number) { return this.http.get<Similar[]>(`${this.aiUrl}/offers/${offerId}/talent-pool`); }
}
