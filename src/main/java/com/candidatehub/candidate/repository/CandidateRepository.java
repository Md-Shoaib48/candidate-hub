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
