package at.example.employment.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import at.example.employment.model.Application;
import at.example.employment.model.ApplicationStatus;
import at.example.employment.model.JobOffer;

import java.util.Objects;

public class ApplicationService {
	private final ApplicantService applicantService;
	private final JobOfferService jobOfferService;
	private int nextID = 1;
	private final List<Application> applications = new ArrayList<>();
	
	public ApplicationService(ApplicantService applicantService, JobOfferService jobOfferService)
	{
	    this.applicantService = applicantService;
	    this.jobOfferService = jobOfferService;
	}
	
	public Application create(long applicantId, long jobOfferId)
	{
		if(applicantService.findById(applicantId).isEmpty()) throw new IllegalArgumentException(
                "Applicant ID mismatch"
            );
		JobOffer jobOffer = jobOfferService.findById(jobOfferId)
			    .orElseThrow(() -> new IllegalArgumentException(
			        "Job offer not found"
			    ));

		if (!jobOffer.isActive()) {
		    throw new IllegalArgumentException(
		        "Job offer not active"
		    );
		}
		boolean duplicate = applications.stream()
			    .anyMatch(application ->
			        application.getApplicantId() == applicantId &&
			        application.getJobOfferId() == jobOfferId
			    );

			if (duplicate) {
			    throw new IllegalArgumentException(
			        "Duplicate application"
			    );
			}

		
		Application application = new Application(nextID++, applicantId, jobOfferId);
		applications.add(application);
		return application;
	}

	public Optional<Application> findById(long id){
		return applications.stream().filter(application -> application.getId() == id).findFirst();
	}

	public List<Application> findAll()
	{
		return List.copyOf(applications);
	}

	public List<Application> findByApplicant(long applicantId)
	{
		return applications.stream().filter(application -> application.getApplicantId() == applicantId).toList();
	}

	public List<Application> findByJobOffer(long jobOfferId)
	{
		return applications.stream().filter(application -> application.getJobOfferId() == jobOfferId).toList();
	}

	public List<Application> findByStatus(ApplicationStatus status){
		return applications.stream().filter(application -> application.getStatus() == status).toList();
	}

	public void updateStatus(
		    long id,
		    ApplicationStatus status
		) {
		    Application application = findById(id)
		        .orElseThrow(() -> new IllegalArgumentException(
		            "Application not found: " + id
		        ));

		    application.setStatus(
		        Objects.requireNonNull(status)
		    );
		}
}
