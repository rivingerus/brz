package at.example.employment.dto;

import at.example.employment.model.Applicant;

public record ApplicantResponse(long id, String name, String email) {

	public static ApplicantResponse from(Applicant applicant)
	{
		return new ApplicantResponse(applicant.getId(), applicant.getName(), applicant.getEmail());
	}
	
}
