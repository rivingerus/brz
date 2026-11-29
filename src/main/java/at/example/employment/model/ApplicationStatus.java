package at.example.employment.model;

public enum ApplicationStatus {

    SUBMITTED("Submitted"),
    IN_REVIEW("In review"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}