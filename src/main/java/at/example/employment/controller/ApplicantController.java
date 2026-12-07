package at.example.employment.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import at.example.employment.dto.ApplicantRequest;
import at.example.employment.dto.ApplicantResponse;
import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.Applicant;
import at.example.employment.service.ApplicantService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/applicants")
public class ApplicantController {
	private final ApplicantService applicantService;
	
	public ApplicantController(ApplicantService service)
	{
		applicantService = service;
	}
	
	@GetMapping
	public List<ApplicantResponse> findAll(
			@RequestParam(required=false) String search)
	{
		List<Applicant> applicants = search == null ?
				applicantService.findAll() :
				applicantService.search(search);
		
		return applicants.stream().map(ApplicantResponse::from).toList();
	}
	
	@GetMapping("/{id}")
	public ApplicantResponse findById(
			@PathVariable long id)
	{
		return applicantService.findById(id).map(ApplicantResponse::from).orElseThrow(() -> new ResourceNotFoundException("Applicant not found " + id));
	}

	
	@PostMapping
	public ResponseEntity<ApplicantResponse> create(
			@Valid @RequestBody ApplicantRequest request)
	{
		Applicant applicant = applicantService.create(request.name(), request.email());
		
		URI location = URI.create("/api/applicants/" + applicant.getId());
		return ResponseEntity.created(location).body(ApplicantResponse.from(applicant));
	}
	
	@PutMapping("/{id}")
	public ApplicantResponse update(
			@PathVariable long id, 
			@Valid @RequestBody ApplicantRequest request)
	{
		Applicant applicant = applicantService.update(id, request.name(), request.email());
		return ApplicantResponse.from(applicant);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(
			@PathVariable long id)
	{
		if(!applicantService.delete(id))
		{
			throw new ResourceNotFoundException("Applicant not found: " + id);
		}
		
		return ResponseEntity.noContent().build();
	}
}
