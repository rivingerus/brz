package at.example.employment.dto;

import at.example.employment.model.JobOffer;

public record JobOfferResponse(long id, String title, String company, boolean active) {

	public static JobOfferResponse from(JobOffer offer)
	{
		return new JobOfferResponse(offer.getId(), offer.getTitle(), offer.getCompany(), offer.isActive());
	}

}
