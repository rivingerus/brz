import { Routes } from '@angular/router';

export const routes: Routes = [

    {
        path: '',
        redirectTo: 'applicants',
        pathMatch: 'full'
    },

    {
        path: 'applicants',

        loadComponent: () =>
            import(
                './features/applicant/applicant-page'
            ).then(m => m.ApplicantPage)
    },

    {
        path: 'job-offers',

        loadComponent: () =>
            import(
                './features/job-offer/job-offer-page/job-offer-page'
            ).then(m => m.JobOfferPage)
    },

    {
        path: 'applications',

        loadComponent: () =>
            import(
                './features/application/application-page/application-page'
            ).then(m => m.ApplicationPage)
    },

    {
        path: '**',
        redirectTo: 'applicants'
    }
];