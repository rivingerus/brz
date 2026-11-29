package at.example.employment.model;

import java.time.LocalDate;

public class Application {
	private final long id;
	private final long applicantId;
	private final long jobOfferId;
	private ApplicationStatus status;
	private final LocalDate createdAt;
	
	public Application(long id, long applicantId, long jobOfferId)
	{
		this.id = id;
		this.applicantId = applicantId;
		this.jobOfferId = jobOfferId;
		status = ApplicationStatus.SUBMITTED;
		createdAt = LocalDate.now();
	}

	public long getApplicantId() {
		return applicantId;
	}

	public long getJobOfferId() {
		return jobOfferId;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	public LocalDate getCreatedAt() {
		return createdAt;
	}

	public long getId() {
		return id;
	}
	
	
}
