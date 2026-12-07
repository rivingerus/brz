import { describe, beforeEach, afterEach, it, expect } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationPage } from './application-page';
import { Application } from '../application';

describe('ApplicationPage', () => {
    let fixture: ComponentFixture<ApplicationPage>;
    let component: ApplicationPage;
    let http: HttpTestingController;
    const application: Application = {
        id: 1, applicantId: 2, jobOfferId: 3,
        status: 'SUBMITTED', createdAt: '2026-01-01'
    };

    beforeEach(async () => {
        await TestBed.configureTestingModule({
            imports: [ApplicationPage],
            providers: [provideHttpClient(), provideHttpClientTesting()]
        }).compileComponents();
        http = TestBed.inject(HttpTestingController);
        fixture = TestBed.createComponent(ApplicationPage);
        component = fixture.componentInstance;
        http.expectOne('/api/applications').flush([application]);
        http.expectOne('/api/applicants').flush([{ id: 2, name: 'Test Applicant', email: 'test@example.com' }, { id: 5, name: 'Second Applicant', email: 'second@example.com' }]);
        http.expectOne('/api/job-offers').flush([{ id: 3, title: 'Developer', company: 'Test Company', active: true }]);
        fixture.detectChanges();
    });

    afterEach(() => http.verify());

    it('loads applications and related data', () => {
        expect(component.applicationStore.totalCount()).toBe(1);
        expect(fixture.nativeElement.textContent).toContain('Test Applicant');
    });

    it('rejects an incomplete form', () => {
        component.save();
        expect(component.form.invalid).toBe(true);
        http.expectNone(request => request.method === 'POST');
    });

    it('creates an application and resets the form', () => {
        component.form.setValue({ applicantId: 5, jobOfferId: 3 });
        component.save();
        const request = http.expectOne('/api/applications');
        expect(request.request.method).toBe('POST');
        expect(request.request.body).toEqual({ applicantId: 5, jobOfferId: 3 });
        request.flush({ ...application, id: 4, applicantId: 5 }, { status: 201, statusText: 'Created' });
        expect(component.applicationStore.totalCount()).toBe(2);
        expect(component.form.invalid).toBe(true);
    });

    it('updates status after a 204 response', () => {
        component.updateStatus(1, 'IN_REVIEW');
        const request = http.expectOne('/api/applications/1/status');
        expect(request.request.method).toBe('PATCH');
        expect(request.request.body).toEqual({ status: 'IN_REVIEW' });
        // PATCH liefert 204 ohne Body; der Store lädt den Datensatz erneut.
        request.flush(null, { status: 204, statusText: 'No Content' });
        const get = http.expectOne('/api/applications/1');
        expect(get.request.method).toBe('GET');
        get.flush({ ...application, status: 'IN_REVIEW' });
        expect(component.applicationStore.applications()[0].status).toBe('IN_REVIEW');
    });

    it('filters by applicant name and status', () => {
        component.applicationStore.searchText.set('test applicant');
        expect(component.applicationStore.filteredApplications().length).toBe(1);
        component.setSearchStatus('ACCEPTED');
        expect(component.applicationStore.filteredApplications().length).toBe(0);
    });
    it('retains existing applications when offer service fails', () => {
        // Simuliert einen Teilausfall beim erneuten Laden.
        component.applicationStore.load();
        http.expectOne('/api/applications').flush([application]);
        http.expectOne('/api/applicants').flush([{ id: 2, name: 'Test Applicant', email: 'test@example.com' }]);
        http.expectOne('/api/job-offers').flush(null, { status: 502, statusText: 'Bad Gateway' });
        expect(component.applicationStore.totalCount()).toBe(1);
        expect(component.applicationStore.offersUnavailable()).toBe(true);
        expect(component.applicationStore.activeOffers()).toEqual([]);
    });
});
