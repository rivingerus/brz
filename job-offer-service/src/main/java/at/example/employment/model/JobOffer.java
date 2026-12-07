package at.example.employment.model;

import jakarta.persistence.*;

@Entity
@Table(name = "job_offers")
public class JobOffer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 100)
	private String title;
	@Column(nullable = false, length = 100)
	private String company;
	@Column(nullable = false)
	private boolean active = true;

	protected JobOffer() {}

	public JobOffer(String title, String company) {
		this.title = title;
		this.company = company;
	}

	public Long getId() {
		return id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getCompany() {
		return company;
	}
	public void setCompany(String company) {
		this.company = company;
	}
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}


}
