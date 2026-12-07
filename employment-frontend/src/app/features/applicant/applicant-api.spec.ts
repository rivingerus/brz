import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { describe, beforeEach, afterEach, it, expect } from 'vitest';
import { ApplicantApi } from './applicant-api';
import { Applicant } from './applicant';
describe('ApplicantApi', () => {
    let api: ApplicantApi;
    let http: HttpTestingController;
    beforeEach(() => {
        // Test-Provider ersetzt die echte Netzwerkkommunikation.
        TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
        api = TestBed.inject(ApplicantApi);
        http = TestBed.inject(HttpTestingController);
    });
    afterEach(() => http.verify());
    it('loads applicants', () => {
        const data = [{ id: 1, name: 'Anna', email: 'anna@example.com' }];
        let result: Applicant[] | undefined;
        api.findAll().subscribe(items => result = items);
        const req = http.expectOne('/api/applicants');
        expect(req.request.method).toBe('GET');
        req.flush(data);
        expect(result).toEqual(data);
    });
    it('creates applicant', () => {
        const data = { name: 'Anna', email: 'anna@example.com' };
        api.create(data).subscribe(result => expect(result.id).toBe(1));
        const req = http.expectOne('/api/applicants');
        expect(req.request.method).toBe('POST');
        expect(req.request.body).toEqual(data);
        req.flush({ id: 1, ...data }, { status: 201, statusText: 'Created' });
    });
    it('propagates deletion conflict', () => {
        let status: number | undefined;
        api.delete(1).subscribe({ error: error => status = error.status });
        const req = http.expectOne('/api/applicants/1');
        expect(req.request.method).toBe('DELETE');
        req.flush({ detail: 'Conflict' }, { status: 409, statusText: 'Conflict' });
        expect(status).toBe(409);
    });
});
