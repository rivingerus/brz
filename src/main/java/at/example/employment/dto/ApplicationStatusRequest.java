package at.example.employment.dto;

import at.example.employment.model.ApplicationStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ApplicationStatusRequest(
		@NotNull
		ApplicationStatus status)
{
	
}
