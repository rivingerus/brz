export const APPLICATION_STATUSES = [
    'SUBMITTED', 'IN_REVIEW', 'ACCEPTED', 'REJECTED'
] as const;

export type ApplicationStatus = typeof APPLICATION_STATUSES[number];

export interface Application {
    id: number;
    applicantId: number;
    jobOfferId: number;
    status: ApplicationStatus;
    createdAt: string;
}

export interface ApplicationRequest {
    applicantId: number;
    jobOfferId: number;
}
