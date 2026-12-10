package com.candidatehub.candidate.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.candidatehub.candidate.constants.CandidateStatus;
import com.candidatehub.candidate.dto.CandidateRequest;
import com.candidatehub.candidate.dto.CandidateResponse;
import com.candidatehub.candidate.dto.PageResponse;
import com.candidatehub.candidate.dto.Response;
import com.candidatehub.candidate.dto.SkillDto;
import com.candidatehub.candidate.entity.Candidate;
import com.candidatehub.candidate.entity.Skill;
import com.candidatehub.candidate.exception.CandidateAlreadyExistsException;
import com.candidatehub.candidate.exception.CandidateNotFoundException;
import com.candidatehub.candidate.exception.DuplicateEmailException;
import com.candidatehub.candidate.exception.InvalidExperienceRangeException;
import com.candidatehub.candidate.repository.CandidateRepository;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.exception.InvalidRequestException;
import com.candidatehub.skill.service.SkillResolver;

@ExtendWith(MockitoExtension.class)
class CandidateServiceImplTest {

	@Mock
	private CandidateRepository candidateRepository;

	@Mock
	private SkillResolver skillResolver;

	@InjectMocks
	private CandidateServiceImpl candidateService;

	private CandidateRequest buildRequest() {
		return new CandidateRequest(null, "Alice", "Smith", "  ALICE@Example.COM ", 9876543210L, "Engineer", "Acme",
				"Bengaluru", "India", 5.0f, CandidateStatus.NEW,
				Set.of(new SkillDto(null, " Java "), new SkillDto(null, "Spring")));
	}

	private Candidate buildCandidate(UUID id, String email) {
		return Candidate.builder().id(id).firstName("Alice").lastName("Smith").email(email).phone(9876543210L)
				.currentTitle("Engineer").currentCompany("Acme").city("Bengaluru").country("India")
				.yearsOfExperience(5.0f).status(CandidateStatus.NEW).createdAt(LocalDateTime.now())
				.lastUpdatedAt(LocalDateTime.now()).skillSet(Set.of(new Skill(1L, "java"))).build();
	}

	@Test
	void saveCandidateDetails_normalizesEmailAndSkills_andSaves() {
		CandidateRequest req = buildRequest();
		Set<Skill> resolvedSkills = Set.of(new Skill(1L, "java"), new Skill(2L, "spring"));
		when(candidateRepository.existsByEmail("alice@example.com")).thenReturn(false);
		when(skillResolver.findOrCreate(anyList())).thenReturn(resolvedSkills);

		Response response = candidateService.saveCandidateDetails(req);

		assertThat(response.getStatus()).isEqualTo(AppConstants.SUCCESS);
		assertThat(response.getMessage()).isEqualTo("Candidate data successfully saved!");

		@SuppressWarnings("unchecked")
		ArgumentCaptor<List<String>> skillNamesCaptor = ArgumentCaptor.forClass(List.class);
		verify(skillResolver).findOrCreate(skillNamesCaptor.capture());
		assertThat(skillNamesCaptor.getValue()).containsExactlyInAnyOrder(" Java ", "Spring");

		ArgumentCaptor<Candidate> captor = ArgumentCaptor.forClass(Candidate.class);
		verify(candidateRepository).save(captor.capture());
		Candidate saved = captor.getValue();
		assertThat(saved.getEmail()).isEqualTo("alice@example.com");
		assertThat(saved.getSkillSet()).extracting(Skill::getSkillName).containsExactlyInAnyOrder("java", "spring");
	}

	@Test
	void saveCandidateDetails_duplicateEmail_throwsDuplicateEmailException() {
		when(candidateRepository.existsByEmail("alice@example.com")).thenReturn(true);

		assertThatThrownBy(() -> candidateService.saveCandidateDetails(buildRequest()))
				.isInstanceOf(DuplicateEmailException.class);

		verify(candidateRepository, never()).save(any());
	}

	@Test
	void saveCandidateDetails_dataIntegrityViolation_throwsCandidateAlreadyExists() {
		when(candidateRepository.existsByEmail("alice@example.com")).thenReturn(false);
		when(candidateRepository.save(any(Candidate.class))).thenThrow(new DataIntegrityViolationException("unique"));

		assertThatThrownBy(() -> candidateService.saveCandidateDetails(buildRequest()))
				.isInstanceOf(CandidateAlreadyExistsException.class);
	}

	@Test
	void getCandidateDetails_validEmail_returnsMappedResponse() {
		UUID id = UUID.randomUUID();
		Candidate entity = buildCandidate(id, "alice@example.com");
		when(candidateRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(entity));

		Response response = candidateService.getCandidateDetails("  ALICE@Example.COM ");

		assertThat(response.getStatus()).isEqualTo(AppConstants.SUCCESS);
		CandidateResponse data = (CandidateResponse) response.getData();
		assertThat(data.getId()).isEqualTo(id);
		assertThat(data.getEmail()).isEqualTo("alice@example.com");
		assertThat(data.getSkillSet()).extracting(SkillDto::getSkillName).containsExactly("java");
	}

	@Test
	void getCandidateDetails_blankEmail_throwsInvalidRequest() {
		assertThatThrownBy(() -> candidateService.getCandidateDetails("   "))
				.isInstanceOf(InvalidRequestException.class);
		assertThatThrownBy(() -> candidateService.getCandidateDetails(null))
				.isInstanceOf(InvalidRequestException.class);
	}

	@Test
	void getCandidateDetails_unknownEmail_throwsCandidateNotFound() {
		when(candidateRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

		assertThatThrownBy(() -> candidateService.getCandidateDetails("unknown@example.com"))
				.isInstanceOf(CandidateNotFoundException.class);
	}

	@Test
	void updateCandidateDetails_sameEmail_updatesSuccessfully() {
		UUID id = UUID.randomUUID();
		Candidate existing = buildCandidate(id, "alice@example.com");
		when(candidateRepository.findById(id)).thenReturn(Optional.of(existing));

		CandidateRequest req = buildRequest();
		req.setId(id.toString());
		req.setCurrentTitle("Senior Engineer");
		req.setStatus(CandidateStatus.INTERVIEWING);

		Response response = candidateService.updateCandidateDetails(req);

		assertThat(response.getStatus()).isEqualTo(AppConstants.SUCCESS);
		assertThat(existing.getCurrentTitle()).isEqualTo("Senior Engineer");
		assertThat(existing.getStatus()).isEqualTo(CandidateStatus.INTERVIEWING);
		verify(candidateRepository).save(existing);
		verify(candidateRepository, never()).existsByEmail(anyString());
	}

	@Test
	void updateCandidateDetails_changedEmailAlreadyTaken_throwsDuplicateEmail() {
		UUID id = UUID.randomUUID();
		Candidate existing = buildCandidate(id, "old@example.com");
		when(candidateRepository.findById(id)).thenReturn(Optional.of(existing));
		when(candidateRepository.existsByEmail("alice@example.com")).thenReturn(true);

		CandidateRequest req = buildRequest();
		req.setId(id.toString());

		assertThatThrownBy(() -> candidateService.updateCandidateDetails(req))
				.isInstanceOf(DuplicateEmailException.class);
		verify(candidateRepository, never()).save(any());
	}

	@Test
	void updateCandidateDetails_invalidUuid_throwsInvalidRequest() {
		CandidateRequest req = buildRequest();
		req.setId("bad-uuid");

		assertThatThrownBy(() -> candidateService.updateCandidateDetails(req))
				.isInstanceOf(InvalidRequestException.class);
	}

	@Test
	void updateCandidateDetails_missingCandidate_throwsCandidateNotFound() {
		UUID id = UUID.randomUUID();
		CandidateRequest req = buildRequest();
		req.setId(id.toString());
		when(candidateRepository.findById(id)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> candidateService.updateCandidateDetails(req))
				.isInstanceOf(CandidateNotFoundException.class);
	}

	@Test
	void deleteCandidateDetails_existingId_deletesSuccessfully() {
		UUID id = UUID.randomUUID();
		when(candidateRepository.existsById(id)).thenReturn(true);

		Response response = candidateService.deleteCandidateDetails(id.toString());

		assertThat(response.getStatus()).isEqualTo(AppConstants.SUCCESS);
		verify(candidateRepository).deleteById(id);
	}

	@Test
	void deleteCandidateDetails_missingId_throwsCandidateNotFound() {
		UUID id = UUID.randomUUID();
		when(candidateRepository.existsById(id)).thenReturn(false);

		assertThatThrownBy(() -> candidateService.deleteCandidateDetails(id.toString()))
				.isInstanceOf(CandidateNotFoundException.class);
		verify(candidateRepository, never()).deleteById(any());
	}

	@Test
	void deleteCandidateDetails_invalidUuid_throwsInvalidRequest() {
		assertThatThrownBy(() -> candidateService.deleteCandidateDetails("123"))
				.isInstanceOf(InvalidRequestException.class);
	}

	@Test
	void filterCandidateDetails_normalizesInputsAndBuildsPageResponse() {
		Candidate c = buildCandidate(UUID.randomUUID(), "alice@example.com");
		Page<Candidate> page = new PageImpl<>(List.of(c));

		when(candidateRepository.fetchCandidates(anyString(), anyString(), anyFloat(), anyFloat(), anyBoolean(),
				anyCollection(), anyLong(), anyCollection(), any(Pageable.class))).thenReturn(page);

		Response response = candidateService.filterCandidateDetails(" India ", " BENGALURU ", null, null,
				List.of(CandidateStatus.NEW), List.of(" Java ", "java", " "), 0, 20);

		assertThat(response.getStatus()).isEqualTo(AppConstants.SUCCESS);
		@SuppressWarnings("unchecked")
		PageResponse<CandidateResponse> pageResponse = (PageResponse<CandidateResponse>) response.getData();
		assertThat(pageResponse.getContent()).hasSize(1);
		assertThat(pageResponse.getTotalElements()).isEqualTo(1L);

		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(candidateRepository).fetchCandidates(eq("india"), eq("bengaluru"), eq(0f), eq(100f), eq(false),
				eq(List.of(CandidateStatus.NEW)), eq(1L), eq(Set.of("java")), pageableCaptor.capture());

		Pageable usedPageable = pageableCaptor.getValue();
		assertThat(usedPageable.getPageNumber()).isZero();
		assertThat(usedPageable.getPageSize()).isEqualTo(20);
		assertThat(usedPageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
		assertThat(usedPageable.getSort().getOrderFor("id").getDirection()).isEqualTo(Sort.Direction.ASC);
	}

	@Test
	void filterCandidateDetails_invalidExperienceRange_throwsInvalidExperienceRange() {
		assertThatThrownBy(() -> candidateService.filterCandidateDetails(null, null, -1f, 5f, null, null, 0, 10))
				.isInstanceOf(InvalidExperienceRangeException.class);

		assertThatThrownBy(() -> candidateService.filterCandidateDetails(null, null, 5f, 101f, null, null, 0, 10))
				.isInstanceOf(InvalidExperienceRangeException.class);

		assertThatThrownBy(() -> candidateService.filterCandidateDetails(null, null, 8f, 3f, null, null, 0, 10))
				.isInstanceOf(InvalidExperienceRangeException.class);
	}
}
