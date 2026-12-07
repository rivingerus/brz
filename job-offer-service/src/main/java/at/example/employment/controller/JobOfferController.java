package at.example.employment.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import at.example.employment.dto.JobOfferRequest;
import at.example.employment.dto.JobOfferResponse;
import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.JobOffer;
import at.example.employment.service.JobOfferService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/job-offers")
public class JobOfferController {
	private final JobOfferService jobOfferService;

	public JobOfferController(JobOfferService service)
	{
		jobOfferService = service;
	}

	@GetMapping
	public List<JobOfferResponse> findAll(
	    @RequestParam(required = false) String search,
	    @RequestParam(required = false) Boolean active
	) {
	    return jobOfferService.find(search, active)
	        .stream()
	        .map(JobOfferResponse::from)
	        .toList();
	}

	@GetMapping("/{id}")
	public JobOfferResponse findById(
			@PathVariable long id)
	{
		return jobOfferService.findById(id).map(JobOfferResponse::from).orElseThrow(() -> new ResourceNotFoundException("Offer not found " + id));
	}


	@PostMapping
	public ResponseEntity<JobOfferResponse> create(
			@Valid @RequestBody JobOfferRequest request)
	{
		JobOffer offer = jobOfferService.create(request.title(), request.company());

		URI location = URI.create("/api/job-offers/" + offer.getId());
		return ResponseEntity.created(location).body(JobOfferResponse.from(offer));
	}

	@PatchMapping("/{id}/deactivate")
	public ResponseEntity<JobOfferResponse> deactivate(
			@PathVariable long id)
	{
		JobOffer offer = jobOfferService.deactivate(id);

		return ResponseEntity.ok(JobOfferResponse.from(offer));
	}
}
