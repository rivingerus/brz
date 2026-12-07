package at.example.employment.model;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(
    name = "applications",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_application_applicant_offer",
            columnNames = {
                "applicant_id",
                "job_offer_id"
            }
        )
    },
    indexes = {
    		@Index(name = "idx_application_job_offer",
    				columnList = "job_offer_id"),
    		@Index(name = "idx_application_status",
    				columnList = "status")
    }
)
public class Application {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name="applicant_id", nullable = false)
	private Applicant applicant;

	// Externe Stellen-ID: keine JPA-Beziehung über Servicegrenzen.
	@Column(name="job_offer_id", nullable = false)
	private Long jobOfferId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ApplicationStatus status;

	@Column(nullable = false, updatable = false)
	private LocalDate createdAt;

	protected Application() {}

	public Application(Applicant applicant, Long jobOfferId)
	{
		this.applicant = applicant;
		this.jobOfferId = jobOfferId;
		status = ApplicationStatus.SUBMITTED;
		createdAt = LocalDate.now();
	}

	public Long getApplicantId() {
		return applicant.getId();
	}

	public Long getJobOfferId() {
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

	public Long getId() {
		return id;
	}


}
