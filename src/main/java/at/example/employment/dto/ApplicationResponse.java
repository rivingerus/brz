package at.example.employment.dto;

import java.time.LocalDate;

import at.example.employment.model.Applicant;
import at.example.employment.model.Application;
import at.example.employment.model.ApplicationStatus;

public record ApplicationResponse(long id, long applicantId, long jobOfferId, ApplicationStatus status, LocalDate createdAt) {

	public static ApplicationResponse from(Application application)
	{
		return new ApplicationResponse(application.getId(), application.getApplicantId(), application.getJobOfferId(),
				application.getStatus(), application.getCreatedAt());
	}
	
}
