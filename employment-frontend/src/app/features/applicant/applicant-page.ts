import {
    Component,
    ChangeDetectionStrategy,
    inject,
    signal
} from '@angular/core';

import {
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators
} from '@angular/forms';

import { ApplicantStore } from './applicant-store';

import { Applicant } from './applicant';

@Component({
    selector: 'app-applicant-page',

    imports: [
        ReactiveFormsModule
    ],

    providers: [
        ApplicantStore
    ],

    templateUrl: './applicant-page.html',

    changeDetection: ChangeDetectionStrategy.OnPush
})
export class ApplicantPage {

    readonly store = inject(ApplicantStore);

    readonly editingId = signal<number | null>(null);

    readonly form = new FormGroup({

        name: new FormControl('', {
            nonNullable: true,
            validators: [
                Validators.required,
                Validators.maxLength(100),
                Validators.pattern(/\S/)
            ]
        }),

        email: new FormControl('', {
            nonNullable: true,
            validators: [
                Validators.required,
                Validators.email,
                Validators.maxLength(254)
            ]
        })
    });

    constructor() {
        this.store.load();
    }

    save(): void {

        if (this.store.loading()) {
            return;
        }

        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }

        const request = this.form.getRawValue();

        const id = this.editingId();

        if (id === null) {

            this.store.create(
                request,
                () => this.resetForm()
            );

        } else {

            this.store.update(
                id,
                request,
                () => this.resetForm()
            );
        }
    }

    edit(applicant: Applicant): void {

        this.editingId.set(applicant.id);

        this.form.setValue({
            name: applicant.name,
            email: applicant.email
        });
    }

    delete(id: number): void {
        this.store.delete(id);
    }

    resetForm(): void {

        this.editingId.set(null);

        this.form.reset();
    }
}