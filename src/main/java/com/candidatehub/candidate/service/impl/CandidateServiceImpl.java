package com.candidatehub.candidate.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
import com.candidatehub.candidate.service.CandidateService;
import com.candidatehub.constants.AppConstants;
import com.candidatehub.exception.InvalidRequestException;
import com.candidatehub.skill.service.SkillResolver;
import com.candidatehub.util.UtilityClass;

@Service
public class CandidateServiceImpl implements CandidateService {

	private static final Logger LOGGER = LoggerFactory.getLogger(CandidateServiceImpl.class);

	private static final float MIN_EXP = 0f;
	private static final float MAX_EXP = 100f;

	private CandidateRepository candidateRepository;

	private SkillResolver skillResolver;

	public CandidateServiceImpl(CandidateRepository candidateRepository, SkillResolver skillResolver) {
		super();
		this.candidateRepository = candidateRepository;
		this.skillResolver = skillResolver;
	}

	@Override
	@Transactional
	public Response saveCandidateDetails(CandidateRequest candidateRequest) {

		candidateRequest.setEmail(UtilityClass.normalize(candidateRequest.getEmail()));

		if (candidateRepository.existsByEmail(candidateRequest.getEmail())) {

			throw new DuplicateEmailException("Candidate details already exists for given email-id.");
		}

		Candidate candidate = Candidate.builder().email(candidateRequest.getEmail())
				.firstName(candidateRequest.getFirstName()).lastName(candidateRequest.getLastName())
				.phone(candidateRequest.getPhone()).currentTitle(candidateRequest.getCurrentTitle())
				.currentCompany(candidateRequest.getCurrentCompany()).city(candidateRequest.getCity())
				.country(candidateRequest.getCountry()).status(candidateRequest.getStatus())
				.yearsOfExperience(candidateRequest.getYearsOfExperience()).build();

		Set<SkillDto> skillSet = candidateRequest.getSkillSet();

		ArrayList<String> skills = new ArrayList<>();

		if (skillSet != null && !skillSet.isEmpty()) {

			skillSet.forEach(e -> skills.add(e.getSkillName()));
		}

		candidate.setSkillSet(skillResolver.findOrCreate(skills));
		try {
			candidateRepository.save(candidate);

			LOGGER.info("Candidate created :: id: {} status: {}", candidate.getId(), candidate.getStatus());

		} catch (DataIntegrityViolationException e) {
			throw new CandidateAlreadyExistsException("Candidate already exists for the given email.");
		}

		return Response.builder().message("Candidate data successfully saved!").status(AppConstants.SUCCESS).build();
	}

	@Transactional(readOnly = true)
	@Override
	public Response getCandidateDetails(String emailId) {

		if (emailId == null || emailId.trim().isEmpty()) {

			LOGGER.warn("Invalid email.");
			throw new InvalidRequestException("Email must not be null or empty.");
		}

		Candidate candidate = candidateRepository.findByEmail(UtilityClass.normalize(emailId))
				.orElseThrow(() -> new CandidateNotFoundException("No candidate details found for given email-id!"));

		CandidateResponse response = buildCandidateResponse(candidate);

		return Response.builder().message("Candidate data fetched successfully!").status(AppConstants.SUCCESS)
				.data(response).build();
	}

	private static CandidateResponse buildCandidateResponse(Candidate candidate) {

		CandidateResponse candidateResponse = CandidateResponse.builder().city(candidate.getCity())
				.country(candidate.getCountry()).createdAt(candidate.getCreatedAt())
				.currentCompany(candidate.getCurrentCompany()).currentTitle(candidate.getCurrentTitle())
				.email(candidate.getEmail()).firstName(candidate.getFirstName()).id(candidate.getId())
				.lastName(candidate.getLastName()).lastUpdatedAt(candidate.getLastUpdatedAt())
				.phone(candidate.getPhone()).status(candidate.getStatus())
				.yearsOfExperience(candidate.getYearsOfExperience()).build();

		Set<Skill> skills = candidate.getSkillSet();
		Set<SkillDto> skillSet = new HashSet<>();
		if (skills != null && !skills.isEmpty()) {

			skills.forEach(e -> skillSet.add(new SkillDto(e.getId(), e.getSkillName())));
		}
		candidateResponse.setSkillSet(skillSet);

		return candidateResponse;
	}

	@Override
	@Transactional
	public Response updateCandidateDetails(CandidateRequest candidateRequest) {

		candidateRequest.setEmail(UtilityClass.normalize(candidateRequest.getEmail()));

		Candidate candidate = candidateRepository.findById(parseId(candidateRequest.getId()))
				.orElseThrow(() -> new CandidateNotFoundException("No candidate details found to update!"));

		if (!candidate.getEmail().equals(candidateRequest.getEmail())
				&& candidateRepository.existsByEmail(candidateRequest.getEmail())) {

			throw new DuplicateEmailException("Another candidate already uses the given email.");
		}

		candidate.setCity(candidateRequest.getCity());
		candidate.setCountry(candidateRequest.getCountry());
		candidate.setCurrentCompany(candidateRequest.getCurrentCompany());
		candidate.setCurrentTitle(candidateRequest.getCurrentTitle());
		candidate.setEmail(candidateRequest.getEmail());
		candidate.setFirstName(candidateRequest.getFirstName());
		candidate.setLastName(candidateRequest.getLastName());
		candidate.setPhone(candidateRequest.getPhone());
		candidate.setStatus(candidateRequest.getStatus());
		candidate.setYearsOfExperience(candidateRequest.getYearsOfExperience());

		Set<SkillDto> skillSet = candidateRequest.getSkillSet();

		ArrayList<String> skills = new ArrayList<>();

		if (skillSet != null && !skillSet.isEmpty()) {

			skillSet.forEach(e -> skills.add(e.getSkillName()));
		}

		candidate.setSkillSet(skillResolver.findOrCreate(skills));

		try {
			candidateRepository.save(candidate);

		} catch (DataIntegrityViolationException e) {
			throw new CandidateAlreadyExistsException("Another candidate already uses the given email.");
		}

		return Response.builder().message("Candidate data successfully modified!").status(AppConstants.SUCCESS).build();
	}

	@Override
	@Transactional
	public Response deleteCandidateDetails(String id) {

		UUID uuid = parseId(id);
		if (!candidateRepository.existsById(uuid)) {
			throw new CandidateNotFoundException("No candidate found to remove.");
		}
		candidateRepository.deleteById(uuid);

		return Response.builder().message("Candidate data successfully deleted!").status(AppConstants.SUCCESS).build();

	}

	@Transactional(readOnly = true)
	@Override
	public Response filterCandidateDetails(String country, String city, Float minExp, Float maxExp,
			List<CandidateStatus> statuses, List<String> skills, Integer page, Integer pageSize) {

		float min = minExp == null ? MIN_EXP : minExp;
		float max = maxExp == null ? MAX_EXP : maxExp;
		if (min < MIN_EXP || max > MAX_EXP || min > max) {

			LOGGER.warn("Invalid experience range!");
			throw new InvalidExperienceRangeException("Experience range must between >= 0 and <=100");
		}

		boolean allStatuses = statuses == null || statuses.isEmpty();

		Set<String> skillNames = UtilityClass.normalizeSkills(skills);
		boolean noSkills = skillNames.isEmpty();

		Pageable pageable = PageRequest.of(page, pageSize,
				Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id")));

		Page<Candidate> pageResult = candidateRepository.fetchCandidates(UtilityClass.normalize(country),
				UtilityClass.normalize(city), min, max, allStatuses, (allStatuses ? Collections.emptyList() : statuses),
				noSkills ? 0 : skillNames.size(), noSkills ? List.of("") : skillNames, pageable);

		List<CandidateResponse> candidates = new ArrayList<>();
		pageResult.getContent().forEach(e -> candidates.add(buildCandidateResponse(e)));

		PageResponse<CandidateResponse> response = PageResponse.build(candidates, pageResult);

		return Response.builder().message("Candidate details fetched successfully!").status(AppConstants.SUCCESS)
				.data(response).build();
	}

	private static UUID parseId(String id) {
		try {
			return UUID.fromString(id);
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new InvalidRequestException("Invalid candidate id.");
		}
	}

}
