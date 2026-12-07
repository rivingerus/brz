package at.example.employment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(
		@Positive
		@NotNull
		Long applicantId,
		
		@Positive
		@NotNull
		Long jobOfferId)
{
	
}
