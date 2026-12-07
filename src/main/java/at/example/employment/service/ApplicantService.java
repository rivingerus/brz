package at.example.employment.service;

import at.example.employment.repository.ApplicationRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import at.example.employment.exception.ResourceConflictException;
import at.example.employment.exception.ResourceNotFoundException;
import at.example.employment.model.Applicant;
import at.example.employment.repository.ApplicantRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApplicantService {

	private final ApplicantRepository repository;
	private final ApplicationRepository applicationRepository;
	
	public ApplicantService(ApplicantRepository repository,
			ApplicationRepository applicationRepository)
	{
		this.repository = repository;
		this.applicationRepository = applicationRepository;
	}
	
	private void validate(String name, String email)
	{
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException(
					"Name must not be empty"
					);
		}

		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException(
					"Email must not be empty"
					);
		}
	}
	
	@Transactional
	public Applicant create(String name, String email) {
		validate(name, email);
		Applicant applicant = new Applicant(name, email);
		return repository.save(applicant);
	}

	public Optional<Applicant> findById(long id) {
		return repository.findById(id);
	}

	public List<Applicant> findAll() {
		return repository.findAll();
	}

	public List<Applicant> search(String searchText) {
		return repository.findByNameContainingIgnoreCaseOrderByNameAsc(searchText);
	}

	@Transactional
	public boolean delete(long id) {

	    Optional<Applicant> applicant =
	        repository.findById(id);

	    if (applicant.isEmpty()) {
	        return false;
	    }

	    if (applicationRepository.existsByApplicant_Id(id)) {
	        throw new ResourceConflictException(
	            "Applicant has existing applications"
	        );
	    }

	    repository.delete(applicant.get());

	    return true;
	}

	@Transactional
	public Applicant update(long id, String name, String email)
	{
		validate(name, email);
		
		Applicant applicant = repository.findById(id).orElseThrow(()
				-> new ResourceNotFoundException("Applicant not found: "+ id));
		
		applicant.setName(name);
		applicant.setEmail(email);
		
		return applicant;
	}
}