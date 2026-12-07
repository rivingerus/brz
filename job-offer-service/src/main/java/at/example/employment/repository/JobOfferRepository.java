package at.example.employment.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.example.employment.model.JobOffer;

public interface JobOfferRepository extends JpaRepository<JobOffer, Long>{

	List<JobOffer> findByActive(boolean active);


	@Query("""
		    SELECT jo
		    FROM JobOffer jo
		    WHERE (
		        :search = ''
		        OR LOWER(jo.company)
		            LIKE LOWER(CONCAT('%', :search, '%'))
		        OR LOWER(jo.title)
		            LIKE LOWER(CONCAT('%', :search, '%'))
		    )
		    AND (jo.active = COALESCE(:active, jo.active))
		    """)
		List<JobOffer> search(
		    @Param("search") String search,
		    @Param("active") Boolean active
		);
}
