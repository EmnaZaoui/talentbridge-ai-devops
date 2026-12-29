import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Application, Cv, Page, Profile } from './models';

@Injectable({ providedIn: 'root' })
export class RecruitmentService {
  private http = inject(HttpClient);
  private url = '/api/recruitment';

  profile() { return this.http.get<Profile>(`${this.url}/profile`); }
  saveProfile(p: Profile) { return this.http.put<Profile>(`${this.url}/profile`, p); }
  cvs() { return this.http.get<Cv[]>(`${this.url}/cvs`); }
  upload(file: File) {
    const data = new FormData();
    data.append('file', file);
    return this.http.post<Cv>(`${this.url}/cvs`, data);
  }
  download(id: number) { return this.http.get(`${this.url}/cvs/${id}/file`, { responseType: 'blob' }); }
  deleteCv(id: number) { return this.http.delete<void>(`${this.url}/cvs/${id}`); }
  apply(offerId: number, cvId: number, coverLetter: string) {
    return this.http.post<Application>(`${this.url}/applications`, { offerId, cvId, coverLetter });
  }
  applications() { return this.http.get<Page<Application>>(`${this.url}/applications/me?size=50`); }
}
