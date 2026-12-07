import {
    Component,
    ChangeDetectionStrategy,
    inject
} from '@angular/core';

import {
    FormControl,
    FormGroup,
    ReactiveFormsModule,
    Validators
} from '@angular/forms';

import { JobOfferStore } from '../job-offer-store';


@Component({
    selector: 'app-job-offer-page',

    imports: [
        ReactiveFormsModule
    ],

    providers: [
        JobOfferStore
    ],

    templateUrl: './job-offer-page.html',

    changeDetection: ChangeDetectionStrategy.OnPush
})
export class JobOfferPage {

    readonly store = inject(JobOfferStore);


    readonly form = new FormGroup({

        title: new FormControl('', {
            nonNullable: true,
            validators: [
                Validators.required,
                Validators.maxLength(100),
                Validators.pattern(/\S/)
            ]
        }),

        company: new FormControl('', {
            nonNullable: true,
            validators: [
                Validators.required,
                Validators.maxLength(100),
				Validators.pattern(/\S/)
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

        // Der API-Vertrag unterstützt Erstellung, aber keine Bearbeitung.
        this.store.create(request, () => this.resetForm());
    }


    deactivate(id: number): void {
        this.store.deactivate(id);
    }

    resetForm(): void {

        this.form.reset();
    }
}