package at.example.employment.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import at.example.employment.model.JobOffer;

public class JobOfferService {
	
	private final List<JobOffer> jobOffers = new ArrayList<>();
	private long nextID = 1;
	
	public JobOffer create(String title, String company)
	{
		if (title == null || title.isBlank()) {
	        throw new IllegalArgumentException(
	            "Title must not be empty"
	        );
	    }

	    if (company == null || company.isBlank()) {
	        throw new IllegalArgumentException(
	            "Company must not be empty"
	        );
	    }
		
		JobOffer offer = new JobOffer(nextID++, title, company);
		jobOffers.add(offer);
		return offer;
	}

	public Optional<JobOffer> findById(long id)
	{
		return jobOffers.stream().filter(offer -> offer.getId() == id).findFirst();
	}

	public List<JobOffer> findAll()
	{
		return List.copyOf(jobOffers);
	}

	public List<JobOffer> findActive()
	{
		return jobOffers.stream().filter(offer -> offer.isActive()).toList();
	}

	public List<JobOffer> search(String searchText) {

	    String normalized =
	        searchText.toLowerCase(Locale.ROOT);

	    return jobOffers.stream()
	        .filter(offer ->
	            offer.getCompany()
	                .toLowerCase(Locale.ROOT)
	                .contains(normalized) ||
	            offer.getTitle()
	                .toLowerCase(Locale.ROOT)
	                .contains(normalized))
	        .toList();
	}

	public void deactivate(long id) {

	    JobOffer offer = findById(id)
	        .orElseThrow(() -> new IllegalArgumentException(
	            "Job offer not found: " + id
	        ));

	    offer.setActive(false);
	}
}
