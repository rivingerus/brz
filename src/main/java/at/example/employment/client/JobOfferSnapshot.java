package at.example.employment.client;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Der Client benötigt nur die Identität und den Aktivitätsstatus.
@JsonIgnoreProperties(ignoreUnknown = true)
public record JobOfferSnapshot(Long id, Boolean active) {}
