package at.example.employment.model;

public class JobOffer {
	private final long id;
	private String title;
	private String company;
	private boolean active;
	
	public JobOffer(long id, String title, String company) {
		this.id = id;
		this.title = title;
		this.company = company;
		this.active = true;
	}
	
	public long getId() {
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
