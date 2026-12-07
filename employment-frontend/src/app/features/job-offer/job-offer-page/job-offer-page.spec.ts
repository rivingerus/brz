import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { describe, beforeEach, afterEach, it, expect } from 'vitest';
import { JobOfferPage } from './job-offer-page';
describe('JobOfferPage', () => {
    let fixture: ComponentFixture<JobOfferPage>;
    let component: JobOfferPage;
    let http: HttpTestingController;
    const offer = { id: 1, title: 'Developer', company: 'Company', active: true };
    beforeEach(async () => {
        await TestBed.configureTestingModule({ imports: [JobOfferPage], providers: [provideHttpClient(), provideHttpClientTesting()] }).compileComponents();
        http = TestBed.inject(HttpTestingController);
        fixture = TestBed.createComponent(JobOfferPage);
        component = fixture.componentInstance;
        // Der Konstruktor startet bereits den GET-Request.
        http.expectOne('/api/job-offers').flush([offer]);
        fixture.detectChanges();
    });
    afterEach(() => http.verify());
    it('loads offers', () => expect(component.store.totalCount()).toBe(1));
    it('deactivates with 200 DTO and refreshes filters', () => {
        component.deactivate(1);
        const req = http.expectOne('/api/job-offers/1/deactivate');
        expect(req.request.method).toBe('PATCH');
        req.flush({ ...offer, active: false });
        expect(component.store.jobOffers()[0].active).toBe(false);
        component.store.searchActive.set('active');
        expect(component.store.filteredJobOffers()).toEqual([]);
        component.store.searchActive.set('inactive');
        expect(component.store.filteredJobOffers()).toEqual([{ ...offer, active: false }]);
    });
    it('preserves state after failed deactivation', () => {
        component.deactivate(1);
        http.expectOne('/api/job-offers/1/deactivate').flush({ detail: 'Not found' }, { status: 404, statusText: 'Not Found' });
        expect(component.store.jobOffers()[0].active).toBe(true);
        expect(component.store.error()).toBe('Not found');
    });
});
