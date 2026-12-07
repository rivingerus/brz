import {
    Injectable,
    inject,
    signal,
    computed,
    DestroyRef
} from '@angular/core';

import {
    Observable,
    finalize
} from 'rxjs';

import { takeUntilDestroyed }
    from '@angular/core/rxjs-interop';

import { JobOfferApi } from './job-offer-api';

import { JobOffer, JobOfferRequest} from './job-offer';

@Injectable()
export class JobOfferStore {

    private readonly api = inject(JobOfferApi);

    private readonly destroyRef = inject(DestroyRef);

    private readonly data = signal<JobOffer[]>([]);

    readonly jobOffers = this.data.asReadonly();

    readonly loading = signal(false);

    readonly error = signal<string | null>(null);

    readonly searchText = signal('');
	readonly searchActive = signal<string>('all');
	
    readonly totalCount = computed(
        () => this.jobOffers().length
    );

	readonly filteredJobOffers = computed(() => {
	    const search = this.searchText().trim().toLowerCase();
	    const status = this.searchActive();

	    return this.jobOffers().filter(offer => {
	        const matchesSearch =
	            offer.title.toLowerCase().includes(search) ||
	            offer.company.toLowerCase().includes(search);

	        const matchesStatus =
	            status === 'all' ||
	            (status === 'active' && offer.active) ||
	            (status === 'inactive' && !offer.active);

	        return matchesSearch && matchesStatus;
	    });
	});

    load(): void {
        this.execute(
            this.api.findAll(),
            jobOffers => this.data.set(jobOffers)
        );
    }

    create(
        request: JobOfferRequest,
        onSuccess: () => void = () => {}
    ): void {

        this.execute(
            this.api.create(request),
            jobOffer => {

                this.data.update(items => [
                    ...items,
                    jobOffer
                ]);

                onSuccess();
            }
        );
    }

    deactivate(
        id: number,
        onSuccess: () => void = () => {}
    ): void {

        this.execute(
            this.api.deactivate(id),
            updated => {

                this.data.update(items =>
                    items.map(item =>
                        item.id === id
                            ? updated
                            : item
                    )
                );

                onSuccess();
            }
        );
    }

    private execute<T>(
        request$: Observable<T>,
        onSuccess: (result: T) => void
    ): void {

        if (this.loading()) {
            return;
        }

        this.loading.set(true);
        this.error.set(null);

        request$
            .pipe(
                takeUntilDestroyed(this.destroyRef),

                finalize(() =>
                    this.loading.set(false)
                )
            )
            .subscribe({

                next: onSuccess,

                error: error => {

                    this.error.set(
                        error.error?.detail
                        ?? 'Request failed'
                    );
                }
            });
    }
}