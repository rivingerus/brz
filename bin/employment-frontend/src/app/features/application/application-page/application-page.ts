import { Component, ChangeDetectionStrategy, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApplicationStore } from '../application-store';
import { APPLICATION_STATUSES, ApplicationStatus } from '../application';

@Component({
    selector: 'app-application-page',
    imports: [ReactiveFormsModule, DatePipe],
    providers: [ApplicationStore],
    styleUrl: './application-page.css',
    templateUrl: './application-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush
})
export class ApplicationPage {
    readonly applicationStore = inject(ApplicationStore);
    readonly statuses = APPLICATION_STATUSES;
    readonly form = new FormGroup({
        applicantId: new FormControl<number | null>(null, Validators.required),
        jobOfferId: new FormControl<number | null>(null, Validators.required)
    });

    constructor() {
        this.applicationStore.load();
    }

    save(): void {
        if (this.applicationStore.loading()) return;
        if (this.form.invalid) {
            this.form.markAllAsTouched();
            return;
        }
        const { applicantId, jobOfferId } = this.form.getRawValue();
        if (applicantId === null || jobOfferId === null) return;
        this.applicationStore.create({ applicantId, jobOfferId }, () => this.resetForm());
    }

    setSearchStatus(value: string): void {
        if (value === 'all') this.applicationStore.searchStatus.set(value);
        else if (this.isStatus(value)) this.applicationStore.searchStatus.set(value);
    }

    updateStatus(id: number, value: string): void {
        if (this.isStatus(value)) this.applicationStore.updateStatus(id, value);
    }

    private isStatus(value: string): value is ApplicationStatus {
        return this.statuses.some(status => status === value);
    }

    resetForm(): void {
        this.form.reset();
    }
}
