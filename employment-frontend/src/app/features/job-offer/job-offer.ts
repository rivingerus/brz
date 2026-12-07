export interface JobOffer{
	id: number;
	title: string;
	company: string;
	active: boolean;
}

export interface JobOfferRequest
{
	title: string;
	company: string;
}