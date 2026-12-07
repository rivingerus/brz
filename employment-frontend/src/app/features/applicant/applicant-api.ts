import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
    Applicant,
    ApplicantRequest
} from './applicant';

@Injectable({
    providedIn: 'root'
})
export class ApplicantApi {

    private readonly http = inject(HttpClient);

    private readonly url = '/api/applicants';

    findAll(search?: string): Observable<Applicant[]> {

        let params = new HttpParams();

        if (search) {
            params = params.set('search', search);
        }

        return this.http.get<Applicant[]>(
            this.url,
            { params }
        );
    }

    findById(id: number): Observable<Applicant> {

        return this.http.get<Applicant>(
            `${this.url}/${id}`
        );
    }

    create(request: ApplicantRequest): Observable<Applicant> {

        return this.http.post<Applicant>(
            this.url,
            request
        );
    }

    update(
        id: number,
        request: ApplicantRequest
    ): Observable<Applicant> {

        return this.http.put<Applicant>(
            `${this.url}/${id}`,
            request
        );
    }

    delete(id: number): Observable<void> {

        return this.http.delete<void>(
            `${this.url}/${id}`
        );
    }
}