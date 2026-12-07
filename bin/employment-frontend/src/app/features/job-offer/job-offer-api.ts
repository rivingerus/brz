import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
    JobOffer, JobOfferRequest
} from './job-offer';

@Injectable({providedIn: 'root'})
export class JobOfferApi {

    private readonly http = inject(HttpClient);
    private readonly url = '/api/job-offers';

    findAll(search?: string, active?: boolean): 
	Observable<JobOffer[]> {

        let params = new HttpParams();

        if (search) {
            params = params.set('search', search);
        }
		// Auch false ist ein gültiger Filter.
        if (active !== undefined) {
			params = params.set('active', active);
		}

        return this.http.get<JobOffer[]>(
            this.url, { params }
        );
    }

    findById(id: number): Observable<JobOffer> {

        return this.http.get<JobOffer>(
            `${this.url}/${id}`
        );
    }

    create(request: JobOfferRequest): Observable<JobOffer> {
        return this.http.post<JobOffer>(
            this.url,
            request
        );
    }

	deactivate(id: number): Observable<JobOffer> {
	    return this.http.patch<JobOffer>(`${this.url}/${id}/deactivate`, null);
	}


}