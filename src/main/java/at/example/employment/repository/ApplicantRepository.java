package at.example.employment.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import at.example.employment.model.Applicant;

public interface ApplicantRepository extends JpaRepository<Applicant, Long>{
	
	List<Applicant> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

}
