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

import { ApplicantApi } from './applicant-api';

import {
    Applicant,
    ApplicantRequest
} from './applicant';

@Injectable()
export class ApplicantStore {

    private readonly api = inject(ApplicantApi);

    private readonly destroyRef = inject(DestroyRef);

    private readonly data = signal<Applicant[]>([]);

    readonly applicants = this.data.asReadonly();

    readonly loading = signal(false);

    readonly error = signal<string | null>(null);

    readonly searchText = signal('');

    readonly totalCount = computed(
        () => this.applicants().length
    );

    readonly filteredApplicants = computed(() => {

        const search = this.searchText()
            .trim()
            .toLowerCase();

        return this.applicants().filter(applicant =>
            applicant.name.toLowerCase().includes(search)
            ||
            applicant.email.toLowerCase().includes(search)
        );
    });

    load(): void {

        this.execute(
            this.api.findAll(),
            applicants => this.data.set(applicants)
        );
    }

    create(
        request: ApplicantRequest,
        onSuccess: () => void = () => {}
    ): void {

        this.execute(
            this.api.create(request),
            applicant => {

                this.data.update(items => [
                    ...items,
                    applicant
                ]);

                onSuccess();
            }
        );
    }

    update(
        id: number,
        request: ApplicantRequest,
        onSuccess: () => void = () => {}
    ): void {

        this.execute(
            this.api.update(id, request),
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

    delete(id: number): void {

        this.execute(
            this.api.delete(id),
            () => {

                this.data.update(items =>
                    items.filter(item => item.id !== id)
                );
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