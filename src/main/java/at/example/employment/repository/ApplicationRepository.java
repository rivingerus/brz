package at.example.employment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.example.employment.model.Applicant;
import at.example.employment.model.Application;
import at.example.employment.model.ApplicationStatus;

public interface ApplicationRepository extends JpaRepository<Application, Long>{


	boolean existsByApplicant_IdAndJobOfferId(
			Long applicantId, Long jobOfferId);

	boolean existsByApplicant_Id(Long applicantId);

	@Override
	@EntityGraph(attributePaths = {"applicant"})
	Optional<Application> findById(Long id);

	@Override
	@EntityGraph(attributePaths = {"applicant"})
	List<Application> findAll();

	@EntityGraph(attributePaths = {"applicant"})
	@Query("""
			SELECT a
			FROM Application a
			WHERE a.applicant.id = 
			COALESCE(:applicantId, a.applicant.id)
			AND a.jobOfferId = COALESCE(:jobOfferId, a.jobOfferId)
			AND a.status = COALESCE(:status, a.status)
			""")
	List<Application> findFiltered(
			@Param("applicantId") Long applicantId,
			@Param("jobOfferId") Long jobOfferId,
			@Param("status") ApplicationStatus status);

}
