import { Injectable, inject, signal, computed, DestroyRef } from '@angular/core';
import { Observable, finalize, forkJoin, switchMap, of, catchError, map } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { JobOfferApi } from '../job-offer/job-offer-api';
import { ApplicantApi } from '../applicant/applicant-api';
import { JobOffer } from '../job-offer/job-offer';
import { Applicant } from '../applicant/applicant';
import { ApplicationApi } from './application-api';
import { Application, ApplicationRequest, ApplicationStatus } from './application';

@Injectable()
export class ApplicationStore {
    private readonly api = inject(ApplicationApi);
    private readonly applicantApi = inject(ApplicantApi);
    private readonly offerApi = inject(JobOfferApi);
    private readonly destroyRef = inject(DestroyRef);

    private readonly applicationData = signal<Application[]>([]);
    private readonly applicantsData = signal<Applicant[]>([]);
    private readonly jobOfferData = signal<JobOffer[]>([]);
    readonly applications = this.applicationData.asReadonly();
    readonly applicants = this.applicantsData.asReadonly();
    readonly offers = this.jobOfferData.asReadonly();
    readonly activeOffers = computed(() => this.offers().filter(offer => offer.active));
    readonly loading = signal(false);
    readonly error = signal<string | null>(null);
    readonly offersUnavailable = signal(false);
    readonly searchText = signal('');
    readonly searchStatus = signal<ApplicationStatus | 'all'>('all');
    readonly totalCount = computed(() => this.applications().length);
    private readonly applicantsById = computed(() => new Map(this.applicants().map(a => [a.id, a])));
    private readonly offersById = computed(() => new Map(this.offers().map(o => [o.id, o])));

    applicantFor(id: number): Applicant | undefined {
        return this.applicantsById().get(id);
    }

    offerFor(id: number): JobOffer | undefined {
        return this.offersById().get(id);
    }

    readonly filteredApplications = computed(() => {
        const search = this.searchText().trim().toLowerCase();
        const status = this.searchStatus();
        return this.applications().filter(application => {
            const applicant = this.applicantFor(application.applicantId);
            const offer = this.offerFor(application.jobOfferId);
            const matchesSearch = [applicant?.name, applicant?.email, offer?.title, offer?.company]
                .some(value => (value ?? '').toLowerCase().includes(search));
            return matchesSearch && (status === 'all' || application.status === status);
        });
    });

    load(): void {
        this.execute(forkJoin({
            applications: this.api.findAll(),
            applicants: this.applicantApi.findAll(),
            // Ein Ausfall der Stellenverwaltung darf bestehende Bewerbungen nicht verbergen.
            offers: this.offerApi.findAll().pipe(
                map(offers => ({ offers, unavailable: false })),
                catchError(() => of({ offers: [] as JobOffer[], unavailable: true }))
            )
        }), result => {
            this.applicationData.set(result.applications);
            this.applicantsData.set(result.applicants);
            this.jobOfferData.set(result.offers.offers);
            this.offersUnavailable.set(result.offers.unavailable);
        });
    }

    create(request: ApplicationRequest, onSuccess: () => void = () => {}): void {
        if (this.offersUnavailable()) return;
        this.execute(this.api.create(request), application => {
            this.applicationData.update(items => [...items, application]);
            onSuccess();
        });
    }

    updateStatus(id: number, status: ApplicationStatus): void {
        this.execute(this.api.updateStatus(id, status).pipe(
            // A 204 response has no body: retrieve the persisted state instead.
            switchMap(updated => updated == null ? this.api.findById(id) : of(updated))
        ), updated => {
            this.applicationData.update(items => items.map(item => item.id === id ? updated : item));
        });
    }

    private execute<T>(request$: Observable<T>, onSuccess: (result: T) => void): void {
        if (this.loading()) return;
        this.loading.set(true);
        this.error.set(null);
        request$.pipe(
            takeUntilDestroyed(this.destroyRef),
            finalize(() => this.loading.set(false))
        ).subscribe({
            next: onSuccess,
            error: error => this.error.set(error.error?.detail ?? error.error?.message ?? 'Request failed')
        });
    }
}
