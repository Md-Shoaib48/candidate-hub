package com.candidatehub.candidate.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.entity.Candidate;

@Repository
public interface CandidateRepository extends JpaRepository<Candidate, UUID> {

	@EntityGraph(attributePaths = "skillSet")
	Optional<Candidate> findByEmail(String email);

	boolean existsByEmail(String email);

//	@Query(value = "SELECT c.* FROM candidate c JOIN candidate_skills cs ON c.id = cs.candidate_id JOIN skill s ON s.id = cs.skill_id "
//			+ " WHERE (?1 = 'all' OR ?1 = c.country) AND (?2 = 'all' OR ?2 = c.city) AND (?3 = 0 OR ?3 = c.years_of_experience) AND "
//			+ " (?4 IN ('all') OR ?4 IN (c.status)) AND (?5 IN ('all') OR s.skill_name IN (?5))", nativeQuery = true)
//	Page<Candidate> fetchCandidates(String country, String city, Integer yearOfExp, String[] statuses, String[] skills,
//			Pageable pageable);

	@Query("""
			select c from Candidate c
			where (:country = '' or lower(c.country) = :country)
			  and (:city = '' or lower(c.city) = :city)
			  and c.yearsOfExperience >= :minExp
			  and c.yearsOfExperience <= :maxExp
			  and (:allStatuses = true or c.status in :statuses)
			  and (:skillCount = 0 or
			       (select count(s) from c.skillSet s where lower(s.skillName) in :skills) = :skillCount)
			""")
	Page<Candidate> fetchCandidates(@Param("country") String country, @Param("city") String city,
			@Param("minExp") Float minExp, @Param("maxExp") Float maxExp, @Param("allStatuses") boolean allStatuses,
			@Param("statuses") Collection<CandidateStatus> statuses, @Param("skillCount") long skillCount,
			@Param("skills") Collection<String> skills, Pageable pageable);

	boolean existsBySkillSetId(Long id);

}
