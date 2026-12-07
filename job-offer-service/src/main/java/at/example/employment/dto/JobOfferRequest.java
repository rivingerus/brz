package at.example.employment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record JobOfferRequest(
		@NotBlank
		@Size(max=100)
		String title,

		@NotBlank
		@Size(max=100)
		String company)
	{

}
