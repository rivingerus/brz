package at.example.employment.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.JobOffer;
import at.example.employment.repository.JobOfferRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobOfferService {

	private final JobOfferRepository jobOfferRepository;

	public JobOfferService(JobOfferRepository repo)
	{
		jobOfferRepository = repo;
	}

	@Transactional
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

		JobOffer offer = new JobOffer(title, company);
		return jobOfferRepository.save(offer);
	}

	public Optional<JobOffer> findById(long id)
	{
		return jobOfferRepository.findById(id);
	}

	public List<JobOffer> findAll()
	{
		return jobOfferRepository.findAll();
	}

	public List<JobOffer> findActive()
	{
		return jobOfferRepository.findByActive(true);
	}

	public List<JobOffer> findInactive()
	{
		return jobOfferRepository.findByActive(false);
	}

	public List<JobOffer> find(String search, Boolean active)
	{
		return jobOfferRepository.search(
				search == null ? "" : search.trim(), active);
	}

	@Transactional
	public JobOffer deactivate(long id) {
	    JobOffer offer = jobOfferRepository.findById(id)
	        .orElseThrow(() -> new ResourceNotFoundException(
	            "Job offer not found: " + id
	        ));

	    offer.setActive(false);
	    return offer;
	}
}
