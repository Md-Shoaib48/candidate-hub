package com.candidatehub.candidate.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.entity.Candidate;
import com.candidatehub.candidate.entity.Skill;
import com.candidatehub.skill.repo.SkillRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class CandidateRepositoryIntegrationTest {

	@Autowired
	private CandidateRepository candidateRepository;

	@Autowired
	private SkillRepository skillRepository;

	private Skill javaSkill;
	private Skill springSkill;
	private Skill postgresSkill;

	@BeforeEach
	void setUp() {
		candidateRepository.deleteAll();
		skillRepository.deleteAll();

		javaSkill = skillRepository.save(new Skill(null, "java"));
		springSkill = skillRepository.save(new Skill(null, "spring boot"));
		postgresSkill = skillRepository.save(new Skill(null, "postgresql"));

		Candidate c1 = Candidate.builder().firstName("Alice").lastName("Smith").email("alice@example.com")
				.phone(9876543210L).city("Bengaluru").country("India").yearsOfExperience(5.0f)
				.status(CandidateStatus.INTERVIEWING).skillSet(Set.of(javaSkill, springSkill, postgresSkill)).build();

		Candidate c2 = Candidate.builder().firstName("Bob").lastName("Jones").email("bob@example.com")
				.phone(9876543211L).city("Hyderabad").country("India").yearsOfExperience(2.0f)
				.status(CandidateStatus.NEW).skillSet(Set.of(javaSkill)).build();

		Candidate c3 = Candidate.builder().firstName("Clara").lastName("Lee").email("clara@example.com")
				.phone(9876543212L).city("London").country("UK").yearsOfExperience(8.5f).status(CandidateStatus.HIRED)
				.skillSet(Set.of(springSkill, postgresSkill)).build();

		candidateRepository.saveAll(List.of(c1, c2, c3));
	}

	@Test
	void findByEmailAndExistsByEmail_returnExpectedResults() {
		assertThat(candidateRepository.existsByEmail("alice@example.com")).isTrue();
		assertThat(candidateRepository.existsByEmail("nobody@example.com")).isFalse();
		assertThat(candidateRepository.findByEmail("alice@example.com")).isPresent().get()
				.satisfies(c -> assertThat(c.getSkillSet()).hasSize(3));
	}

	@Test
	void existsBySkillSetId_checksAssignedSkills() {
		assertThat(candidateRepository.existsBySkillSetId(javaSkill.getId())).isTrue();

		Skill unused = skillRepository.save(new Skill(null, "rust"));
		assertThat(candidateRepository.existsBySkillSetId(unused.getId())).isFalse();
	}

	@Test
	void fetchCandidates_filtersByLocationExperienceStatusAndAllRequiredSkills() {
		PageRequest pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id")));

		Page<Candidate> allIndia = candidateRepository.fetchCandidates("india", "", 0f, 100f, true, List.of(), 0L,
				List.of(""), pageable);
		assertThat(allIndia.getContent()).extracting(Candidate::getEmail).containsExactlyInAnyOrder("alice@example.com",
				"bob@example.com");

		Page<Candidate> javaAndSpring = candidateRepository.fetchCandidates("", "", 3f, 10f, false,
				List.of(CandidateStatus.INTERVIEWING), 2L, List.of("java", "spring boot"), pageable);
		assertThat(javaAndSpring.getContent()).extracting(Candidate::getEmail).containsExactly("alice@example.com");

		Page<Candidate> bengaluruOnly = candidateRepository.fetchCandidates("india", "bengaluru", 0f, 100f, true,
				List.of(), 0L, List.of(""), pageable);
		assertThat(bengaluruOnly.getContent()).extracting(Candidate::getEmail).containsExactly("alice@example.com");
	}
}
