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

import at.example.employment.dto.ApplicantRequest;
import at.example.employment.dto.ApplicantResponse;
import at.example.employment.dto.ApplicationRequest;
import at.example.employment.dto.ApplicationResponse;
import at.example.employment.dto.ApplicationStatusRequest;
import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.Applicant;
import at.example.employment.model.Application;
import at.example.employment.model.ApplicationStatus;
import at.example.employment.service.ApplicantService;
import at.example.employment.service.ApplicationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
	private final ApplicationService applicationService;

	public ApplicationController(ApplicationService service)
	{
		applicationService = service;
	}

	@GetMapping
	public List<ApplicationResponse> findAll(
			@RequestParam(required=false) Long applicantId,
			@RequestParam(required=false) Long jobOfferId,
			@RequestParam(required=false) ApplicationStatus status)
	{
		List<Application> applications;

		if(applicantId == null && 
				jobOfferId == null &&
				status == null)
		{// No filters
			applications = applicationService.findAll();
		}
		else
			applications = applicationService.find(applicantId, jobOfferId, status);

		return applications.stream().map(ApplicationResponse::from).toList();
	}

	@GetMapping("/{id}")
	public ApplicationResponse findById(
			@PathVariable long id)
	{
		return applicationService.findById(id).map(ApplicationResponse::from).orElseThrow(() -> new ResourceNotFoundException("Application not found " + id));
	}


	@PostMapping
	public ResponseEntity<ApplicationResponse> create(
			@Valid @RequestBody ApplicationRequest request)
	{
		Application application = applicationService.create(request.applicantId(), request.jobOfferId());

		URI location = URI.create("/api/applications/" + application.getId());
		return ResponseEntity.created(location).body(ApplicationResponse.from(application));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<Void> updateStatus(
			@PathVariable long id,
			@Valid @RequestBody ApplicationStatusRequest status)
	{
		applicationService.updateStatus(id, status.status());
		return ResponseEntity.noContent().build();
	}
}
