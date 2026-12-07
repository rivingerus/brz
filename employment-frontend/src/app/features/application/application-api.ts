import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Application, ApplicationRequest, ApplicationStatus } from './application';

@Injectable({ providedIn: 'root' })
export class ApplicationApi {
    private readonly http = inject(HttpClient);
    private readonly url = '/api/applications';

    findAll(): Observable<Application[]> {
        return this.http.get<Application[]>(this.url);
    }

    findById(id: number): Observable<Application> {
        return this.http.get<Application>(`${this.url}/${id}`);
    }

    create(request: ApplicationRequest): Observable<Application> {
        return this.http.post<Application>(this.url, request);
    }

    // Assumes PATCH /api/applications/{id}/status with { status }.
    updateStatus(id: number, status: ApplicationStatus): Observable<Application | null> {
        return this.http.patch<Application | null>(`${this.url}/${id}/status`, { status });
    }
}
